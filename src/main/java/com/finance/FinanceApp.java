package com.finance;

import com.finance.cli.ConsoleApp;
import com.finance.storage.JsonStorage;
import com.finance.storage.Storage;

import java.io.File;

public class FinanceApp {
    public static void main(String[] args) {
        String path = System.getProperty("storage.path", "data/finance.json");
        Storage storage = new JsonStorage(new File(path));

        ConsoleApp app = new ConsoleApp(storage);

        // на случай Ctrl+C — тоже сохранить
        Runtime.getRuntime().addShutdownHook(new Thread(app::save));

        app.run();
    }
}