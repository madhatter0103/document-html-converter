/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.model;

import lombok.Data;

/**
 *
 * @author madhatter
 */
@Data
public class CommonControl {
    
    String controlId;
    int level;
    
    public CommonControl(String controlId, int level) {
        this.controlId = controlId;
        this.level = level;
    }
}
