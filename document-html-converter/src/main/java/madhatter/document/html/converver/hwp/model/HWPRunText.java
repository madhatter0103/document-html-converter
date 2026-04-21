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
public class HWPRunText {

    private String text;
    private int charShapeRefId;
    
    private int tabWidth;
    private int tabType;
    
}
