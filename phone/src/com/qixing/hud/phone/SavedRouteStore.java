package com.qixing.hud.phone;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Writes the offline resume route without exposing a partly written file to the next launch. */
final class SavedRouteStore {
    private SavedRouteStore() {}

    static void write(File file, String contents) throws IOException {
        File temp = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            Files.write(temp.toPath(), contents.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp.toPath());
        }
    }

    static void clear(File file) throws IOException {
        Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(new File(file.getParentFile(), file.getName() + ".tmp").toPath());
    }
}
