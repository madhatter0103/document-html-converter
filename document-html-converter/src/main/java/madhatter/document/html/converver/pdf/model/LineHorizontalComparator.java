/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.model;

import madhatter.document.html.converver.pdf.converter.PDFHTMLExtractor.LineItem;
import java.util.Comparator;
import lombok.Data;
import org.apache.pdfbox.text.TextPosition;

/**
 *
 * @author madhatter
 */
@Data
public class LineHorizontalComparator implements Comparator {

    private float lowerLeftX = 0.0f;
    private float lowerLeftY = 0.0f;
    private float adjustPageWidth = 0.0f;

    /**
     *
     * @param o1
     * @param o2
     * @return
     */
    public int compare(Object o1, Object o2) {

        LineItem item1 = (LineItem) o1;
        LineItem item2 = (LineItem) o2;


        int r1 = 0, r2 = 0;
        float x1 = 0.0f, x2 = 0.0f;
        if(item1.isWordSeparator()) {
            r1 = item1.getLastTextPosition().getRotation();
            x1 = getAdjustX(item1.getLastTextPosition()) + getAdjustWidth(item1.getLastTextPosition());
        } else {
            r1 = item1.getTextPosition().getRotation();
            x1 = getAdjustX(item1.getTextPosition());
        }
        
        if(item2.isWordSeparator()) {
            r2 = item2.getLastTextPosition().getRotation();
            x2 = getAdjustX(item2.getLastTextPosition()) + getAdjustWidth(item2.getLastTextPosition());
        } else {
            r2 = item2.getTextPosition().getRotation();
            x2 = getAdjustX(item2.getTextPosition());
        }

        if(r1 != r2) 
            return 0;
        
        switch (r1) {
            case 0:
                if (x1 > x2) {
                    return 1;
                } else if (x1 < x2) {
                    return -1;
                } else if (x1 == x2) {
                    return 0;
                }
            case 180:
                if (x1 > x2) {
                    return -1;
                } else if (x1 < x2) {
                    return 1;
                } else if (x1 == x2) {
                    return 0;
                }
            case 90:
            case 270:
                return 0;
            default:
                return 0;
        }
    }

    /**
     *
     * @param position
     * @return
     */
    private float getAdjustX(TextPosition position) {

        float ltx = 0.0f;
        switch (position.getRotation()) {
            case 0:
                ltx = position.getTextMatrix().getValue(2, 0) - this.lowerLeftX;
                break;
            case 90:
                ltx = position.getTextMatrix().getValue(2, 1) - this.lowerLeftY;
                break;
            case 180:
                ltx = this.adjustPageWidth - position.getTextMatrix().getValue(2, 0);
                break;
            case 270:
                ltx = this.adjustPageWidth - position.getTextMatrix().getValue(2, 1) - getAdjustWidth(position);
                break;
            default:
                break;
        }

        return ltx;
    }

    /**
     *
     * @param position
     * @return
     */
    private float getAdjustWidth(TextPosition position) {

        float width = 0.0f, scale = 0.0f;

        switch ((int) position.getDir()) {
            case 0:
            case 180:
                scale = position.getTextMatrix().getValue(0, 0);
                break;
            case 90:
            case 270:
                scale = position.getTextMatrix().getValue(0, 1);
                break;
            default:
                break;
        }

        switch (position.getRotation()) {
            case 0:
            case 180:
                if (position.getEndX() - position.getTextMatrix().getValue(2, 0) == 0.0f) {
                    width = scale;
                } else {
                    if (Math.abs(position.getEndX() - position.getTextMatrix().getValue(2, 0)) > Math.abs(scale)) {
                        width = scale;
                    } else {
                        width = position.getEndX() - position.getTextMatrix().getValue(2, 0);
                    }
                }
                break;
            case 90:
            case 270:
                if (position.getEndY() - position.getTextMatrix().getValue(2, 1) == 0.0f) {
                    width = scale;
                } else {
                    if (Math.abs(position.getEndY() - position.getTextMatrix().getValue(2, 1)) > Math.abs(scale)) {
                        width = scale;
                    } else {
                        width = position.getEndY() - position.getTextMatrix().getValue(2, 1);
                    }
                }
                break;
            default:
                break;
        }
        return width;
    }

}
