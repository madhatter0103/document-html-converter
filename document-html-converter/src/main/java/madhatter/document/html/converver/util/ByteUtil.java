/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.apache.commons.codec.binary.StringUtils;
import org.apache.poi.util.LittleEndian;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 *
 * @author madhatter
 */
public class ByteUtil {

    /**
     *
     * @param source
     * @param match
     * @return 실패인 경우 -1, 성공인 경우 해당 byte의 index 리턴
     */
    public static int find(byte[] source, byte[] match) {

        int sourceLen = source.length;
        int matchLen = match.length;

        if (matchLen > sourceLen) {
            return -1;
        }

        for (int i = 0; i < sourceLen - matchLen + 1; i++) {
            int j;
            for (j = 0; j < matchLen; j++) {
                if (source[i + j] != match[j]) {
                    break;
                }

            }
            if (j == matchLen) {
                return i;
            }
        }
        return -1;
    }

    /**
     *
     * @param source
     * @param match
     * @return
     */
    public static boolean startWith(byte[] source, byte[] match) {

        if ((source.length < match.length)) {
            return false;
        }

        for (int i = 0; i < match.length; i++) {
            if (source[i] != match[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 바이트 검사
     *
     * @param source
     * @param match
     * @return
     */
    public static boolean endsWith(byte[] source, byte[] match) {

        if ((source.length < match.length)) {
            return false;
        }

        int offset = source.length - 1;
        for (int i = match.length - 1; i >= 0; i--) {
            if (match[i] != source[offset]) {
                return false;
            }
            offset--;
        }
        return true;
    }

    /**
     *
     * @param source
     * @param offset
     * @param size
     * @return
     * @throws Exception
     */
    public static byte[] getBytes(byte[] source, int offset, int size) throws Exception {

        if (source.length <= 0 || offset < 0 || size <= 0 || source.length < offset + size) {
            throw new DocumentHtmlConverterException(String.format("ByteUtil.getBytes : Invalid parameter size source(%d), offset (%d), size(%d).", source.length, offset, size), 30209);
        }

        byte[] target = new byte[size];
        for (int i = 0; i < size; i++) {
            target[i] = source[offset + i];
        }

        return target;
    }

    /**
     *
     * @param source
     * @param offset
     * @return
     * @throws Exception
     */
    public static byte getByte(byte[] source, int offset) throws Exception {

        if (source.length <= 0 || offset < 0 || source.length <= offset) {
            throw new DocumentHtmlConverterException(String.format("ByteUtil.getByte : Invalid parameter size source(%d), offset (%d).", source.length, offset), 30210);
        }
        byte target = source[offset];

        return target;
    }

    /**
     *
     * @param source
     * @return
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     */
    public static Element byteToElement(byte[] source) throws ParserConfigurationException, IOException, SAXException {

        String str = StringUtils.newStringUtf8(source);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new InputSource(new StringReader(str)));

        return document.getDocumentElement();

    }

    /**
     *
     * @param source
     * @param beginIndex
     * @param endIndex
     * @return
     */
    public static byte[] subBytes(byte[] source, int beginIndex, int endIndex) {
        int subBytesLen = endIndex - beginIndex;
        byte[] subBytes = new byte[subBytesLen];

        System.arraycopy(source, beginIndex, subBytes, 0, subBytesLen);
        return subBytes;
    }

    /**
     *
     * @param byteArray
     * @return
     */
    public static String wordArrayToString(byte[] byteArray) {
        ArrayList<Integer> result = new ArrayList<>();

        for (int i = 0; i < byteArray.length; i++) {
            int chInt = LittleEndian.getShort(byteArray, i);
            result.add(chInt);
            i++;
        }
        StringBuilder text = new StringBuilder(result.size());

        for (int i = 0; i < result.size(); i++) {
            int codePoint = result.get(i);
            text.append((char) codePoint);
        }
        return text.toString();
    }
}
