package com.communityeventkit.core.pdf;

import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/** Image embedding with aspect-preserving fit boxes. */
public final class PdfImages {

    private PdfImages() {
    }

    public static PDImageXObject embed(PDDocument document, byte[] bytes, String name) {
        try {
            return PDImageXObject.createFromByteArray(document, bytes, name);
        } catch (IOException e) {
            return null;
        }
    }

    /** Scaled [width, height] that fits the image inside the box. */
    public static float[] fit(float imageWidth, float imageHeight, float maxWidth, float maxHeight) {
        float ratio = Math.min(maxWidth / imageWidth, maxHeight / imageHeight);
        return new float[] { imageWidth * ratio, imageHeight * ratio };
    }
}
