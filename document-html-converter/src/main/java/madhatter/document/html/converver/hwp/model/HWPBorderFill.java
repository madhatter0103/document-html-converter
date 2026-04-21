/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import madhatter.document.html.converver.hwp.converter.HWPHTMLExtractor;
import madhatter.document.html.converver.util.BitFlag;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPBorderFill {

    private static final String UNIT = "pt";
    private String resource;

    public HWPBorderFill(byte[] record) {

        StringBuilder borderStyle = new StringBuilder();
        int property = LittleEndian.getUShort(record, 0);
        
        
        if (BitFlag.getBitValueFromBinaryStringFormat(property, 2, 4) != 0) { //010 slash
            //26 종류 //27굵기 
            borderStyle.append(String.format("background: linear-gradient(to right bottom, white, white 48%%, %s 49%%, %s 51%%, white 52%%, white) !important;",
                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 28)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 28))));
        }

        if (BitFlag.getBitValueFromBinaryStringFormat(property, 5, 7) != 0) { //010 back slash

            borderStyle.append(String.format("background: linear-gradient(to right top, white, white 48%%, %s 49%%, %s 51%%, white 52%%, white) !important;",
                    HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 28)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 28))));
        }
        
        if (LittleEndian.getUByte(record, 2) > 0) { //left 
            borderStyle.append(String.format("border-left:%s%s %s %s;",
                    HWPHTMLExtractor.getBoderThickness(LittleEndian.getUByte(record, 3)), UNIT,
                    HWPHTMLExtractor.getBoderType(LittleEndian.getUByte(record, 2)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 4))
            ));
        }

        if (LittleEndian.getUByte(record, 8) > 0) { //right 
            borderStyle.append(String.format("border-right:%s%s %s %s;",
                    HWPHTMLExtractor.getBoderThickness(LittleEndian.getUByte(record, 9)), UNIT,
                    HWPHTMLExtractor.getBoderType(LittleEndian.getUByte(record, 8)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 10))
            ));
        }

        if (LittleEndian.getUByte(record, 14) > 0) { //top 
            borderStyle.append(String.format("border-top:%s%s %s %s;",
                    HWPHTMLExtractor.getBoderThickness(LittleEndian.getUByte(record, 15)), UNIT,
                    HWPHTMLExtractor.getBoderType(LittleEndian.getUByte(record, 14)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 16))
            ));
        }

        if (LittleEndian.getUByte(record, 20) > 0) { //bottom
            borderStyle.append(String.format("border-bottom:%s%s %s %s;",
                    HWPHTMLExtractor.getBoderThickness(LittleEndian.getUByte(record, 21)), UNIT,
                    HWPHTMLExtractor.getBoderType(LittleEndian.getUByte(record, 20)), HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 22))
            ));
        }
        
        //채우기 정보 존재 
        if(record.length > 32) {
           
            long fillType = LittleEndian.getUInt(record, 32);
            
            if(fillType == 1) { //단색채우기
                borderStyle.append("background-color : ").append(HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, 36))).append(";");
            }
            
            if(fillType == 2) { //그라데이션 채우기
                //System.out.println("그라데이션 " + record.length + ":" + LittleEndian.getShort(record, 46));
                
            }
            
            if(fillType == 4) { //이미지 채우기
                //System.out.println("이미지 " + fillType);
            }
            
            
        }
        
        //채우기 정보 추가 
        this.resource = borderStyle.toString();
    }
}
