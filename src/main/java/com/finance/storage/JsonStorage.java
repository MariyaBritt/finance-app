package com.finance.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finance.exception.FinanceException;
import com.finance.model.AppData;

import java.io.File;
import java.io.IOException;

public class JsonStorage implements Storage {

    private final File file;
    private final ObjectMapper mapper;

    public JsonStorage(File file) {
        this.file = file;
        this.mapper = new ObjectMapper();
        // чтобы поддерживать LocalDateTime и сохранять красиво
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public AppData load() {
        if (!file.exists()) {
            return new AppData();
        }
        try {
            String content = java.nio.file.Files.readString(file.toPath());
            if (content.isBlank()) return new AppData();
            return mapper.readValue(content, AppData.class);
        } catch (IOException e) {
            throw new FinanceException("Не удалось загрузить данные: " + e.getMessage());
        }
    }

    @Override
    public void save(AppData data) {
        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            mapper.writeValue(file, data);
        } catch (IOException e) {
            throw new FinanceException("Не удалось сохранить данные: " + e.getMessage());
        }
    }
}