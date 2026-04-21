/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.util.ByteUtil;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPStyle {
    
    private String styleName;
    private int paraShapeRefId;
    private int charShapeRefId;
    private int property;
    private int nextStyleRefId;
    
    public HWPStyle(byte[] record) {
        
        try {
            int offset = 0;
            int len = LittleEndian.getShort(record, offset);
            offset += 2;
            styleName = ByteUtil.wordArrayToString(ByteUtil.getBytes(record, 2, 2 * len));
            offset += len * 2;
            len = LittleEndian.getShort(record, offset);
            offset += 2;
            offset += len * 2;
            property = LittleEndian.getUByte(record, offset);
            offset += 1;
            nextStyleRefId = LittleEndian.getUByte(record, offset);
            offset += 1;
            
            paraShapeRefId  = LittleEndian.getUShort(record, offset+2);
            charShapeRefId = LittleEndian.getUShort(record, offset+4);
            
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
