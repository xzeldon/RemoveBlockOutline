package ru.xzeldon.removeblockoutline.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoveBlockOutlineConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void savedTrueSurvivesReload() throws IOException {
        assertSavedValueSurvivesReload(true);
    }

    @Test
    void savedFalseSurvivesReload() throws IOException {
        assertSavedValueSurvivesReload(false);
    }

    @Test
    void missingFileKeepsDefaultAndCreatesFile() throws IOException {
        Path path = tempDir.resolve("config.properties");
        RemoveBlockOutlineConfig config = new RemoveBlockOutlineConfig(path);

        config.initialize();

        assertFalse(config.isEnableBlockOutline());
        assertTrue(Files.exists(path));
    }

    private void assertSavedValueSurvivesReload(boolean value) throws IOException {
        Path path = tempDir.resolve("config.properties");
        RemoveBlockOutlineConfig saved = new RemoveBlockOutlineConfig(path);
        saved.setEnableBlockOutline(value);
        saved.save();

        RemoveBlockOutlineConfig loaded = new RemoveBlockOutlineConfig(path);
        loaded.load();

        assertEquals(value, loaded.isEnableBlockOutline());
    }
}
