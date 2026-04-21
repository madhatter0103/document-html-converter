/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.util.BitFlag;
import madhatter.document.html.converver.util.ByteUtil;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPPictureData {
    
    private int id;
    private String fileName;
    private byte[] content;
    private String extenstion;
    
    
    private int uniqueId;
    private int properties; //폭의 기준(bit 15~17), , 높이 기준(bit 18-19)만 필요할듯 
    private int offsetY;
    private int offsetX;
    
    private int width;
    private int height;
    
    private short marginLeft;
    private short marginRight;
    private short marginTop;
    private short marginBottom;
    
    /**
     * 
     */
    public HWPPictureData() {
        
    }
    /**
     * 
     * @param record 
     */
    public HWPPictureData(byte[] record) {
        
        int property = LittleEndian.getUShort(record, 0);
        //System.out.println(BitFlag.getBitValueFromBinaryStringFormat(property, 4, 5));
        if(BitFlag.getBitValueFromBinaryStringFormat(property, 0, 3) == 0x0001) {
            id = LittleEndian.getUShort(record, 2);
            try {
               extenstion = ByteUtil.wordArrayToString(ByteUtil.getBytes(record, 6, 2 * LittleEndian.getShort(record, 4)));
               
            } catch(Exception e) {
                e.printStackTrace();
            }
        }
    }
    

    
}
