package ru.BeganovR.storage.domain;

import ru.BeganovR.storage.domain.exceptions.DomainValidationException;

public enum ComponentType {
    WHEELS, TRANSMISSION, STEERING_WHEEL, INTERIOR;

    public static ComponentType of(String name) {
        for (ComponentType t : values()) {
            if (t.name().equalsIgnoreCase(name)) return t;
        }
        throw new DomainValidationException("Неизвестный тип компонента: " + name);
    }
}
