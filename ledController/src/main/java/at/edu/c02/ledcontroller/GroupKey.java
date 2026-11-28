package at.edu.c02.ledcontroller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads the group key from `secret.txt` next to the README.md.
 * The file is searched in the working directory and its parent directories,
 * so it is found from the repository root as well as from the ledController folder.
 */
public final class GroupKey {
    private static final String FILE_NAME = "secret.txt";

    private GroupKey() {
    }

    public static String read() throws IOException
    {
        Path file = find();
        if (file == null) {
            throw new IOException(FILE_NAME + " not found, create it next to the README.md with the group key");
        }
        String key = Files.readString(file).trim();
        if (key.isEmpty()) {
            throw new IOException(FILE_NAME + " is empty, add the group key in a single line");
        }
        return key;
    }

    public static boolean isAvailable()
    {
        return find() != null;
    }

    private static Path find()
    {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            Path file = dir.resolve(FILE_NAME);
            if (Files.isRegularFile(file)) {
                return file;
            }
            dir = dir.getParent();
        }
        return null;
    }
}
