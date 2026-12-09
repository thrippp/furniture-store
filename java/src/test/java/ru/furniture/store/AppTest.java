package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    @DisplayName("TC-28: демонстрационный сценарий выводит итог 121 699,75 и слот 08.11.2026")
    void demoScenario() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            App.main(new String[] {"../data"});
        } finally {
            System.setOut(original);
        }
        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("121 699,75"));
        assertTrue(out.contains("Доставка и сборка: 08.11.2026, BR-1"));
        assertTrue(out.contains("SUP-4: CH-501 — 1 шт."));
    }
}
