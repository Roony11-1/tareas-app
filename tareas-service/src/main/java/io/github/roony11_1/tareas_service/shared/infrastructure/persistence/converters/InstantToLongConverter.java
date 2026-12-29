package io.github.roony11_1.tareas_service.shared.infrastructure.persistence.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.Instant;

@Converter(autoApply = true)
public class InstantToLongConverter implements AttributeConverter<Instant, Long>
{
    @Override
    public Long convertToDatabaseColumn(Instant attribute)
    {
        return attribute != null ? attribute.toEpochMilli() : null;
    }

    @Override
    public Instant convertToEntityAttribute(Long dbData)
    {
        return dbData != null ? Instant.ofEpochMilli(dbData) : null;
    }
}