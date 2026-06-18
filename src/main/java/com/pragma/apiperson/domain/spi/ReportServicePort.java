package com.pragma.apiperson.domain.spi;

public interface ReportServicePort {

    void publishPersonEnrolled(Long bootcampId, String personName, String personEmail);
}
