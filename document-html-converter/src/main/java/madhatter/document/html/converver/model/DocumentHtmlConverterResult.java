/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.model;

import java.util.List;
import lombok.Data;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/**
 *
 * @author madhatter
 */
@Data
public class DocumentHtmlConverterResult {

    private int statusCode = 0;
    private String message;
    private String fileName;
    private List<ClassStyle> classStyles;

    private List<String> pages;

    /**
     *
     * @return
     */
    public JSONObject toJSON() {

        JSONObject obj = new JSONObject();

        obj.put("fileName", fileName);

        JSONArray styleArr = new JSONArray();
        JSONArray arr = new JSONArray();
        for (ClassStyle classStyle : classStyles) {
            styleArr.add(classStyle.toJSON());
        }
        obj.put("sourceClassStyles", styleArr);
        for (String str : pages) {
            arr.add(str);
        }
        obj.put("pages", arr);
        return obj;
    }

}
