/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.model;

import lombok.Data;
import org.json.simple.JSONObject;

/**
 *
 * @author madhatter
 */
@Data
public class ClassStyle {
    String styleName;
    String resource;
    
    public JSONObject toJSON() {
        JSONObject obj = new JSONObject();
        
        obj.put("styleName", styleName);
        obj.put("resource", resource);
        
        return obj;
    }
}
