package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.server.streams.UploadHandler;
import java.util.ArrayList;
import java.util.List;

/** Komponen unggah foto: mengumpulkan berkas di memori untuk diteruskan ke use case. */
final class PhotoPicker extends Div {

    private final List<org.delcom.ifs25007springbootdelshare.usecase.Upload> files = new ArrayList<>();
    private final Span count = new Span("Belum ada foto dipilih");

    PhotoPicker(String label, int maxFiles) {
        com.vaadin.flow.component.upload.Upload upload = new com.vaadin.flow.component.upload.Upload(
                UploadHandler.inMemory((metadata, data) -> {
                    files.add(new org.delcom.ifs25007springbootdelshare.usecase.Upload(metadata.fileName(), data));
                    count.setText(files.size() + " foto dipilih");
                }));
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/webp", "image/gif");
        upload.setMaxFiles(maxFiles);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setUploadButton(new com.vaadin.flow.component.button.Button(label));
        upload.addFileRemovedListener(e -> {
            files.removeIf(f -> f.name().equals(e.getFileName()));
            count.setText(files.isEmpty() ? "Belum ada foto dipilih" : files.size() + " foto dipilih");
        });
        add(upload, count);
    }

    List<org.delcom.ifs25007springbootdelshare.usecase.Upload> files() {
        return List.copyOf(files);
    }

    org.delcom.ifs25007springbootdelshare.usecase.Upload first() {
        return files.isEmpty() ? null : files.get(0);
    }
}
