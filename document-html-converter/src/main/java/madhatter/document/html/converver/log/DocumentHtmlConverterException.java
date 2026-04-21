/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.log;

/**
 *
 * @author madhatter
 */
public class DocumentHtmlConverterException extends Exception{
    private int errCode;

    public DocumentHtmlConverterException(String msg, int errCode) {
        super(msg);
        this.errCode = errCode;
    }

    public DocumentHtmlConverterException(String msg) {
        this(msg, 31000);
    }

    public int getErrCode() {
        return errCode;
    }
}
