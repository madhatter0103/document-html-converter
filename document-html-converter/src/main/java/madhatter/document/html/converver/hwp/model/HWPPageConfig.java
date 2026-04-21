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
public class HWPPageConfig {
    private long width;
    private long height;
    private long marginLeft;
    private long marginRight;
    private long marginTop;
    private long marginBottom;
    
    private long marginHeader;
    private long marginFooter;
    
    private boolean paperHorizontal; //false 좁게, true : 넓게  
    private int editMethod; //0 한쪽 편집, 1 : 맞쪽 편집, 2 : 위로 넘기기 
}
