package ru.BeganovR.storage.domain;

import ru.BeganovR.storage.domain.exceptions.DomainValidationException;

public record EngineVolume(double value) {
    public EngineVolume {
        if (value <= 0) throw new DomainValidationException("Объём двигателя должен быть положительным");
    }
}
