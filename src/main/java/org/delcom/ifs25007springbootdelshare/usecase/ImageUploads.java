package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.exception.ValidationException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import java.util.List;
import java.util.Locale;

/** Validasi + penyimpanan berkas unggahan. */
final class ImageUploads {

    static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final List<String> IMAGE_EXT = List.of("jpg", "jpeg", "png", "webp", "gif");
    private static final List<String> DOC_EXT = List.of("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");

    private ImageUploads() {}

    static String extension(String name) {
        int dot = name == null ? -1 : name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    static String saveImage(IFileStorage storage, Upload upload) {
        check(upload, IMAGE_EXT, "Format foto harus JPG, PNG, WebP, atau GIF.");
        return storage.store(upload.name(), ImageShrinker.shrink(extension(upload.name()), upload.data()));
    }

    static String saveDocument(IFileStorage storage, Upload upload) {
        check(upload, DOC_EXT, "Format dokumen tidak didukung (PDF, Word, Excel, PowerPoint, TXT).");
        return storage.store(upload.name(), upload.data());
    }

    private static void check(Upload upload, List<String> allowed, String formatMessage) {
        if (upload == null || upload.data() == null || upload.data().length == 0) {
            throw new ValidationException("Berkas tidak boleh kosong.");
        }
        if (!allowed.contains(extension(upload.name()))) {
            throw new ValidationException(formatMessage);
        }
        if (upload.data().length > MAX_BYTES) {
            throw new ValidationException("Ukuran berkas maksimal 5 MB.");
        }
    }
}
