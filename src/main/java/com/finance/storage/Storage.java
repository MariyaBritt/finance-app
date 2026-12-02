package com.finance.storage;

import com.finance.model.AppData;

// интерфейс — потом можно будет сделать сохранение в БД
public interface Storage {
    AppData load();
    void save(AppData data);
}