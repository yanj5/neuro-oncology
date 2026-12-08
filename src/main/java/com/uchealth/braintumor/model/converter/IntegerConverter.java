package com.uchealth.braintumor.model.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class IntegerConverter implements AttributeConverter<Integer, String> {

	@Override
	public String convertToDatabaseColumn(Integer value) {
		return value == null ? null : value + "";
	}

	@Override
	public Integer convertToEntityAttribute(String dbValue) {
		if (dbValue == null) return null;
        var m = java.util.regex.Pattern.compile("^(\\d+)").matcher(dbValue.trim());
        return m.find() ? Integer.valueOf(m.group(1)) : null;
	}

}
