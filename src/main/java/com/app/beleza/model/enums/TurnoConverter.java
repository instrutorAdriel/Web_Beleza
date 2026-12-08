package com.app.beleza.model.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TurnoConverter implements AttributeConverter<Turno, String> {

    @Override
    public String convertToDatabaseColumn(Turno turno) {
        return turno == null ? null : turno.getNome();
    }

    @Override
    public Turno convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        for (Turno t : Turno.values()) {
            if (t.getNome().equalsIgnoreCase(dbData.trim()) || t.name().equalsIgnoreCase(dbData.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Turno desconhecido no banco: " + dbData);
    }
}