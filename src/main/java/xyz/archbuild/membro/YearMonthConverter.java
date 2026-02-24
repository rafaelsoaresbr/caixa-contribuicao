package xyz.archbuild.membro;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jspecify.annotations.Nullable;

import java.time.YearMonth;

@Converter(autoApply = false)
public class YearMonthConverter implements AttributeConverter<YearMonth, String> {

    @Override
    @Nullable
    public String convertToDatabaseColumn(@Nullable YearMonth attribute) {
        return attribute == null ? null : attribute.toString();
    }

    @Override
    @Nullable
    public YearMonth convertToEntityAttribute(@Nullable String dbData) {
        return dbData == null ? null : YearMonth.parse(dbData);
    }
}
