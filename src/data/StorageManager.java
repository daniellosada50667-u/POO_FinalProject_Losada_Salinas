package data;

import domain.TicketOffice;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Handles binary serialization and deserialization of the TicketOffice state
 * using standard Java I/O streams.
 */
public class StorageManager {
    private static final String DEFAULT_FILE_PATH = "storage/ticketing_data.dat";

    private final String filePath;

    /**
     * Constructs a StorageManager using the default binary storage path.
     */
    public StorageManager() {
        this(DEFAULT_FILE_PATH);
    }

    /**
     * Constructs a StorageManager with a custom binary file path.
     *
     * @param filePath Path to the binary .dat file
     * @throws IllegalArgumentException if filePath is null or blank
     */
    public StorageManager(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be empty.");
        }
        this.filePath = filePath.trim();
    }

    /**
     * Serializes the entire TicketOffice state into a binary file.
     *
     * @param office TicketOffice instance to persist
     * @throws IOException if an I/O error occurs while writing the file
     * @throws IllegalArgumentException if office is null
     */
    public void saveData(TicketOffice office) throws IOException {
        if (office == null) {
            throw new IllegalArgumentException("TicketOffice cannot be null.");
        }

        File targetFile = new File(filePath);
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(targetFile)))) {
            out.writeObject(office);
            out.flush();
        }
    }

    /**
     * Loads the persisted TicketOffice state from disk.
     * Returns a fresh TicketOffice instance if no binary file exists yet.
     *
     * @return Restored or newly initialized TicketOffice
     * @throws IOException if an I/O error occurs while reading the file
     * @throws ClassNotFoundException if the serialized class definition cannot be resolved
     */
    public TicketOffice loadData() throws IOException, ClassNotFoundException {
        File sourceFile = new File(filePath);
        if (!sourceFile.exists()) {
            return new TicketOffice();
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(sourceFile)))) {
            Object loadedObject = in.readObject();
            if (!(loadedObject instanceof TicketOffice)) {
                throw new IOException("Corrupted storage file: unexpected object type.");
            }
            return (TicketOffice) loadedObject;
        }
    }

    /**
     * Checks whether a persisted binary storage file already exists on disk.
     *
     * @return true if the storage file exists and is a regular file, false otherwise
     */
    public boolean hasSavedData() {
        File file = new File(filePath);
        return file.exists() && file.isFile();
    }

    /**
     * Retrieves the configured binary file path.
     *
     * @return Storage file path string
     */
    public String getFilePath() {
        return filePath;
    }
}