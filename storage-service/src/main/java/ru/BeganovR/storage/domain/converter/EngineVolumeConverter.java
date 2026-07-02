package ru.BeganovR.storage.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.BeganovR.storage.domain.EngineVolume;

@Converter(autoApply = true)
public class EngineVolumeConverter implements AttributeConverter<EngineVolume, Double> {

    @Override
    public Double convertToDatabaseColumn(EngineVolume attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public EngineVolume convertToEntityAttribute(Double dbData) {
        return dbData == null ? null : new EngineVolume(dbData);
    }
}
