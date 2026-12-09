package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.furniture.store.storage.JsonReader;

class JsonReaderTest {

    @Test
    @DisplayName("TC-25: вложенные объекты, массивы, числа, логические значения и null")
    @SuppressWarnings("unchecked")
    void nested() {
        Map<String, Object> m = (Map<String, Object>) JsonReader.parse(
            "{\"a\": [1, 2.5, -3e2], \"b\": {\"c\": true, \"d\": null}, \"e\": false}");
        assertEquals(List.of(new BigDecimal("1"), new BigDecimal("2.5"), new BigDecimal("-3e2")), m.get("a"));
        assertEquals(Boolean.TRUE, ((Map<String, Object>) m.get("b")).get("c"));
        assertNull(((Map<String, Object>) m.get("b")).get("d"));
        assertEquals(Boolean.FALSE, m.get("e"));
    }

    @Test
    @DisplayName("TC-26: escape-последовательности и кириллица")
    void escapes() {
        assertEquals("Диван «Лофт»\n\"x\"\u00e9", JsonReader.parse("\"Диван «Лофт»\\n\\\"x\\\"\\u00e9\""));
    }

    @Test
    @DisplayName("TC-27: некорректный JSON — понятная ошибка с позицией")
    void malformed() {
        assertThrows(IllegalArgumentException.class, () -> JsonReader.parse("{\"a\": 1,}"));
        assertThrows(IllegalArgumentException.class, () -> JsonReader.parse("[1, 2"));
        assertThrows(IllegalArgumentException.class, () -> JsonReader.parse("{\"a\": 1} x"));
    }
}
