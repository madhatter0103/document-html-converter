/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.constant;

/**
 *
 * @author madhatter
 */
public enum HWPFieldCTRLConstant {
    
    UNKNOWN("%UNK"),
    DATE("%dte"),
    DOCDATE("%ddt"),
    PATH("%pat"),
    BOOK_MARK("%bmk"),
    MAIL_MERGE("%mmg"),
    CROSSREF("%xrf"),
    FORMULA("%fmu"),
    CLICK_HERE("%clk"),
    SUMMARY("%smr"),
    USER_INFO("%usr"),
    HYPERLINK("%hlk"),
    REVISION_SIGN("%sig"),
    REVISION_DELETE("%%*d"),
    REVISION_ATTACH("%%*a"),
    REVISION_CLIPPING("%%*C"),
    REVISION_SAW_TOOTH("%%*S"),
    REVISION_THINKING("%%*T"),
    REVISION_PRAISE("%%*P"),
    REVISION_LINE("%%*L"),
    REVISION_SIMPLE_CHANGE("%%*c"),
    REVISION_HYPERLINK("%%*h"),
    REVISION_LINE_ATTACH("%%*A"),
    REVISION_LINE_LINK("%%*i"),
    REVISION_LINE_TRANSFER("%%*t"),
    REVISION_RIGHT_MOVE("%%*r"),
    REVISION_LEFT_MOVE("%%*l"),
    REVISION_TRANSFER("%%*n"),
    REVISION_SIMPLE_INSERT("%%*e"),
    REVISION_SPLIT("%spl"),
    REVISION_CHANGE("%%mr"),
    MEMO("%%me"),
    PRIVATE_INFO_SECURITY("%cpr"),
    TABLE_OF_CONTENTS("%toc"),
    
    NONE("none");
    
    private String value;
    
    HWPFieldCTRLConstant(String value) {
        this.value = value;
    }
    /**
     *
     * @return
     */
    public String getValue() {
        return value;
    }
}
