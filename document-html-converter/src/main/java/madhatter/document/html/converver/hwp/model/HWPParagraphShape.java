/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.hwp.converter.HWPHTMLExtractor;
import static madhatter.document.html.converver.hwp.converter.HWPHTMLExtractor.UNIT;
import madhatter.document.html.converver.util.BitFlag;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPParagraphShape {

    private static final int SIZE_PER_PT = CommonConstant.SIZE_PER_PT.toInt();
    
    private int id;
    private int tabId = -1;
    private int borderFillId = -1;
    private boolean pageBreak = false;
    private int level = 0;

    private String resource;

    public HWPParagraphShape(byte[] record) {

        StringBuilder paraStyle = new StringBuilder();
        int property = Long.valueOf(LittleEndian.getUInt(record, 0)).intValue();

        if (BitFlag.isOn(property, 19)) {
            pageBreak = true;
        }
        this.tabId = LittleEndian.getShort(record, 28);
        
        if (BitFlag.isOn(property, 28)) {
            this.borderFillId = LittleEndian.getShort(record, 32);
        }

        paraStyle.append("text-align:").append(
                HWPHTMLExtractor.getTextAlign(BitFlag.getBitValueFromBinaryStringFormat(property, 2, 4))
        ).append(";");

        paraStyle.append("vertical-align:").append(
                HWPHTMLExtractor.getVerticalAlign(BitFlag.getBitValueFromBinaryStringFormat(property, 20, 21))
        ).append(";");

        level = BitFlag.getBitValueFromBinaryStringFormat(property, 25, 27);
        
        //4, 8, 16, 20 
        //default 값임
//        paraStyle.append("margin-left:").append(LittleEndian.getInt(record, 4) / SIZE_PER_PT).append(UNIT).append(";");
//        paraStyle.append("margin-right:").append(LittleEndian.getInt(record, 8) / SIZE_PER_PT).append(UNIT).append(";");
//        paraStyle.append("margin-top:").append(LittleEndian.getInt(record, 16) / SIZE_PER_PT).append(UNIT).append(";");
//        paraStyle.append("margin-bottom:").append(LittleEndian.getInt(record, 20) / SIZE_PER_PT).append(UNIT).append(";");
        
        //34, 36, 38, 40
        paraStyle.append(String.format("margin-left:%.2f%s;" , (double)(LittleEndian.getShort(record, 34) / SIZE_PER_PT), UNIT));
        paraStyle.append(String.format("margin-right:%.2f%s;" , (double)(LittleEndian.getShort(record, 36) / SIZE_PER_PT), UNIT));
        paraStyle.append(String.format("margin-top:%.2f%s;" , (double)(LittleEndian.getShort(record, 38) / SIZE_PER_PT), UNIT));
        paraStyle.append(String.format("margin-bottom:%.2f%s;" , (double)(LittleEndian.getShort(record, 40) / SIZE_PER_PT), UNIT));

        this.resource = paraStyle.toString();
    }
}
