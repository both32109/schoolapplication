package com.example.schoolapplication.utils
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class LocalDateTimeAdapter : TypeAdapter<LocalDateTime>() {
    // This formatter can parse dates with or without the 'Z' offset
    private val formatter = DateTimeFormatter.ISO_DATE_TIME
    override fun write(out: JsonWriter, value: LocalDateTime?) {
        out.value(value?.format(formatter))
    }
    override fun read(reader: JsonReader): LocalDateTime? {
        try {
            return LocalDateTime.parse(reader.nextString(), formatter)
        } catch (e: DateTimeParseException) {
            // Add a fallback for different formats if needed, otherwise return null
            return null
        }
    }
}