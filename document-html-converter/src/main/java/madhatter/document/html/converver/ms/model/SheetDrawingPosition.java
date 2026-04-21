/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import lombok.Data;
import org.apache.poi.ss.usermodel.PictureData;
import org.w3c.dom.Element;

/**
 *
 * @author madhatter
 */
@Data
public class SheetDrawingPosition {
    
    
    private String type;
    private int x1 = -1;
    private int x2 = -1;
    private int y1 = -1;
    private int y2 = -1;
    private int width;
    private int height;
    
    private PictureData pictureData;
    private Element element;
    
            
}
