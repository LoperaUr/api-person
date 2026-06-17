package com.pragma.apiperson.domain.exceptions;

public final class ErrorMessages {

    private ErrorMessages() {}

    public static final String PERSON_NAME_REQUIRED = "Person name is required";
    public static final String PERSON_EMAIL_REQUIRED = "Person email is required";
    public static final String PERSON_AGE_INVALID = "Person age must be a positive number";
    public static final String PERSON_ALREADY_EXISTS = "A person with this email already exists";
    public static final String PERSON_NOT_FOUND = "Person not found";

    public static final String ENROLLMENT_PERSON_ID_REQUIRED = "Person id is required";
    public static final String ENROLLMENT_BOOTCAMP_IDS_EMPTY = "Bootcamp ids cannot be empty";
    public static final String ENROLLMENT_MAX_BOOTCAMPS_EXCEEDED = "Cannot be enrolled in more than 5 active bootcamps";
    public static final String ENROLLMENT_DATE_OVERLAP = "Bootcamp dates overlap with an existing enrollment";
    public static final String ENROLLMENT_BOOTCAMP_NOT_FOUND = "One or more bootcamp ids do not exist";
    public static final String ENROLLMENT_ALREADY_ENROLLED = "Already enrolled in all specified bootcamps";
}
