/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.constant;

import madhatter.document.html.converver.util.EnumUtil;

/**
 *
 * @author madhatter
 */
public enum CommonConstant {
    LINE_SEPARATOR(System.getProperty("line.separator")),
    
    MIN_INFLATE_RATIO("-1.0"),
    BACKUP_PATH("../backup"),
    LIB_PATH("../lib"),
    
    SIZE_PER_PT("100"),
    BORDER_SIZE_PER_PT("8"),
    MM_POINT("2.8346456693"),
    TWIPS_PER_PT("20"),
    TWIPS_PER_INCH("1440"),

    PAGE_DEFAULT_CLASS("page_default"),
    SVGNS("http://www.w3.org/2000/svg");
    

    private String value;

    CommonConstant(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    public int toInt() {
        return Integer.parseInt(value);
    }
    
    public double toDouble() {
        return Double.parseDouble(value);
    }
    
    public float toFloat() {
        return Float.parseFloat(value);
    }

    public static CommonConstant parse(String value) {
        return EnumUtil.parse(values(), value);
    }
}
