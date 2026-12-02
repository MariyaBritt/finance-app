package com.finance;

import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.storage.JsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    @Test
    void saveAndLoadRoundtrip(@TempDir Path tmp) {
        File f = tmp.resolve("test.json").toFile();
        JsonStorage s = new JsonStorage(f);

        AppData data = new AppData();
        data.getUsers().put("alice", new User("alice", "hash123"));
        s.save(data);

        AppData loaded = s.load();
        assertTrue(loaded.getUsers().containsKey("alice"));
        assertEquals("hash123", loaded.getUsers().get("alice").getPasswordHash());
    }

    @Test
    void loadingMissingFileGivesEmptyData(@TempDir Path tmp) {
        JsonStorage s = new JsonStorage(tmp.resolve("nothing.json").toFile());
        assertTrue(s.load().getUsers().isEmpty());
    }
}