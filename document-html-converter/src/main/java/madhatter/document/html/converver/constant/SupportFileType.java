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
public enum SupportFileType {

    /**
     * ***PDF****
     */
    PDF(0, "pdf"),
    /**
     * ***한글****
     */
    HWP50(2, "hwp"),
    HWPML(3, "hwp"),
    HWPX(4, "hwpx"),
    OWPML(5, "owpml"),
    /**
     * ***MS****
     */
    WORD(10, "word"),
    DOC(11, "doc"),
    DOCX(12, "docx"),
    PPT(13, "ppt"),
    PPTX(14, "pptx"),
    XLS(15, "xls"),
    XLSX(16, "xlsx"),

    /**
     * ***OpenOffice****
     */
    ODF(30, "odf"),
    ODM(31, "odm"),
    ODP(32, "odp"),
    ODS(33, "ods"),
    ODT(34, "odt"),
    /**
     * ***기타****
     */
    RTF(40, "rtf"),
    NONE(-1, "");

    private int value;
    private String extension;

    private SupportFileType(int value, String extension) {
        this.value = value;
        this.extension = extension;
    }

    @Override
    public String toString() {
        return extension;
    }

    public int getValue() {
        return value;
    }

    /**
     *
     * @param extension
     * @return
     */
    public static SupportFileType parse(String extension) {

        try {
            if (extension == null || extension.equalsIgnoreCase("")) {
                return NONE;
            }
            return EnumUtil.parse(values(), extension);

        } catch (Exception e) {
            return NONE;
        }
    }

}
