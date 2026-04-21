/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import lombok.Data;
import org.apache.poi.sl.usermodel.AutoShape;

/**
 *
 * @author madhatter
 */
@Data
public class SlideAutoShape {
    private AutoShape autoShape;
    private double left;
    private double top;
    private double width;
    private double height;
}
