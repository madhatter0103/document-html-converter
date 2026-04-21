/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.converter;

import madhatter.document.html.converver.model.ClassStyle;
import java.io.Closeable;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author madhatter
 */
public interface HTMLConverter extends Closeable {

    List<String> convertHTML() throws Exception;
    
    List<ClassStyle> getClassStyles() throws Exception;
    
    void setClassStylePrefix(String classStylePrefix);

    Closeable getFilesystem();

    @Override
    default void close() throws IOException {
        Closeable fs = getFilesystem();
        if (fs != null) {
            fs.close();
        }

    }

}
