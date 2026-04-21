/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

/**
 *
 * @author madhatter
 */
public class HWPUtil {
 
    /**
     *
     * @param ctrlID
     */
    public static String make_4CHID(byte[] ctrlID) {
        if (ctrlID.length != 4) {
            return "";
        }

        StringBuilder ctrlStr = new StringBuilder(ctrlID.length);

        for (int i = ctrlID.length - 1; i >= 0; i--) {
            ctrlStr.append((char) ctrlID[i]);
        }
        return ctrlStr.toString();
    }
}
