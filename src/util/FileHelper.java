package util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Finds the project's src folder and reads or writes text files.
 * Works when started from the project root (src/data exists) or from inside src.
 */
public class FileHelper {
    private static File base = null;

    public static File baseDir() {
        String[] candidates = {"src", ".", "../src"};

        if (base == null) {
            for (String candidate : candidates) {
                if (new File(candidate, "data/config.json").exists()) {
                    base = new File(candidate);
                    break;
                }
            }
            if (base == null) {
                base = new File("src");
            }
        }
        return base;
    }

    public static File dataFile(String name) {
        return new File(baseDir(), "data/" + name);
    }

    public static File accountsDir() {
        File dir = new File(baseDir(), "accounts");

        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File imageFile(String name) {
        return new File(baseDir(), "images/" + name);
    }

    public static String read(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    public static void write(File file, String text) throws IOException {
        Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }
}
