/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import lombok.Data;

/**
 *
 * @author madhatter
 */
@Data
public class HWPNoteConfig {
    
    private String type; //footNote, endNote
    private String prefixChar;
    private String suffixChar;
    private int startNum;
    private double lineLength;
    private int lineMarginTop;
    private int lineMarginBottom;
    private int lineMarginSpace;
    private String lineType;
    private int lineWidth;
    private String lineColor;
    
}
