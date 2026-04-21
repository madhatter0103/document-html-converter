/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.converter;

import java.io.File;

/**
 *
 * @author madhatter
 */
public abstract class HTMLConverterFactory {

    abstract HTMLConverter createConveter(File file) throws Exception;

}
