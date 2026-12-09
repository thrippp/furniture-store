package ru.furniture.store;

import java.nio.file.Path;

import ru.furniture.store.storage.DataLoader;
import ru.furniture.store.storage.StoreData;

/** Свежая копия справочников для каждого теста (те же JSON, что у Python-версии). */
public final class TestData {
    private TestData() {
    }

    public static StoreData load() {
        return new DataLoader(Path.of("..", "data")).load();
    }
}
