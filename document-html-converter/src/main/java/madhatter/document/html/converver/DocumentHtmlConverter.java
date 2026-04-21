package madhatter.document.html.converver;

import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.converter.HTMLConverterFactoryProvider;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.DocumentHtmlConverterResult;
import java.io.File;
import madhatter.document.html.converver.constant.CommonConstant;
import org.apache.poi.openxml4j.util.ZipSecureFile;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author madhatter
 */
public class DocumentHtmlConverter {

    /**
     *
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.util.Arrays.useLegacyMergeSort", "true");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("tika.config", "tika-config.xml");

        try {
            String input = "input-file-full-path";
            HTMLConverterFactoryProvider provider = new HTMLConverterFactoryProvider();
            HTMLConverter sourceConverter = provider.createConveter(new File(input));
            sourceConverter.convertHTML();
            
        } catch (DocumentHtmlConverterException de) {
            de.printStackTrace();
            Log.writeLog(Log.ERROR, "view", "document-html-converter", de.getMessage(), true, de.getErrCode());
        } catch (RuntimeException re) {
            re.printStackTrace();
            Log.writeLog(Log.ERROR, "view", "document-html-converter", re.getMessage(), true, 30100);
        } catch (Exception e) {
            e.printStackTrace();
            Log.writeLog(Log.ERROR, "view", "document-html-converter", e.getMessage(), true, 30101);
        }
    }

    /**
     *
     * @param filePath
     * @return
     */
    public static DocumentHtmlConverterResult convert(String filePath) {
        System.setProperty("java.util.Arrays.useLegacyMergeSort", "true");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("tika.config", "tika-config.xml");

        DocumentHtmlConverterResult result = new DocumentHtmlConverterResult();
        try {

            File file = new File(filePath);
            if (!file.exists()) {
                throw new DocumentHtmlConverterException(String.format("'%s' (source) file does not exist.", filePath), 30102);
            }

            result = convert(file);
            result.setStatusCode(0);
            return result;

        } catch (DocumentHtmlConverterException de) {
            result.setStatusCode(de.getErrCode());
            result.setMessage(de.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", de.getMessage(), false, de.getErrCode());
        } catch (RuntimeException re) {
            result.setStatusCode(30100);
            result.setMessage(re.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", re.getMessage(), false, 30100);
        } catch (Exception e) {
            result.setStatusCode(30101);
            result.setMessage(e.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", e.getMessage(), false, 30101);
        }

        return result;
    }

    /**
     *
     * @param filePath
     * @param stylePrefix
     * @return
     */
    public static DocumentHtmlConverterResult convert(String filePath, String stylePrefix) {
        System.setProperty("java.util.Arrays.useLegacyMergeSort", "true");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("tika.config", "tika-config.xml");

        DocumentHtmlConverterResult result = new DocumentHtmlConverterResult();
        try {

            File file = new File(filePath);
            if (!file.exists()) {
                throw new DocumentHtmlConverterException(String.format("'%s' (source) file does not exist.", filePath), 30102);
            }

            result = convert(file, stylePrefix);
            result.setStatusCode(0);
            return result;

        } catch (DocumentHtmlConverterException de) {
            result.setStatusCode(de.getErrCode());
            result.setMessage(de.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", de.getMessage(), false, de.getErrCode());
        } catch (RuntimeException re) {
            result.setStatusCode(30100);
            result.setMessage(re.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", re.getMessage(), false, 30100);
        } catch (Exception e) {
            result.setStatusCode(30101);
            result.setMessage(e.getMessage());
            Log.writeLog(Log.ERROR, "view", "document-html-converter", e.getMessage(), false, 30101);
        }

        return result;
    }

    /**
     *
     * @param file
     * @param stylePrefix
     * @return
     * @throws Exception
     */
    private static DocumentHtmlConverterResult convert(File file, String stylePrefix) throws Exception {

        ZipSecureFile.setMinInflateRatio(CommonConstant.MIN_INFLATE_RATIO.toFloat());
        if (!file.exists()) {
            throw new DocumentHtmlConverterException(String.format("'%s' (source) file does not exist.", file.getAbsolutePath()), 30102);
        }

        HTMLConverterFactoryProvider provider = new HTMLConverterFactoryProvider();
        HTMLConverter converter = provider.createConveter(file);
        converter.setClassStylePrefix(stylePrefix);

        DocumentHtmlConverterResult result = new DocumentHtmlConverterResult();

        result.setPages(converter.convertHTML());
        result.setClassStyles(converter.getClassStyles());

        return result;

    }

    /**
     *
     * @param file
     * @return
     * @throws Exception
     */
    private static DocumentHtmlConverterResult convert(File file) throws Exception {

        ZipSecureFile.setMinInflateRatio(CommonConstant.MIN_INFLATE_RATIO.toFloat());
        if (!file.exists()) {
            throw new DocumentHtmlConverterException(String.format("'%s' (source) file does not exist.", file.getAbsolutePath()), 30102);
        }

        HTMLConverterFactoryProvider provider = new HTMLConverterFactoryProvider();
        HTMLConverter converter = provider.createConveter(file);

        DocumentHtmlConverterResult result = new DocumentHtmlConverterResult();

        result.setPages(converter.convertHTML());
        result.setClassStyles(converter.getClassStyles());

        return result;

    }
}
