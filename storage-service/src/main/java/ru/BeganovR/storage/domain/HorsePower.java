package ru.BeganovR.storage.domain;

import ru.BeganovR.storage.domain.exceptions.DomainValidationException;

public record HorsePower(int value) {
    public HorsePower {
        if (value <= 0) throw new DomainValidationException("Мощность должна быть положительной");
    }
}
