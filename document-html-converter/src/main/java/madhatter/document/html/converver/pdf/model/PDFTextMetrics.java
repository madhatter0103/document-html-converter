/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.model;

import java.io.IOException;
import lombok.Data;
import org.apache.fontbox.util.BoundingBox;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.text.TextPosition;
import org.apache.pdfbox.util.Matrix;

/**
 *
 * @author madhatter
 */
@Data
public class PDFTextMetrics {

    private float x, baseline, width, height, pointSize, descent, ascent, fontSize;
    private PDFont font;

    public PDFTextMetrics(TextPosition textPosition, PDPage page) {
        x = getAdjustX(textPosition, page);
        baseline = getAdjustY(textPosition, page);
        font = textPosition.getFont();
        width = getAdjustWidth(textPosition);
        height = getAdjustHeight(textPosition);
        pointSize = textPosition.getFontSizeInPt();
        fontSize = textPosition.getYScale();
        //fontSize = getAdjustHeight(textPosition);
        ascent = getAscent();
        descent = getDescent();
    }

    /**
     * 시작점 + 마지막 textPosition의 x + width
     * @param textPosition
     * @param page 
     */
    public void append(TextPosition textPosition, PDPage page) {
        //width += getAdjustWidth(textPosition) - (x + width) + getAdjustWidth(textPosition);
        width = getAdjustX(textPosition, page) + getAdjustWidth(textPosition) - this.x;
        height = Math.max(height, getAdjustHeight(textPosition));
        ascent = Math.max(ascent, getAscent(textPosition.getFont(), getAdjustHeight(textPosition)));
        descent = Math.min(descent, getDescent(textPosition.getFont(), getAdjustHeight(textPosition)));
        //ascent = Math.max(ascent, getAscent(textPosition.getFont(), textPosition.getYScale()));
        //descent = Math.min(descent, getDescent(textPosition.getFont(), textPosition.getYScale()));
    }

    /**
     *
     * @return
     */
    public float getTop() {
        if (ascent != 0) {
            return baseline - ascent;
        } else {
            return baseline - getBoundingBoxAscent();
        }
    }

    /**
     *
     * @return
     */
    public float getBottom() {
        if (descent != 0) {
            return baseline - descent;
        } else {
            return baseline - getBoundingBoxDescent();
        }
    }

    /**
     *
     * @return
     */
    public float getAscent() {
        return getAscent(font, fontSize);
    }

    /**
     *
     * @return
     */
    public float getDescent() {
        final float descent = getDescent(font, fontSize);
        return descent > 0 ? -descent : descent; //positive descent is not allowed
    }

    /**
     *
     * @return
     */
    public float getBoundingBoxDescent() {
        return getBoundingBoxDescent(font, fontSize);
    }

    /**
     *
     * @return
     */
    public float getBoundingBoxAscent() {
        return getBoundingBoxAscent(font, fontSize);
    }

    /**
     *
     * @param font
     * @param fontSize
     * @return
     */
    public static float getBoundingBoxDescent(PDFont font, float fontSize) {
        try {
            BoundingBox bBox = font.getBoundingBox();
            float boxDescent = bBox.getLowerLeftY();
            return (boxDescent / 1000) * fontSize;
        } catch (IOException e) {
        }
        return 0.0f;
    }

    /**
     *
     * @param font
     * @param fontSize
     * @return
     */
    public static float getBoundingBoxAscent(PDFont font, float fontSize) {
        try {
            BoundingBox bBox = font.getBoundingBox();
            float boxAscent = bBox.getUpperRightY();
            return (boxAscent / 1000) * fontSize;
        } catch (IOException e) {
        }
        return 0.0f;
    }

    /**
     *
     * @param font
     * @param fontSize
     * @return
     */
    private static float getAscent(PDFont font, float fontSize) {
        try {
            return (font.getFontDescriptor().getAscent() / 1000) * fontSize;
        } catch (Exception e) {
        }
        return 0.0f;
    }

