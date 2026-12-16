package storage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Core File I/O engine managing local binary serialization (.dat files),
 * atomic write safety, and automatic snapshot backups.
 */
public final class FileStorage {

    private static final String DATA_DIR = "library_data";
    private static final String BACKUP_DIR = "library_data" + File.separator + "backups";
    private static final DateTimeFormatter BACKUP_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private FileStorage() {
        throw new UnsupportedOperationException("FileStorage is a utility class and cannot be instantiated.");
    }

    /**
     * Reads a list of serialized objects from a local file.
     * If the file does not exist, returns an empty list without crashing.
     *
     * @param fileName file name relative to library_data/ (e.g. "books.dat")
     * @param <T>      Entity type
     * @return List of deserialized objects, or empty list if file is missing/empty
     */
    @SuppressWarnings("unchecked")
    public static synchronized <T extends Serializable> List<T> readList(String fileName) {
        File file = getFile(fileName);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                return new ArrayList<>((List<T>) obj);
            }
        } catch (EOFException e) {
            // File was empty or cleanly truncated
            return new ArrayList<>();
        } catch (ClassNotFoundException | InvalidClassException e) {
            System.err.println(
                    "Warning: Class version mismatch or corrupted file in " + fileName + ": " + e.getMessage());
            restoreLatestBackup(fileName);
        } catch (IOException e) {
            System.err.println("Warning: Unable to read file " + fileName + ": " + e.getMessage());
        }

        return new ArrayList<>();
    }

    /**
     * Atomically writes a list of objects to disk after creating an automatic
     * backup.
     *
     * @param fileName file name relative to library_data/
     * @param dataList data list to serialize
     * @param <T>      Entity type
     * @return true if successfully saved
     */
    public static synchronized <T extends Serializable> boolean writeList(String fileName, List<T> dataList) {
        ensureDirectoriesExist();
        File targetFile = getFile(fileName);

        // 1. Create a backup if target file already exists and has content
        if (targetFile.exists() && targetFile.length() > 0) {
            createBackup(fileName);
        }

        // 2. Write to a temporary file first (Atomic Write pattern)
        File tempFile = new File(targetFile.getAbsolutePath() + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(tempFile)))) {
            oos.writeObject(new ArrayList<>(dataList));
            oos.flush();
        } catch (IOException e) {
            System.err.println("Error writing temporary file for " + fileName + ": " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return false;
        }

        // 3. Atomically replace target file with temp file
        try {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            // Fallback for file systems not supporting atomic move
            try {
                Files.copy(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                tempFile.delete();
                return true;
            } catch (IOException ex) {
                System.err.println("Critical error replacing data file " + fileName + ": " + ex.getMessage());
                return false;
            }
        }
    }

    /**
     * Reads a single serialized object (used for library settings).
     */
    @SuppressWarnings("unchecked")
    public static synchronized <T extends Serializable> T readObject(String fileName, T defaultObject) {
        File file = getFile(fileName);
        if (!file.exists() || file.length() == 0) {
            return defaultObject;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object obj = ois.readObject();
            return (T) obj;
        } catch (Exception e) {
            System.err.println("Warning: Could not read single object from " + fileName + ". Using default.");
            return defaultObject;
        }
    }

    /**
     * Writes a single serialized object to disk with atomic write protection.
     */
    public static synchronized <T extends Serializable> boolean writeObject(String fileName, T object) {
        ensureDirectoriesExist();
        File targetFile = getFile(fileName);

        if (targetFile.exists() && targetFile.length() > 0) {
            createBackup(fileName);
        }

        File tempFile = new File(targetFile.getAbsolutePath() + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(tempFile)))) {
            oos.writeObject(object);
            oos.flush();
        } catch (IOException e) {
            System.err.println("Error writing single object for " + fileName + ": " + e.getMessage());
            return false;
        }

        try {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Creates a timestamped snapshot backup in library_data/backups/.
     */
    public static synchronized boolean createBackup(String fileName) {
        File sourceFile = getFile(fileName);
        if (!sourceFile.exists()) {
            return false;
        }

        ensureDirectoriesExist();
        String timestamp = LocalDateTime.now().format(BACKUP_DATE_FORMAT);
        String cleanName = fileName.replace(".dat", "");
        File backupFile = new File(BACKUP_DIR + File.separator + cleanName + "_" + timestamp + ".bak");

        try {
            Files.copy(sourceFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to create backup for " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Restores the most recent backup if the main data file is corrupted.
     */
    private static void restoreLatestBackup(String fileName) {
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists())
            return;

        String prefix = fileName.replace(".dat", "");
        File[] backups = backupDir.listFiles((dir, name) -> name.startsWith(prefix) && name.endsWith(".bak"));

        if (backups != null && backups.length > 0) {
            File latest = backups[0];
            for (File b : backups) {
                if (b.lastModified() > latest.lastModified()) {
                    latest = b;
                }
            }
            try {
                Files.copy(latest.toPath(), getFile(fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Restored " + fileName + " from backup: " + latest.getName());
            } catch (IOException e) {
                System.err.println("Failed to restore from backup: " + e.getMessage());
            }
        }
    }

    private static File getFile(String fileName) {
        return new File(DATA_DIR + File.separator + fileName);
    }

    private static void ensureDirectoriesExist() {
        File data = new File(DATA_DIR);
        File backup = new File(BACKUP_DIR);
        if (!data.exists())
            data.mkdirs();
        if (!backup.exists())
            backup.mkdirs();
    }
}