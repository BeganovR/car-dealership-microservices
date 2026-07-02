package ru.BeganovR.storage.domain.exceptions;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) { super(message); }
}