    /**
     *
     * @param font
     * @param fontSize
     * @return
     */
    private static float getDescent(PDFont font, float fontSize) {
        try {
            return (font.getFontDescriptor().getDescent() / 1000) * fontSize;
        } catch (Exception e) {
        }
        return 0.0f;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustX(TextPosition textPosition, PDPage page) {

        PDRectangle cropBox = page.getCropBox();
        Matrix textMatrix = textPosition.getTextMatrix();
        float ltx = 0.0f;

        switch (textPosition.getRotation()) {
            case 0:
                ltx = textMatrix.getValue(2, 0) - cropBox.getLowerLeftX();
                break;
            case 90:
                ltx = textMatrix.getValue(2, 1) - cropBox.getLowerLeftY();
                break;
            case 180:
                ltx = getAdjustPageWidth(page) - textMatrix.getValue(2, 0);
                break;
            case 270:
                ltx = getAdjustPageWidth(page) - textMatrix.getValue(2, 1) - getAdjustWidth(textPosition);
                break;
            default:
                break;
        }
        return ltx;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustY(TextPosition textPosition, PDPage page) {

        PDRectangle cropBox = page.getCropBox();
        Matrix textMatrix = textPosition.getTextMatrix();
        float lty = 0.0f;

        switch (textPosition.getRotation()) {
            case 0:
                lty = getAdjustPageHeight(page) - textMatrix.getValue(2, 1) - cropBox.getLowerLeftY();
                break;
            case 90:
                lty = textMatrix.getValue(2, 0) - cropBox.getLowerLeftX() - getAdjustWidth(textPosition);
                break;
            case 180:
                lty = textMatrix.getValue(2, 1) - cropBox.getLowerLeftY() - getAdjustHeight(textPosition);
                break;
            case 270:
                lty = getAdjustPageHeight(page) - textMatrix.getValue(2, 0) - getAdjustHeight(textPosition);
                break;
            default:
                break;
        }
        return lty;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustWidth(TextPosition textPosition) {

        float scale = 0.0f;

        // 방향에 따른 width scale 선정
        // org.apache.pdfbox.text.TextPosition.getDir 참고
        switch ((int) textPosition.getDir()) {
            // 0   : 좌에서 우
            // 180 : 우에서 좌
            case 0:
            case 180:
                scale = textPosition.getTextMatrix().getValue(0, 0);
                break;
            // 90  : 아래에서 위
            // 270 : 위에서 아래
            case 90:
            case 270:
                scale = textPosition.getTextMatrix().getValue(0, 1);
                break;
            default:
                break;
        }

        float distance = 0.0f;

        // 회전에 따른 width 정의
        switch (textPosition.getRotation()) {

            // X 축으로 계산
            case 0:
            case 180:
                // 다음 텍스트의 TranslateX - 현재 텍스트의 TranslateX
                distance = textPosition.getEndX() - textPosition.getTextMatrix().getValue(2, 0);
                break;
            // Y축으로 계산
            case 90:
            case 270:
                // 다음 텍스트의 TranslateY - 현재 텍스트의 TranslateY
                distance = textPosition.getEndY() - textPosition.getTextMatrix().getValue(2, 1);
                break;
            default:
                break;
        }

        if (distance == 0 || (Math.abs(distance) > Math.abs(scale)) || (Math.abs(distance) < Math.abs(scale) / 4)) {
            distance = scale;
        }

        return distance;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustHeight(TextPosition textPosition) {

        float scale = 0.0f;

        // 방향에 따른 height scale 선정
        // org.apache.pdfbox.text.TextPosition.getDir 참고
        switch ((int) textPosition.getDir()) {
            // 0   : 좌에서 우
            // 180 : 우에서 좌
            case 0:
            case 180:
                scale = textPosition.getTextMatrix().getValue(1, 1);
                break;
            // 90  : 아래에서 위
            // 270 : 위에서 아래
            case 90:
            case 270:
                scale = textPosition.getTextMatrix().getValue(1, 0);
                break;
            default:
                break;
        }

        float distance = 0.0f;
        switch (textPosition.getRotation()) {

            // Y 축으로 계산
            case 0:
            case 180:
                distance = textPosition.getEndY() - textPosition.getTextMatrix().getValue(2, 1);
                break;

            // X 축으로 계산
            case 90:
            case 270:
                distance = textPosition.getEndX() - textPosition.getTextMatrix().getValue(2, 0);
                break;
            default:
                break;
        }
        if (distance == 0 || (Math.abs(distance) > Math.abs(scale)) || (Math.abs(distance) < Math.abs(scale) / 4)) {
            distance = scale;
        }

        return distance;
    }

    /**
     *
     * @return
     */
    private float getAdjustPageWidth(PDPage page) {

        float width = 0.0f;
        PDRectangle cropBox = page.getCropBox();

        switch (page.getRotation()) {
            case 0:
            case 180:
                width = cropBox.getUpperRightX() - cropBox.getLowerLeftX();
                break;
            case 90:
            case 270:
                width = cropBox.getUpperRightY() - cropBox.getLowerLeftY();
                break;
            default:
                break;
        }
        return Math.abs(width);
    }

    /**
     *
     * @return
     */
    private float getAdjustPageHeight(PDPage page) {

        float height = 0.0f;
        PDRectangle cropBox = page.getCropBox();

        switch (page.getRotation()) {
            case 0:
            case 180:
                height = cropBox.getUpperRightY() - cropBox.getLowerLeftY();
                break;
            case 90:
            case 270:
                height = cropBox.getUpperRightX() - cropBox.getLowerLeftX();
                break;
            default:
                break;
        }
        return height;
    }

}
