/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.converter;

import madhatter.document.html.converver.ms.model.WordHTMLExtractor;
import madhatter.document.html.converver.ms.model.WordHTMLStructureExtractor;
import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.model.ClassStyle;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.poi.hwpf.HWPFDocumentCore;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.w3c.dom.Document;

/**
 *
 * @author madhatter
 */
public class WordHTMLConverter implements HTMLConverter {

    private final HWPFDocumentCore _core;
    private List<String> pages;
    private List<ClassStyle> classStyles;
    private String classStylePrefix = "sc";
    protected Document doc;

    /**
     *
     * @param is
     * @throws Exception
     */
    public WordHTMLConverter(InputStream is) throws Exception {
        _core = WordHTMLStructureExtractor.loadDoc(is);
        this.classStyles = new ArrayList<>();
        this.pages = new ArrayList<>();

    }

    /**
     *
     * @return
     */
    @Override
    public HWPFDocumentCore getFilesystem() {
        return _core;
    }

    /**
     *
     * @return @throws Exception
     */
    @Override
    public List<String> convertHTML() throws Exception {

        WordHTMLExtractor extractor = new WordHTMLExtractor(DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument());
        extractor.setClassStylePrefix(classStylePrefix);
        extractor.processDocument(_core);
        doc = extractor.getDocument();

        this.setClassStyles(extractor.getClassStyles());

        StringWriter writer = new StringWriter();
        DOMSource domSource = new DOMSource(doc);
        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        transformer.setOutputProperty(OutputKeys.METHOD, "html");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
        transformer.transform(domSource, result);

        org.jsoup.nodes.Document htmlDoc = Jsoup.parse(writer.toString(), "", Parser.xmlParser());
        htmlDoc.outputSettings().prettyPrint(false); 
        org.jsoup.select.Elements divPages = htmlDoc.select("div[id^=page]");

        for (int i = 0; i < divPages.size(); i++) {
            this.pages.add(divPages.get(i).outerHtml());
        }

        return this.pages;
    }

    /**
     *
     * @return
     */
    @Override
    public List<ClassStyle> getClassStyles() {
        return classStyles;
    }

    public void setClassStyles(List<ClassStyle> classStyles) {
        this.classStyles = classStyles;
    }
    /**
     * @return the classStylePrefix
     */
    public String getClassStylePrefix() {
        return classStylePrefix;
    }

    /**
     * @param classStylePrefix the classStylePrefix to set
     */
    public void setClassStylePrefix(String classStylePrefix) {
        this.classStylePrefix = classStylePrefix;
    }
}
