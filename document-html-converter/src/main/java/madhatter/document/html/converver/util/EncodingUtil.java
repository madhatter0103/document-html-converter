/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import com.ibm.icu.text.CharsetDetector;
import com.ibm.icu.text.CharsetMatch;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.mozilla.universalchardet.UniversalDetector;

/**
 *
 * @author madhatter
 */
public class EncodingUtil {

    private static final double RELIABLE_RATIO = 0.97;

    /**
     *
     * @param str
     * @return
     */
    public static String escapeInvalidString(String str) {

        try {
            char[] charBuffer = str.toCharArray();

            for (int i = 0; i < charBuffer.length; i++) {

                if (charBuffer[i] == '\0') {
                    charBuffer[i] = ' ';
                }
                if (Character.isIdentifierIgnorable(charBuffer[i])) {
                    charBuffer[i] = ' ';
                }
                if (isInvalidXMLCharset(charBuffer[i])) {
                    charBuffer[i] = ' ';
                }

                if (isSurrogate(charBuffer[i])) {
                    charBuffer[i] = ' ';
                }
                if (!Character.isDefined(charBuffer[i])) {
                    charBuffer[i] = ' ';
                }

            }

            return String.valueOf(charBuffer);

        } catch (Exception e) {
            return "";

        }
    }

    /**
     *
     * @param c
     * @return
     */
    private static boolean isInvalidXMLCharset(char c) {
        //Basically in XML 1.0, all characters below 0x20 is disallowed, except 0x9 (TAB), 0xA (CR?), 0xD (LF?) 
        if (0x00 <= c && c < 0x20) {
            if (c != 0x09 && c != 0x0A && c != 0x0D) {
                return true;
            }
        }
        return false;
    }

    /**
     *
     * @param c
     * @return
     */
    private static boolean isSurrogate(char c) {
        if (Character.isHighSurrogate(c) || Character.isLowSurrogate(c)) {
            return true;
        }
        return false;
    }

    /**
     * 
     * @param sourceContent
     * @return
     * @throws DocumentHtmlConverterException
     * @throws Exception 
     */
    public static String detectEncoding(byte[] sourceContent) throws DocumentHtmlConverterException, Exception {
        // UTF-16
        if (sourceContent[0] == (byte) 0xFE && sourceContent[1] == (byte) 0xFF) // UTF-16be
        {
            return "UTF-16";
        } else if (sourceContent[0] == (byte) 0xFF && sourceContent[1] == (byte) 0xFE) // UTF-16le
        {
            return "UTF-16";
        }

        // UTF-8 (ASCII)
        double ratio = getDefinedRatio(sourceContent, "UTF-8");
        if (ratio >= RELIABLE_RATIO) {
            return "UTF-8";
        }

        // CP949 (EUC-KR)
        ratio = getDefinedRatio(sourceContent, "CP949");
        if (ratio >= RELIABLE_RATIO) {
            return "CP949";
        }

        CharsetDetector detector = new CharsetDetector();
        detector.setText(sourceContent);
        CharsetMatch cm = detector.detect();
        if (cm != null) {
            int confidence = cm.getConfidence();
            if (confidence > 50) {
                return cm.getName();
            }
        }

        throw new DocumentHtmlConverterException("Undetectable encoding.", 30208);
    }

    /**
     *
     * @param text
     * @return
     * @throws IOException
     */
    public static String detectEncoding(String text) throws IOException {
        byte[] buf = new byte[4096];

        InputStream fis = new ByteArrayInputStream(text.getBytes());
        UniversalDetector detector = new UniversalDetector(null);

        int nread;
        while ((nread = fis.read(buf)) > 0 && !detector.isDone()) {
            detector.handleData(buf, 0, nread);
        }
        detector.dataEnd();
        String encoding = detector.getDetectedCharset();
        detector.reset();

        return encoding;
    }

    /**
     *
     * @param sourceContent
     * @param encoding
     * @return
     * @throws Exception
     */
    private static double getDefinedRatio(byte[] sourceContent, String encoding) throws Exception {
        String str = new String(sourceContent, encoding);
        int definedNum = 0;
        for (int i = 0; i < str.length(); i++) {
            int codePoint = str.codePointAt(i);
            if (codePoint < 0xFFFD) {
                definedNum++;
            }
        }
        double ratio = (double) definedNum / str.length();
        return ratio;
    }
}
