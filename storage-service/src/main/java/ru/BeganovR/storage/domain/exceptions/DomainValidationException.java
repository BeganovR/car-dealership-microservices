package ru.BeganovR.storage.domain.exceptions;

public class DomainValidationException extends RuntimeException {
    public DomainValidationException(String message) { super(message); }
}
