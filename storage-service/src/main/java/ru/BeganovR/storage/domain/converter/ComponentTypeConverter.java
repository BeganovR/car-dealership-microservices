package ru.BeganovR.storage.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.BeganovR.storage.domain.ComponentType;

@Converter(autoApply = true)
public class ComponentTypeConverter implements AttributeConverter<ComponentType, String> {

    @Override
    public String convertToDatabaseColumn(ComponentType attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public ComponentType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ComponentType.of(dbData);
    }
}
