/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.model;

import lombok.Data;
import org.apache.pdfbox.pdmodel.graphics.state.RenderingMode;
import org.apache.pdfbox.text.TextPosition;

/**
 *
 * @author madhatter
 */
@Data
public class PDFTextPosition {

    private TextPosition textPosition;
    private RenderingMode mode;
    private String fillColor;
    private String strokeColor;

    /**
     *
     */
    @Override
    public boolean equals(Object obj) {
        TextPosition other = (TextPosition) obj;
        if (other == null) {
            return false;
        }
        if (!textPosition.getUnicode().equals(other.getUnicode())) {
            return false;
        }

        if (textPosition.getX() != other.getX() || textPosition.getXDirAdj() != other.getXDirAdj() || textPosition.getXScale() != other.getXScale()) {
            return false;
        }
        if (textPosition.getY() != other.getY() || textPosition.getYDirAdj() != other.getYDirAdj() || textPosition.getYScale() != other.getYScale()) {
            return false;
        }

        if (textPosition.getWidth() != other.getWidth() || textPosition.getWidthDirAdj() != other.getWidthDirAdj() || textPosition.getWidthOfSpace() != other.getWidthOfSpace()) {
            return false;
        }

        if (textPosition.getHeight() != other.getHeight() || textPosition.getHeightDir() != other.getHeightDir()) {
            return false;
        }

        if (textPosition.getRotation() != other.getRotation()) {
            return false;
        }

        if (textPosition.getEndX() != other.getEndX() || textPosition.getEndY() != other.getEndY()) {
            return false;
        }

        return true;
    }
}
