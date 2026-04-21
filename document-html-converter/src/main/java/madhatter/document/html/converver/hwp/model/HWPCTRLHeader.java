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
public class HWPCTRLHeader {
    private long ctrlId = -1;
    private long instanceId = -1;
    private int level; //custom
    private int top;
    private int left; 
    private int width;
    private int height;
    private int paddingTop;
    private int paddingBottom;
    private int paddingLeft;
    private int paddingRight;

    private int vertRelTo;  //0 : paper, 1 : page, 2 : para
    private int horzRelTo;  //0, 1 : page, 2 : column, 3 : para
    private String description;
    private String style;
    
}
