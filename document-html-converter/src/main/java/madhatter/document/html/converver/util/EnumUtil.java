/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

/**
 *
 * @author madhatter
 */
public class EnumUtil {

    /**
     * @param <T>
     * @param enumList
     * @param value
     * @return
     */
    public static <T extends Enum> T parse(Enum[] enumList, String value) {
        if (value != null) {
            value = value.trim();
            for (Enum val : enumList) {
                if (val.toString().equalsIgnoreCase(value)) {
                    return (T) val;
                }
            }
        }
        throw new IllegalArgumentException("can not parse [" + value + "]");
    }
}
