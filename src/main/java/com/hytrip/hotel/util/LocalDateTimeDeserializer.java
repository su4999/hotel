package com.hytrip.hotel.util;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
/**
 * @Author: zhong
 * @CreateTime: 2024-08-15  11:26
 * @Description: TODO
 * @Version: 1.0
 */

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_TIME_FORMATTER_T = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        String dateStr = p.getText();
        try {
            // Try to parse as LocalDateTime
            return LocalDateTime.parse(dateStr, DATE_TIME_FORMATTER_T);
        } catch (Exception e) {
            // If parsing as LocalDateTime fails, try LocalDate and provide default time
            LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
            return LocalDateTime.of(date, LocalDateTime.MIN.toLocalTime()); // Use default time of 00:00:00
        }
    }
}
