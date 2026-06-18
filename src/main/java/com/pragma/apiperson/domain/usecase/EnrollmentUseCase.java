package com.pragma.apiperson.domain.usecase;

import com.pragma.apiperson.domain.api.EnrollmentServicePort;
import com.pragma.apiperson.domain.api.PersonServicePort;
import com.pragma.apiperson.domain.exceptions.BusinessException;
import com.pragma.apiperson.domain.exceptions.ErrorMessages;
import com.pragma.apiperson.domain.model.Bootcamp;
import com.pragma.apiperson.domain.model.Enrollment;
import com.pragma.apiperson.domain.spi.BootcampPersonPersistencePort;
import com.pragma.apiperson.domain.spi.BootcampServicePort;
import com.pragma.apiperson.domain.spi.ReportServicePort;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class EnrollmentUseCase implements EnrollmentServicePort {

    private final PersonServicePort personServicePort;
    private final BootcampServicePort bootcampServicePort;
    private final BootcampPersonPersistencePort bootcampPersonPersistencePort;
    private final ReportServicePort reportServicePort;

    public EnrollmentUseCase(PersonServicePort personServicePort,
                             BootcampServicePort bootcampServicePort,
                             BootcampPersonPersistencePort bootcampPersonPersistencePort,
                             ReportServicePort reportServicePort) {
        this.personServicePort = personServicePort;
        this.bootcampServicePort = bootcampServicePort;
        this.bootcampPersonPersistencePort = bootcampPersonPersistencePort;
        this.reportServicePort = reportServicePort;
    }

    /**
     * Record interno que transporta el estado entre los pasos de la cadena reactiva.
     * Evita lambdas anidadas y permite aplanar el flujo en métodos independientes.
     *
     * @param enrollment   el enrollment original con personId y bootcampIds solicitados
     * @param newIds       IDs de bootcamps que realmente son nuevos (no estaba inscrito antes)
     * @param allBootcamps todos los bootcamps consultados (existentes + nuevos) para validaciones
     */
    private record EnrollmentContext(Enrollment enrollment, Set<Long> newIds, List<Bootcamp> allBootcamps) {}

    /**
     * Flujo principal de inscripción. Cada paso es un método con nombre descriptivo,
     * lo que permite leer la lógica como una secuencia de pasos de negocio.
     */
    @Override
    public Mono<Enrollment> enroll(Enrollment enrollment) {
        return validateFields(enrollment)
                // Verificar que la persona existe en el sistema
                .flatMap(valid -> personServicePort.findById(valid.getPersonId()).thenReturn(valid))
                // Determinar qué bootcamps son nuevos y cargar todos los bootcamps relevantes
                .flatMap(this::resolveNewBootcampIds)
                // Verificar que todos los bootcamps nuevos existen
                .flatMap(this::validateBootcampsExist)
                // Verificar que no exceda el máximo de 5 bootcamps activos
                .flatMap(this::validateMaxActiveBootcamps)
                // Verificar que no haya solapamiento de fechas entre bootcamps activos
                .flatMap(this::validateNoDateOverlap)
                // Persistir la inscripción
                .flatMap(this::saveEnrollment)
                // Fire-and-forget: publicar evento de inscripción al servicio de reportes
                .flatMap(result -> personServicePort.findById(result.getPersonId())
                        .doOnNext(person -> result.getBootcampIds().forEach(bootcampId ->
                                reportServicePort.publishPersonEnrolled(bootcampId, person.getName(), person.getEmail())
                        ))
                        .thenReturn(result)
                );
    }

    /**
     * Valida que los campos obligatorios del enrollment estén presentes.
     */
    private Mono<Enrollment> validateFields(Enrollment enrollment) {
        if (enrollment.getPersonId() == null) {
            return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_PERSON_ID_REQUIRED));
        }
        if (enrollment.getBootcampIds() == null || enrollment.getBootcampIds().isEmpty()) {
            return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_BOOTCAMP_IDS_EMPTY));
        }
        return Mono.just(enrollment);
    }

    /**
     * Consulta los bootcamps en los que la persona ya está inscrita,
     * determina cuáles de los solicitados son realmente nuevos,
     * y carga todos los bootcamps (existentes + nuevos) para las validaciones posteriores.
     */
    private Mono<EnrollmentContext> resolveNewBootcampIds(Enrollment enrollment) {
        return bootcampPersonPersistencePort.findBootcampIdsByPersonId(enrollment.getPersonId())
                .collectList()
                .flatMap(existingIds -> {
                    // IDs en los que ya está inscrito
                    Set<Long> alreadyEnrolled = new HashSet<>(existingIds);

                    // IDs que realmente son nuevos (remueve los que ya tiene)
                    Set<Long> actualNewIds = new HashSet<>(enrollment.getBootcampIds());
                    actualNewIds.removeAll(alreadyEnrolled);

                    if (actualNewIds.isEmpty()) {
                        return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_ALREADY_ENROLLED));
                    }

                    // Unión de todos los IDs para consultar bootcamps en una sola llamada
                    Set<Long> allIds = new HashSet<>(alreadyEnrolled);
                    allIds.addAll(actualNewIds);

                    return bootcampServicePort.findByIds(allIds)
                            .collectList()
                            .map(bootcamps -> new EnrollmentContext(enrollment, actualNewIds, bootcamps));
                });
    }

    /**
     * Verifica que todos los bootcamps nuevos solicitados existan en el sistema.
     */
    private Mono<EnrollmentContext> validateBootcampsExist(EnrollmentContext ctx) {
        Set<Long> foundIds = ctx.allBootcamps().stream()
                .map(Bootcamp::getId)
                .collect(Collectors.toSet());

        if (!foundIds.containsAll(ctx.newIds())) {
            return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_BOOTCAMP_NOT_FOUND));
        }
        return Mono.just(ctx);
    }

    /**
     * Valida que el total de bootcamps activos (existentes + nuevos) no exceda 5.
     */
    private Mono<EnrollmentContext> validateMaxActiveBootcamps(EnrollmentContext ctx) {
        // IDs de bootcamps en los que ya estaba inscrito (todos menos los nuevos)
        Set<Long> existingIds = ctx.allBootcamps().stream()
                .map(Bootcamp::getId)
                .filter(id -> !ctx.newIds().contains(id))
                .collect(Collectors.toSet());

        int totalActive = filterActive(ctx.allBootcamps(), existingIds).size()
                + filterActive(ctx.allBootcamps(), ctx.newIds()).size();

        if (totalActive > 5) {
            return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_MAX_BOOTCAMPS_EXCEEDED));
        }
        return Mono.just(ctx);
    }

    /**
     * Valida que no haya solapamiento de fechas entre todos los bootcamps activos
     * (los que ya tenía + los nuevos).
     */
    private Mono<EnrollmentContext> validateNoDateOverlap(EnrollmentContext ctx) {
        Set<Long> allIds = ctx.allBootcamps().stream()
                .map(Bootcamp::getId)
                .collect(Collectors.toSet());

        List<Bootcamp> allActive = filterActive(ctx.allBootcamps(), allIds);

        if (hasDateOverlap(allActive)) {
            return Mono.error(new BusinessException(ErrorMessages.ENROLLMENT_DATE_OVERLAP));
        }
        return Mono.just(ctx);
    }

    /**
     * Persiste la inscripción de la persona en los bootcamps nuevos.
     */
    private Mono<Enrollment> saveEnrollment(EnrollmentContext ctx) {
        return bootcampPersonPersistencePort.saveAll(ctx.enrollment().getPersonId(), ctx.newIds())
                .thenReturn(ctx.enrollment());
    }

    /**
     * Filtra bootcamps que aún están activos (su fecha de fin es posterior a hoy).
     */
    private List<Bootcamp> filterActive(List<Bootcamp> bootcamps, Set<Long> ids) {
        LocalDate now = LocalDate.now();
        return bootcamps.stream()
                .filter(b -> ids.contains(b.getId()))
                .filter(b -> b.getLaunchDate().plusDays(b.getDuration()).isAfter(now))
                .toList();
    }

    /**
     * Determina si existe solapamiento de fechas entre cualquier par de bootcamps.
     */
    private boolean hasDateOverlap(List<Bootcamp> bootcamps) {
        for (int i = 0; i < bootcamps.size(); i++) {
            for (int j = i + 1; j < bootcamps.size(); j++) {
                if (overlaps(bootcamps.get(i), bootcamps.get(j))) return true;
            }
        }
        return false;
    }

    /**
     * Verifica si dos bootcamps se solapan en fechas.
     * Dos rangos [startA, endA) y [startB, endB) se solapan si startA < endB && startB < endA.
     */
    private boolean overlaps(Bootcamp a, Bootcamp b) {
        LocalDate endA = a.getLaunchDate().plusDays(a.getDuration());
        LocalDate endB = b.getLaunchDate().plusDays(b.getDuration());
        return a.getLaunchDate().isBefore(endB) && b.getLaunchDate().isBefore(endA);
    }
}
