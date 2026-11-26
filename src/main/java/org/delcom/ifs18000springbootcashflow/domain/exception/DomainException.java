package org.delcom.ifs18000springbootcashflow.domain.exception;

/** Exception dasar domain (checked). */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
