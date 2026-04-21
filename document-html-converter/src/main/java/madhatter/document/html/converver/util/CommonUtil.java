/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import com.jcraft.jzlib.JZlib;
import com.jcraft.jzlib.ZStream;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.util.LocaleUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author madhatter
 */
public class CommonUtil {

    private final static String DEFAULT_DATEFORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final int ZIP_BUFFER_SIZE = 2048;

    public static String getDateStamp() {
        return String.format("%1$tY%1$tm%1$td", new Date());
    }

    /**
     * yyyyMMddHHmmss 형식 문자열 반환
     *
     * @return
     */
    public static String getDateTimeStamp() {
        return String.format("%1$tY%1$tm%1$td%1$tH%1$tM%1$tS", new Date());
    }

    /**
     *
     * @param d
     * @return
     */
    public static String getDateValue(Date d) {
        if (d == null) {
            return "";
        }
        SimpleDateFormat df = new SimpleDateFormat(DEFAULT_DATEFORMAT, Locale.ROOT);
        df.setTimeZone(LocaleUtil.TIMEZONE_UTC);
        return df.format(d);
    }

    /**
     *
     * @param d
     * @return
     */
    public static String getDateValue(Optional<Date> d) {
        if (d == null || !d.isPresent()) {
            return "";
        }
        SimpleDateFormat df = new SimpleDateFormat(DEFAULT_DATEFORMAT, Locale.ROOT);
        df.setTimeZone(LocaleUtil.TIMEZONE_UTC);
        return df.format(d.get());
    }

    /**
     * s
     *
     * @return
     */
    public static String getUnixTimeStampString() {
        return String.format("%08X", System.currentTimeMillis() / 1000);
    }

    /**
     *
     * @return
     */
    public static Long getUnixTimeStampLong() {
        return System.currentTimeMillis() / 1000;
    }

    /**
     *
     * @param fileName
     * @return
     * @throws Exception
     */
    public static BufferedReader openFileForRead(String fileName) throws Exception {
        return (new BufferedReader(new FileReader(fileName)));
    }

    /**
     *
     * @param line
     * @return
     */
    public static String excludeCommentLine(String line) {
        return (line.startsWith("#")) ? "" : line.trim();
    }

    /**
     *
     * @param compressed
     * @return
     * @throws Exception
     */
    public static byte[] uncompress(byte[] compressed) throws Exception {

        int uncompressedBufferSize = Math.min(compressed.length * 30, 100 * 1024 * 1024);
        byte[] uncompressedBuffer = new byte[uncompressedBufferSize];
        com.jcraft.jzlib.Inflater inflater = new com.jcraft.jzlib.Inflater(-15);
        inflater.setInput(compressed);
        inflater.setOutput(uncompressedBuffer);

        int error = inflater.init(-15);
        checkZStreamException(inflater, error, "inflate init");
        while (inflater.total_out < uncompressedBufferSize && inflater.total_in <= compressed.length) {
            inflater.avail_in = inflater.avail_out = 1;
            /* force small buffers */
            error = inflater.inflate(JZlib.Z_NO_FLUSH);
            if (error == JZlib.Z_STREAM_END) {
                break;
            }
            checkZStreamException(inflater, error, "inflate");
        }
        error = inflater.end();

        byte[] uncompressed = new byte[(int) (inflater.total_out)];
        System.arraycopy(uncompressedBuffer, 0, uncompressed, 0, (int) (inflater.total_out));
        return uncompressed;
    }

    /**
     *
     * @param z
     * @param errorCode
     * @param message
     * @throws Exception
     */
    private static void checkZStreamException(ZStream z, int errorCode, String message) throws Exception {

        if (errorCode != JZlib.Z_OK) {
            if (z.msg != null) {
                message += ": " + z.msg;
            } else {
                message += ": " + errorCode;
            }
            throw new Exception(message);
        }
    }

