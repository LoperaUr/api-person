package com.pragma.apiperson.infrastructure.entrypoints;

import com.pragma.apiperson.infrastructure.entrypoints.handler.EnrollmentHandler;
import com.pragma.apiperson.infrastructure.entrypoints.handler.PersonHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class RouterRest {

    @Bean
    public RouterFunction<ServerResponse> personRouter(PersonHandler personHandler, EnrollmentHandler enrollmentHandler) {
        return RouterFunctions.route()
                .path("/api/persons", builder -> builder
                        .POST("", personHandler::save)
                        .GET("", personHandler::getAll)
                        .GET("/{id}", personHandler::getById)
                        .POST("/bootcamps", enrollmentHandler::enroll)
                )
                .build();
    }
}
