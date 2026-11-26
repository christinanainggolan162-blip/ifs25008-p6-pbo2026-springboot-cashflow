package org.delcom.ifs25008springbootcashflow.adapter.storage;

import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Menyimpan upload ke UPLOAD_DIR dengan nama UUID + ekstensi. */
public class FileStorage {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Tidak dapat membuat folder upload: " + root, e);
        }
    }

    public Path root() {
        return root;
    }

    /** Mengembalikan path relatif, mis. "uploads/uuid.png" (URL publik: "/" + path). */
    public String store(String originalName, byte[] data) throws DomainException {
        if (data == null || data.length == 0) {
            throw new ValidationException("File kosong");
        }
        if (data.length > MAX_BYTES) {
            throw new ValidationException("Ukuran file maksimal 5 MB");
        }
        String ext = extensionOf(originalName);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format file harus gambar (png, jpg, jpeg, gif, webp)");
        }
        String name = UUID.randomUUID() + "." + ext;
        try {
            Files.write(root.resolve(name), data);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage(), e);
        }
        return "uploads/" + name;
    }

    private static String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
