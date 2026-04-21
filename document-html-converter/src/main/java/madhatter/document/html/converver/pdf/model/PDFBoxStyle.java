/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.model;

import lombok.Data;

/**
 *
 * @author madhatter
 */
@Data
public class PDFBoxStyle {

    public static final String defaultColor = "#000000";
    public static final String defaultFontWeight = "normal";
    public static final String defaultFontStyle = "normal";
    public static final String defaultPosition = "absolute";
    public static final String transparentColor = "rgba(0,0,0,0)";

    private String units;

    private String fontFamily;
    private float fontSize;
    private String fontWeight;
    private String fontStyle;
    private float lineHeight;
    private float wordSpacing;
    private float letterSpacing;
    private String color;
    private String strokeColor;

    private String position;
    private float left;
    private float top;

    /**
     *
     * @param units
     */
    public PDFBoxStyle(String units) {
        this.units = new String(units);
        fontFamily = null;
        fontSize = 0;
        fontWeight = null;
        fontStyle = null;
        lineHeight = 0;
        wordSpacing = 0;
        letterSpacing = 0;
        color = null;
        position = null;
        left = 0;
        top = 0;
    }

    /**
     *
     * @param src
     */
    public PDFBoxStyle(PDFBoxStyle src) {
        this.units = new String(src.units);
        fontFamily = src.fontFamily == null ? null : new String(src.fontFamily);
        fontSize = src.fontSize;
        fontWeight = src.fontWeight == null ? null : new String(src.fontWeight);
        fontStyle = src.fontStyle == null ? null : new String(src.fontStyle);
        lineHeight = src.lineHeight;
        wordSpacing = src.wordSpacing;
        letterSpacing = src.letterSpacing;
        color = src.color == null ? null : new String(src.color);
        position = src.position == null ? null : new String(src.position);
        left = src.left;
        top = src.top;
        strokeColor = src.strokeColor;
    }

    public String toString() {
        StringBuilder ret = new StringBuilder();
        if (position != null && !position.equals(defaultPosition)) {
            appendString(ret, "position", position);
        }
//        appendLength(ret, "top", top);
//        appendLength(ret, "left", left);
        appendLength(ret, "line-height", lineHeight);
        if (fontFamily != null) {
            appendString(ret, "font-family", fontFamily);
        }
        if (fontSize != 0) {
            appendLength(ret, "font-size", fontSize);
        }
        if (fontWeight != null && !defaultFontWeight.equals(fontWeight)) {
            appendString(ret, "font-weight", fontWeight);
        }
        if (fontStyle != null && !defaultFontStyle.equals(fontStyle)) {
            appendString(ret, "font-style", fontStyle);
        }
        if (wordSpacing != 0) {
            appendLength(ret, "word-spacing", wordSpacing);
        }
        if (letterSpacing != 0) {
            appendLength(ret, "letter-spacing", letterSpacing);
        }
        if (color != null && !defaultColor.equals(color)) {
            appendString(ret, "color", color);
        }
        if (strokeColor != null && !strokeColor.equals(transparentColor)) {
            appendString(ret, "font-weight", "bold");
            //ret.append(createTextStrokeCss(strokeColor));
        }

        return ret.toString();
    }

    /**
     *
     * @param s
     * @param propertyName
     * @param value
     */
    private void appendString(StringBuilder s, String propertyName, String value) {
        s.append(propertyName);
        s.append(':');
        s.append(value);
        s.append(';');
    }

    /**
     *
     * @param s
     * @param propertyName
     * @param value
     */
    private void appendLength(StringBuilder s, String propertyName, float value) {
        s.append(propertyName);
        s.append(':');
        s.append(formatLength(value));
        s.append(';');
    }

    /**
     *
     * @param length
     * @return
     */
    public String formatLength(float length) {
        return (float) length + units;
    }

    /**
     *
     * @param color
     * @return
     */
    private String createTextStrokeCss(String color) {
        // text shadow fall back for non webkit, gets disabled in default style sheet
        // since can't use @media in inline styles
        String strokeCss = "-webkit-text-stroke: %color% 1px ;"
                + "text-shadow:"
                + "-1px -1px 0 %color%, "
                + "1px -1px 0 %color%,"
                + "-1px 1px 0 %color%, "
                + "1px 1px 0 %color%;";

        return strokeCss.replaceAll("%color%", color);
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((color == null) ? 0 : color.hashCode());
        result = prime * result + ((strokeColor == null) ? 0 : strokeColor.hashCode());
        result = prime * result
                + ((fontFamily == null) ? 0 : fontFamily.hashCode());
        result = prime * result + Float.floatToIntBits(fontSize);
        result = prime * result
                + ((fontStyle == null) ? 0 : fontStyle.hashCode());
        result = prime * result
                + ((fontWeight == null) ? 0 : fontWeight.hashCode());
        result = prime * result + Float.floatToIntBits(letterSpacing);
        result = prime * result + Float.floatToIntBits(wordSpacing);
        return result;
    }

    /**
     *
     * @param obj
     * @return
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        PDFBoxStyle other = (PDFBoxStyle) obj;
        if (color == null) {
            if (other.color != null) {
                return false;
            }
        } else if (!color.equals(other.color)) {
            return false;
        }
        if (strokeColor == null) {
            if (other.strokeColor != null) {
                return false;
            }
        } else if (!strokeColor.equals(other.strokeColor)) {
            return false;
        }
        if (fontFamily == null) {
            if (other.fontFamily != null) {
                return false;
            }
        } else if (!fontFamily.equals(other.fontFamily)) {
            return false;
        }
        if (Float.floatToIntBits(fontSize) != Float
                .floatToIntBits(other.fontSize)) {
            return false;
        }
        if (fontStyle == null) {
            if (other.fontStyle != null) {
                return false;
            }
        } else if (!fontStyle.equals(other.fontStyle)) {
            return false;
        }
        if (fontWeight == null) {
            if (other.fontWeight != null) {
                return false;
            }
        } else if (!fontWeight.equals(other.fontWeight)) {
            return false;
        }
        if (Float.floatToIntBits(letterSpacing) != Float
                .floatToIntBits(other.letterSpacing)) {
            return false;
        }
        if (Float.floatToIntBits(wordSpacing) != Float
                .floatToIntBits(other.wordSpacing)) {
            return false;
        }
        return true;
    }

}
