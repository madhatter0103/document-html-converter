/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.hwp.converter.HWPHTMLExtractor;
import madhatter.document.html.converver.util.BitFlag;
import java.util.List;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPCharShape {

    private static final String UNIT = "pt";
    private static final int SIZE_PER_PT = CommonConstant.SIZE_PER_PT.toInt();
    private static final int BORDER_SIZE_PER_PT = CommonConstant.BORDER_SIZE_PER_PT.toInt();

    private String resource;

    public HWPCharShape(byte[] record, List<HWPFaceName> fontNames) {
        
        StringBuilder charStyle = new StringBuilder();
        int property = Long.valueOf(LittleEndian.getUInt(record, 46)).intValue();
        
        //0 index 한글
        charStyle.append("font-family:").append(fontNames.get(LittleEndian.getShort(record, 0)).getFontFamily()).append(";");
        
        //52 
        charStyle.append("color:").append(HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 52))).append(";");
        charStyle.append("font-size:").append(LittleEndian.getInt(record, 42) / SIZE_PER_PT).append(UNIT).append(";");

        if (BitFlag.isOn(property, 0)) {
            charStyle.append("font-style: italic;");
        }

        if (BitFlag.isOn(property, 1)) {
            charStyle.append("font-weight: bold;");
        }
        int underLineType = BitFlag.getBitValueFromBinaryStringFormat(property, 2, 3);
        if (underLineType > 0) {
            charStyle.append(String.format("text-decoration:%s %s %s;", 
                    underLineType == 1 ? "underline" : "overline",
                    HWPHTMLExtractor.getUnderLineType(BitFlag.getBitValueFromBinaryStringFormat(property, 4, 7)),
                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 56))));
        }

//        if (BitFlag.isOn(property, 2) && BitFlag.isOn(property, 3)) {
//            charStyle.append(String.format("text-decoration:line-through %s #%s;", HWPHTMLExtractor.getBoderType(LittleEndian.getUByte(record, 47)),
//                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 60))));
//        }

        int outLineType = BitFlag.getBitValueFromBinaryStringFormat(property, 8, 10);
        if(outLineType > 0 ) {
            charStyle.append(String.format("outline:%s %s;", 
                    HWPHTMLExtractor.getOutLineType(BitFlag.getBitValueFromBinaryStringFormat(property, 8, 10)),
                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 56))));
        }
       
        int shadowType = BitFlag.getBitValueFromBinaryStringFormat(property, 11, 12);
        if(shadowType > 0) {
            charStyle.append(String.format("text-shadow : %s%s %s%s %s;",
                    (LittleEndian.getUByte(record, 50) / BORDER_SIZE_PER_PT), UNIT,
                    (LittleEndian.getUByte(record, 51) / BORDER_SIZE_PER_PT), UNIT,
                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 68))));
        }

        this.resource = charStyle.toString();
    }
}
