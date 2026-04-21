/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import lombok.Data;

/**
 *
 * @author madhatter
 */
@Data
public class XWPFTableWidth {

    public final float width;

    public final boolean percentUnit;

    public XWPFTableWidth(float width, boolean percentUnit) {
        this.width = width;
        this.percentUnit = percentUnit;
    }
}
