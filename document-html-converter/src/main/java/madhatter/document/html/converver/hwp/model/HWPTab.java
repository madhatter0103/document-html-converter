/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.hwp.converter.HWPHTMLExtractor;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPTab {
    
    private int count;
    private int position;
    private String boderThickness;
    
    public HWPTab(byte[] record) {
        count = LittleEndian.getInt(record, 4);
        if(count > 0) {
            position = LittleEndian.getInt(record, 8) / CommonConstant.SIZE_PER_PT.toInt();
            boderThickness = HWPHTMLExtractor.getBoderThickness(LittleEndian.getUByte(record, 14));
        }
    }
}
