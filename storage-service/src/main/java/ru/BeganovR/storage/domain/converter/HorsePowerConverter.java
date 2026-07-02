package ru.BeganovR.storage.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.BeganovR.storage.domain.HorsePower;

@Converter(autoApply = true)
public class HorsePowerConverter implements AttributeConverter<HorsePower, Integer> {

    @Override
    public Integer convertToDatabaseColumn(HorsePower attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public HorsePower convertToEntityAttribute(Integer dbData) {
        return dbData == null ? null : new HorsePower(dbData);
    }
}
