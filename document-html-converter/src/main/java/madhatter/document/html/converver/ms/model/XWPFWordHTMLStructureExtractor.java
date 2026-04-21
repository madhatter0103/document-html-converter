/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

/**
 *
 * @author madhatter
 */
public class XWPFWordHTMLStructureExtractor {
    
    static final String EMPTY = "";

    public static final float TWIPS_PER_INCH = 1440.0f;
    public static final int TWIPS_PER_PT = 20;
    
    
    
    public static void addParagraphProperties( XWPFParagraph paragraph, StringBuilder style )
    {
        addIndent( paragraph, style );
        addJustification( paragraph, style );

    }
    
    /**
     * 
     * @param borders
     * @param where
     * @param style 
     */
    public static void addBorder( Borders borders, String where, StringBuilder style ) {
        if ( borders == null || borders.getValue() < 3 )
            return;

        if ( isEmpty( where ) )
        {
            style.append( "border:" );
        }
        else
        {
            style.append( "border-" );
            style.append( where );
        }

    }

    
    public static void addIndent( XWPFParagraph paragraph, StringBuilder style )
    {
        addIndent( style, "text-indent", paragraph.getFirstLineIndent() );

        addIndent( style, "margin-left", paragraph.getIndentFromLeft() );
        addIndent( style, "margin-right", paragraph.getIndentFromRight() );

        addIndent( style, "margin-top", paragraph.getSpacingBefore() );
        addIndent( style, "margin-bottom", paragraph.getSpacingAfter() );
    }

    /**
     * 
     * @param style
     * @param cssName
     * @param twipsValue 
     */
    private static void addIndent( StringBuilder style, final String cssName, final int twipsValue ) {
        if ( twipsValue == 0 )
            return;

        style.append(cssName).append(":").append(twipsValue / TWIPS_PER_INCH).append("in;");
    }
    
    /*
     * @param paragraph
     * @param style 
     */
    public static void addJustification( XWPFParagraph paragraph, final StringBuilder style ) {
        String justification = getJustification( paragraph.getFontAlignment() );
        if ( isNotEmpty( justification ) )
            style.append("text-align:").append(justification).append(";");
    }
    
    
    static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }
    
    static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    /**
     *  START(STJc.INT_START), // 1
        CENTER(STJc.INT_CENTER), // 2
        END(STJc.INT_END), // 3
        BOTH(STJc.INT_BOTH), // 4
        MEDIUM_KASHIDA(STJc.INT_MEDIUM_KASHIDA), // 5
        DISTRIBUTE(STJc.INT_DISTRIBUTE), // 6
        NUM_TAB(STJc.INT_NUM_TAB), // 7
        HIGH_KASHIDA(STJc.INT_HIGH_KASHIDA), // 8
        LOW_KASHIDA(STJc.INT_LOW_KASHIDA), // 9
        THAI_DISTRIBUTE(STJc.INT_THAI_DISTRIBUTE), // 10
        LEFT(STJc.INT_LEFT), // 11
        RIGHT(STJc.INT_RIGHT) // 12
     * @param js
     * @return 
     */
    private static String getJustification(int js) {
        switch (js) {
            case 1:
                return "start";
            case 2:
                return "center";
            case 3:
                return "end";
            case 4:
                return "justify";
            case 11:
                return "left";
            case 12:
                return "right";
        }
        return "";
    }
}
