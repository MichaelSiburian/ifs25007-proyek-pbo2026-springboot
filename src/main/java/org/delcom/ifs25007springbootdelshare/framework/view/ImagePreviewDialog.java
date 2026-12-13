package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal zoom gambar: klik gambar untuk beralih antara 1.0x dan 1.8x. */
final class ImagePreviewDialog extends Dialog {

    static final String NORMAL = "scale(1)";
    static final String ZOOMED = "scale(1.8)";

    private boolean zoomed;

    ImagePreviewDialog(String src, String alt) {
        setHeaderTitle(alt);
        Image image = new Image(src, alt);
        image.setMaxWidth("100%");
        image.setMaxHeight("70vh");
        image.getStyle().set("transition", "transform 0.2s").set("cursor", "zoom-in").set("transform", NORMAL);
        image.addClickListener(e -> {
            zoomed = !zoomed;
            image.getStyle().set("transform", zoomed ? ZOOMED : NORMAL).set("cursor", zoomed ? "zoom-out" : "zoom-in");
        });
        Div frame = new Div(image);
        frame.getStyle().set("overflow", "auto").set("max-height", "75vh").set("text-align", "center");
        add(frame);
        getFooter().add(new Button("Tutup", e -> close()));
    }
}
