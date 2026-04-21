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
public class HWPFaceName {

    private String fontName;
    private String fontFamily;

    public HWPFaceName(byte[] record) {

        fontName = "";
        fontFamily = "";
        try {
            int offset = 0;
            offset += 1;
            int len = LittleEndian.getShort(record, offset);
            offset += 2;
            this.fontName = ByteUtil.wordArrayToString(ByteUtil.getBytes(record, offset, 2 * len));
            offset += (2 * len);

            offset += 1;

            int b_len;
            //           
            if ((record[0] & 0x80) == 0x80) { //대체 글꼴 
                b_len = LittleEndian.getShort(record, offset);
                offset += (2 * b_len);
            }

            offset += 10;  //글꼴 유형정보

            if ((record[0] & 0x20) == 0x20) { //기본 글꼴 
                offset += 1; //스펙문서와 다르니 주의!!!

                int size = (record.length - offset) / 2;
                this.fontFamily = ByteUtil.wordArrayToString(ByteUtil.getBytes(record, offset, size * 2));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
