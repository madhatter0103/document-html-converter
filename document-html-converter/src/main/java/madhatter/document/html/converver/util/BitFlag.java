/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

/**
 *
 * @author madhatter
 */
public class BitFlag {
    
    /**
     * 
     * @param mask
     * @param position
     * @return 
     */
    public static boolean isOn(int mask, int position) {
        int mask2 = 1 << position;
        return (mask & mask2) == mask2;
    }
    
    /**
     * 
     * @param b
     * @return 
     */
    public static String byteToBitStringFormat(Byte b) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            builder.append(((0x80 >>> i) & b) == 0 ? '0' : '1');
        }

        return builder.toString();
    }
    
    
    /**
     * 
     * @param mask
     * @param startPosition
     * @param endPosition
     * @return 
     */
    public static int getBitValueFromBinaryStringFormat(int mask, int startPosition, int endPosition) {
       int value = 0, seq = 0;
       
       String[] strArr = intToBinaryStringFormat(mask).split("");
       ArrayList<String> list = new ArrayList<String>(Arrays.asList(strArr));
       
       if(startPosition > list.size() || endPosition > list.size()) {
           return value;
       }
       Collections.reverse(list);
       
       for(int i=startPosition; i<=endPosition; i++) {
           if(list.get(i).equalsIgnoreCase("0")) {
               value += 0;
           } else {
               value += Math.pow(2, seq);
           }
           seq++;
       }
       
//       int mask2;
//        for(int i= startPosition; i<endPosition; i++) {
//            mask2 = 1 << i;
//            if((mask & mask2) == mask2) {
//                value += Math.pow(2, seq++);
//            }
//        }
       return value;
        
    }
    
    /**
     * 
     * @param value
     * @return 
     */
    public static String intToBinaryStringFormat(int value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 8 * 4; i++) {
            builder.append(((0x80000000 >>> i) & value) == 0 ? '0' : '1');
        }

        return builder.toString();
    }
    
    
}
