package org.delcom.demoifs18005springbootcashflow.domain.exception;

/**
 * Thrown when user input or domain state violates business validation rules.
 */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