    /**
     *
     * @param str
     * @throws Exception
     */
    public static void checkMaxTextSize(String str) throws Exception {
        int size = str.length();
        if (size > ZipSecureFile.getMaxTextSize()) {

            throw new DocumentHtmlConverterException("The text would exceed the max allowed overall size of extracted text. "
                    + "By default this is prevented as some documents may exhaust available memory and it may indicate that the file is used to inflate memory usage and thus could pose a security risk. "
                    + "You can adjust this limit via ZipSecureFile.setMaxTextSize() if you need to work with files which have a lot of text. "
                    + "Size: " + size + ", limit: MAX_TEXT_SIZE: " + ZipSecureFile.getMaxTextSize(), 30207);

        }
    }

    /**
     *
     * @param text, 전체 JSON 텍스트
     * @param str, 현재 입력할 텍스트
     * @throws java.lang.Exception
     */
    public static void checkMaxTextSize(CharSequence text, String str) throws Exception {
        int size = text.length() + str.length();
        if (size > ZipSecureFile.getMaxTextSize()) {

            throw new DocumentHtmlConverterException("The text would exceed the max allowed overall size of extracted text. "
                    + "By default this is prevented as some documents may exhaust available memory and it may indicate that the file is used to inflate memory usage and thus could pose a security risk. "
                    + "You can adjust this limit via ZipSecureFile.setMaxTextSize() if you need to work with files which have a lot of text. "
                    + "Size: " + size + ", limit: MAX_TEXT_SIZE: " + ZipSecureFile.getMaxTextSize(), 30207);

        }
    }

    /**
     *
     * @param node
     */
    public static void printDomNode(Node node) {

        try {
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(node), new StreamResult(writer));
            System.out.println(writer.toString());
            System.out.println("################################");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     *
     * @param node
     * @return
     */
    public static Node getTopNode(Node node) {
        if (node == null) {
            return null;
        }

        Node parent = node.getParentNode();
        // 더 이상 부모가 없거나, 부모가 Document라면 현재 노드가 최상위
        if (parent == null || parent.getNodeType() == Node.DOCUMENT_NODE || ((Element) parent).getAttribute("id").startsWith("page_")) {
            return node;
        }
        return getTopNode(parent);
    }
    
    /**
     * 
     * @param node
     * @param tagName
     * @param tagLevel
     * @return 
     */
    public static Element findClosestParent(Node node, String tagName, int tagLevel) {
        Node parent = node.getParentNode();
        while (parent != null) {
            if (parent.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) parent;
                if (elem.getTagName().equalsIgnoreCase(tagName) && (!elem.getAttribute("tagLevel").isEmpty() && 
                        Integer.parseInt(elem.getAttribute("tagLevel")) == tagLevel)) {
                    return elem;
                }
            }
            parent = parent.getParentNode();
        }
        return null;
    }

    /**
     *
     * @param node
     */
    public static void removeAllChildren(Node node) {
        if (node == null) {
            return;
        }

        while (node.hasChildNodes()) {
            node.removeChild(node.getFirstChild());
        }
    }

    /**
     * 
     * @param root
     * @param tagName
     * @return 
     */
    public static List<Element> findSiblingTags(Element root, String tagName) {
        return traverse(root, tagName.toLowerCase());
    }
    
    /**
     * 
     * @param node
     * @param tagName
     * @return 
     */
    private static List<Element> traverse(Node node, String tagName) {

        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element) node;

            // 해당 태그를 처음 발견한 경우
            if (el.getTagName().toLowerCase().equals(tagName)) {
                return collectSiblings(el, tagName);
            }
        }

        // 자식들 재귀 탐색
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            List<Element> result = traverse(children.item(i), tagName);
            if (result != null && !result.isEmpty()) {
                return result; // 최초 발견 결과 바로 반환
            }
        }

        return new ArrayList<>();
    }

    /**
     * 
     * @param element
     * @param tagName
     * @return 
     */
    private static List<Element> collectSiblings(Element element, String tagName) {
        List<Element> result = new ArrayList<>();

        Node parent = element.getParentNode();
        if (parent == null) return result;

        NodeList siblings = parent.getChildNodes();

        for (int i = 0; i < siblings.getLength(); i++) {
            Node node = siblings.item(i);

            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element el = (Element) node;

                if (el.getTagName().toLowerCase().equals(tagName)) {
                    result.add(el);
                }
            }
        }

        return result;
    }

}
