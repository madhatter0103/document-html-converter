/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.model;

import java.io.IOException;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author madhatter
 */
@Data
@NoArgsConstructor
public class PDFFontStyle {
    String fontName;
    String fontFamily;
    String resource;
    
    /**
     * 
     */
    public PDFFontStyle(String fontName, String fontFamily, String resource) throws IOException {
        
        this.fontName = fontName;
        this.fontFamily = fontFamily;
        this.resource = resource;
    }
}
