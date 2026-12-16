package storage;

import model.LibrarySettings;

/**
 * Repository for managing persistent LibrarySettings in
 * library_data/settings.dat.
 */
public class SettingsRepository {

    public static final String FILE_NAME = "settings.dat";

    private LibrarySettings settings;

    public SettingsRepository() {
        reload();
    }

    public synchronized void reload() {
        this.settings = FileStorage.readObject(FILE_NAME, new LibrarySettings());
    }

    public synchronized LibrarySettings getSettings() {
        if (this.settings == null) {
            reload();
        }
        return this.settings;
    }

    public synchronized boolean saveSettings(LibrarySettings newSettings) {
        if (newSettings == null) {
            return false;
        }
        this.settings = newSettings;
        return FileStorage.writeObject(FILE_NAME, this.settings);
    }
}