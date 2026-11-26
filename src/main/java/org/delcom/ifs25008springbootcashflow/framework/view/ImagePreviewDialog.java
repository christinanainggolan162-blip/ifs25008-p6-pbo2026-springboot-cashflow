package org.delcom.ifs25008springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal preview gambar: klik gambar toggle zoom 1.0x <-> 1.8x; tombol Perkecil / Perbesar / Tutup di footer kanan. */
public class ImagePreviewDialog extends AppDialog {
    private static final double MIN = 0.5;
    private static final double MAX = 3.0;
    private static final double STEP = 0.2;
    private final Image image;
    private double zoom = 1.0;

    public ImagePreviewDialog(String src, String title) {
        super(title, "Preview");
        setWidth("min(900px, 95vw)");

        image = new Image(src, title);
        image.addClassName("cf-preview-image");
        image.getStyle().set("transform-origin", "center top").set("transition", "transform .15s ease")
                .set("max-width", "100%").set("cursor", "zoom-in");
        image.addClickListener(e -> setZoom(zoom > 1.0 ? 1.0 : 1.8));

        Div box = new Div(image);
        box.getStyle().set("overflow", "auto").set("max-height", "65vh").set("text-align", "center");
        addContent(box);

        Button out = new Button("Perkecil", e -> setZoom(zoom - STEP));
        Button in = new Button("Perbesar", e -> setZoom(zoom + STEP));
        Button close = primary("Tutup");
        close.addClickListener(e -> close());
        addFooterButtons(out, in, close);
    }

    private void setZoom(double value) {
        zoom = Math.max(MIN, Math.min(MAX, value));
        image.getStyle().set("transform", "scale(" + zoom + ")")
                .set("cursor", zoom > 1.0 ? "zoom-out" : "zoom-in");
    }
}
