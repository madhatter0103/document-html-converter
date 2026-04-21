/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.converter;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.constant.HWPXConstant;
import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.hwp.model.HWPNoteConfig;
import madhatter.document.html.converver.hwp.model.HWPPageConfig;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.hwp.model.HWPXPictureData;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.util.ByteUtil;
import com.google.common.io.Files;
import java.io.File;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.poi.openxml4j.util.ZipArchiveThresholdInputStream;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.util.IOUtils;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
public class HWPXHTMLConverter implements HTMLConverter {

    private static final Pattern CONTENT_HEADER = Pattern.compile("Contents/header\\.(?i)xml$");
    private static final Pattern CONTENT_SECTION = Pattern.compile("Contents/section\\d+.(?i)xml$");
    private static final Pattern CONTENT_MASTER_PAGE = Pattern.compile("Contents/masterpage\\d+.(?i)xml$");
    private static final Pattern BINDATA_IMG = Pattern.compile("BinData/image\\d+.(?i).+?$");
    private static final Pattern CHART_CHART = Pattern.compile("Chart/chart\\d+.(?i)xml$");
    private static final Pattern DOC_HISTORY_VERSION_LOG = Pattern.compile("DocHistory/VersionLog\\d+.(?i)xml$");

    private final ZipSecureFile _hwpx;

    private final String PAGE_DEFAULT_CLASS = "page_default";
    private static final String SVGNS = CommonConstant.SVGNS.toString();

    private List<ClassStyle> classStyles;
    private String classStylePrefix = "sc";
    private List<String> pages;
    protected Document doc;
    private Element curPage;
    private Element pageHeader = null;
    private Element pageFooter = null;
    private Element markPenElement = null;

    private NodeList fontFaces;
    private NodeList numberings;
    private NodeList bullets;
    private List<HWPXPictureData> pictures;
    private List<HWPPageConfig> pageConfigs;
    private List<HWPNoteConfig> footNoteConfigs;
    private List<HWPNoteConfig> endNoteConfigs;
    private int pageNo = 1;
    private int runNo = 1;
    private int paragraphNo = 1;
    private int imageNo = 1;
    private int tableNo = 1;
    private int svgNo = 0;
    private int drawTextNo = 0;
    private int captionNo = 0;
    private int noteNo = 0;
    private int pageConfigNo = 0;
    private float prevParagraphLineTop = 0;

    private static final Pattern EQED_PATTERN = Pattern.compile("(?<=rm )(.*?)(?= it)");

    /**
     *
     * @param file
     * @throws Exception
     */
    public HWPXHTMLConverter(File file) throws Exception {

        _hwpx = new ZipSecureFile(file);

        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);

        this.pictures = new ArrayList<>();
        this.pageConfigs = new ArrayList<>();
        this.footNoteConfigs = new ArrayList<>();
        this.endNoteConfigs = new ArrayList<>();
        this.classStyles = new ArrayList<>();
        this.pages = new ArrayList<>();
    }

    /**
     *
     * @return @throws Exception
     */
    @Override
    public List<String> convertHTML() throws Exception {
        processDocument();
        return this.pages;
    }

    /**
     *
     * @return
     */
    @Override
    public ZipSecureFile getFilesystem() {
        return _hwpx;
    }

    /**
     *
     * @return
     */
    @Override
    public List<ClassStyle> getClassStyles() {
        return this.classStyles;
    }

    /**
     * @param classStylePrefix the classStylePrefix to set
     */
    public void setClassStylePrefix(String classStylePrefix) {
        this.classStylePrefix = classStylePrefix;
    }

    /**
     *
     * @throws Exception
     */
    private void processDocument() throws Exception {

        this.curPage = createPageElement();
        List< ? extends ZipArchiveEntry> entries = Collections.list(_hwpx.getEntries());
        entries.sort(Comparator.comparing(ZipEntry::getName));

        for (ZipArchiveEntry entry : entries) {

            try (ZipArchiveThresholdInputStream zatis = _hwpx.getInputStream(entry)) {
                if (CONTENT_HEADER.matcher(entry.getName()).find()) {
                    byte[] content = IOUtils.toByteArray(zatis);
                    Element header = ByteUtil.byteToElement(content);
                    processHeader(header);
                } else if (BINDATA_IMG.matcher(entry.getName()).find()) {
                    //image data, 파일 명으로 연결됨 
                    byte[] content = IOUtils.toByteArray(zatis);
                    HWPXPictureData pictureData = new HWPXPictureData();
                    pictureData.setId(Files.getNameWithoutExtension(entry.getName()));
                    pictureData.setContent(content);
                    pictureData.setExtenstion(Files.getFileExtension(entry.getName()));
                    this.pictures.add(pictureData);
                } else if (CONTENT_SECTION.matcher(entry.getName()).find()) {
                    byte[] content = IOUtils.toByteArray(zatis);
                    Element section = ByteUtil.byteToElement(content);
                    processSection(section);
                }
            }
        }

        StringWriter writer = new StringWriter();
        DOMSource domSource = new DOMSource(this.curPage);

        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        transformer.setOutputProperty(OutputKeys.METHOD, "html");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
        transformer.transform(domSource, result);
        this.pages.add(writer.toString());

    }

    /**
     *
     * @param header
     */
    private void processHeader(Element header) {

        numberings = header.getElementsByTagName(HWPXConstant.HEADER_NUMBERING.getValue());
        bullets = header.getElementsByTagName(HWPXConstant.HEADER_BULLET.getValue());
        //font
        fontFaces = header.getElementsByTagName(HWPXConstant.HEADER_FONT_FACE.getValue());

        //border
        NodeList borderProperties = header.getElementsByTagName(HWPXConstant.HEADER_BORDER_STYLE.getValue());
        for (int i = 0; i < borderProperties.getLength(); i++) {
            Element borderProperty = (Element) borderProperties.item(i);
            ClassStyle classStyle = new ClassStyle();
            classStyle.setStyleName(classStylePrefix + "_" + "border_" + borderProperty.getAttribute("id"));
            classStyle.setResource(HWPXHTMLExtractor.extractBorderStyle(borderProperty));
            if (!isContainedClassStyle(classStyle.getStyleName())) {
                this.classStyles.add(classStyle);
            }
        }

        //paragraph
        NodeList paraProperties = header.getElementsByTagName(HWPXConstant.HEADER_PARA_STYLE.getValue());
        for (int i = 0; i < paraProperties.getLength(); i++) {
            Element paraProperty = (Element) paraProperties.item(i);
            ClassStyle classStyle = new ClassStyle();
            classStyle.setStyleName(classStylePrefix + "_" + "para_" + paraProperty.getAttribute("id"));

            StringBuilder paragraphStyle = new StringBuilder();
            for (int j = 0; j < paraProperty.getChildNodes().getLength(); j++) {
                Element paraPropertyElement = (Element) paraProperty.getChildNodes().item(j);
                paragraphStyle.append(HWPXHTMLExtractor.extractParaPropertyStyle(paraPropertyElement));
            }
            classStyle.setResource(paragraphStyle.toString());
            if (!isContainedClassStyle(classStyle.getStyleName())) {
                this.classStyles.add(classStyle);
            }
        }

        //char(run)
        NodeList charProperties = header.getElementsByTagName(HWPXConstant.HEADER_CHAR_STYLE.getValue());
        for (int i = 0; i < charProperties.getLength(); i++) {
            Element charProperty = (Element) charProperties.item(i);
            ClassStyle classStyle = new ClassStyle();
            classStyle.setStyleName(classStylePrefix + "_" + "char_" + charProperty.getAttribute("id"));
            StringBuilder style = new StringBuilder();
            style.append(HWPXHTMLExtractor.extractCharPropertyStyle(charProperty));

            for (int j = 0; j < charProperty.getChildNodes().getLength(); j++) {
                Element detail = (Element) charProperty.getChildNodes().item(j);
                if (detail.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_FONT.getValue())) {
                    String fontName = getFontName(detail.getAttribute("hangul"), "HANGUL");
                    if (fontName != null) {
                        style.append("font-family:").append(fontName).append(";");
                    }
                }
            }
            classStyle.setResource(style.toString());
            if (!isContainedClassStyle(classStyle.getStyleName())) {
                this.classStyles.add(classStyle);
            }
        }
    }

    /**
     *
     * @param section
     */
    private void processSection(Element section) {

        //pageConfig
        NodeList pageConfigs = section.getElementsByTagName(HWPXConstant.RUN_SECPR.getValue());
        for (int i = 0; i < pageConfigs.getLength(); i++) {
            Element secPr = (Element) pageConfigs.item(i);
            for (int j = 0; j < secPr.getChildNodes().getLength(); j++) {
                Element pagePr = (Element) secPr.getChildNodes().item(j);
                if (pagePr.getNodeName().equalsIgnoreCase(HWPXConstant.PAGE_PROPERTY.getValue())) {
                    HWPPageConfig pageConfig = new HWPPageConfig();
                    ClassStyle cs = new ClassStyle();
                    cs.setStyleName(PAGE_DEFAULT_CLASS);
                    cs.setResource(HWPXHTMLExtractor.extractPagePropertyStyle(pagePr));

                    if (!isContainedClassStyle(cs.getStyleName())) {
                        this.classStyles.add(cs);
                    }
                    pageConfig.setWidth(Long.parseLong(pagePr.getAttribute("width")));
                    pageConfig.setHeight(Long.parseLong(pagePr.getAttribute("height")));
                    for (int k = 0; k < pagePr.getChildNodes().getLength(); k++) {
                        Element margin = (Element) pagePr.getChildNodes().item(k);
                        if (margin.getNodeName().equalsIgnoreCase(HWPXConstant.HP_MARGIN.getValue())) {
                            pageConfig.setMarginHeader(Long.parseLong(margin.getAttribute("header")));
                            pageConfig.setMarginFooter(Long.parseLong(margin.getAttribute("footer")));
                            pageConfig.setMarginLeft(Long.parseLong(margin.getAttribute("left")));
                            pageConfig.setMarginRight(Long.parseLong(margin.getAttribute("right")));
                            pageConfig.setMarginTop(Long.parseLong(margin.getAttribute("top")));
                            pageConfig.setMarginBottom(Long.parseLong(margin.getAttribute("bottom")));
                            pageConfig.setEditMethod(Integer.parseInt(margin.getAttribute("gutter")));
                        }
                    }
                    pageConfig.setHeight(pageConfig.getHeight() - pageConfig.getMarginTop() - pageConfig.getMarginBottom());
                    this.pageConfigs.add(pageConfig);
                } else if (pagePr.getNodeName().equalsIgnoreCase(HWPXConstant.FOOT_NOTE_PROPERTY.getValue())) {
                    HWPNoteConfig noteConfig = new HWPNoteConfig();
                    noteConfig.setType("FOOT");
                    for (int k = 0; k < pagePr.getChildNodes().getLength(); k++) {
                        Element property =  (Element) pagePr.getChildNodes().item(k);
                        if(property.getNodeName().equalsIgnoreCase(HWPXConstant.AUTO_NUMBER_FORMAT.getValue())) {
                            noteConfig.setPrefixChar(property.getAttribute("prefixChar"));
                            noteConfig.setSuffixChar(property.getAttribute("suffixChar"));
                            
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_NUMBER.getValue())) {
                            noteConfig.setStartNum(Integer.parseInt(property.getAttribute("newNum")));
                            
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_LINE.getValue())) {
                            //0.12 mm
                            noteConfig.setLineLength(Double.parseDouble(property.getAttribute("width").trim().replace("mm", "")) * 100.0);
                            noteConfig.setLineType(property.getAttribute("type"));
                            noteConfig.setLineColor(property.getAttribute("color"));
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_SPACE.getValue())) {
                            noteConfig.setLineMarginTop(Integer.parseInt(property.getAttribute("aboveLine")));
                            noteConfig.setLineMarginBottom(Integer.parseInt(property.getAttribute("belowLine")));
                            noteConfig.setLineMarginSpace(Integer.parseInt(property.getAttribute("betweenNotes")));
                        }
                    }
                    this.footNoteConfigs.add(noteConfig);
                    
                } else if (pagePr.getNodeName().equalsIgnoreCase(HWPXConstant.END_NOTE_PROPERTY.getValue())) {
                    HWPNoteConfig noteConfig = new HWPNoteConfig();
                    noteConfig.setType("END");
                    for (int k = 0; k < pagePr.getChildNodes().getLength(); k++) {
                        Element property =  (Element) pagePr.getChildNodes().item(k);
                        if(property.getNodeName().equalsIgnoreCase(HWPXConstant.AUTO_NUMBER_FORMAT.getValue())) {
                            noteConfig.setPrefixChar(property.getAttribute("prefixChar"));
                            noteConfig.setSuffixChar(property.getAttribute("suffixChar"));
                            
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_NUMBER.getValue())) {
                            noteConfig.setStartNum(Integer.parseInt(property.getAttribute("newNum")));
                            
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_LINE.getValue())) {
                            //0.12 mm
                            noteConfig.setLineLength(Double.parseDouble(property.getAttribute("width").trim().replace("mm", "")) * 100.0);
                            noteConfig.setLineType(property.getAttribute("type"));
                            noteConfig.setLineColor(property.getAttribute("color"));
                        } else if(property.getNodeName().equalsIgnoreCase(HWPXConstant.NOTE_SPACE.getValue())) {
                            noteConfig.setLineMarginTop(Integer.parseInt(property.getAttribute("aboveLine")));
                            noteConfig.setLineMarginBottom(Integer.parseInt(property.getAttribute("belowLine")));
                            noteConfig.setLineMarginSpace(Integer.parseInt(property.getAttribute("betweenNotes")));
                        }
                    }                    
                    this.endNoteConfigs.add(noteConfig);
                }
            }
        }
        //paragraph
        for (int i = 0; i < section.getChildNodes().getLength(); i++) {
            Element paragraph = (Element) section.getChildNodes().item(i);
            if (paragraph.getNodeType() == Node.ELEMENT_NODE && paragraph.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH.getValue())) {
                try {
                    processParagraph(null, paragraph);
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.writeLog(Log.ERROR, HWPXHTMLConverter.class.toGenericString(), "processSection", e.getMessage());
                }
            }
        }
    }

    /**
     *
     * @param parent
     * @param paragraph
     * @throws Exception
     */
    private void processParagraph(Element parent, Element paragraph) throws Exception {

        Element paragraphElement = createParagraphElement(paragraph, false, false);
        float top = Float.parseFloat(paragraphElement.getAttribute("top"));
        //new Page start
        if (!paragraph.getAttribute(HWPXConstant.PAGE_BREAK.getValue()).equalsIgnoreCase("0") || isPageBreakContain(top, paragraph)) {

            StringWriter writer = new StringWriter();
            DOMSource domSource = new DOMSource(this.curPage);

            StreamResult result = new StreamResult(writer);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
            transformer.transform(domSource, result);
            this.pages.add(writer.toString());

            this.paragraphNo = 1;
            this.curPage = createPageElement();
            if (this.pageConfigs.size() - 1 > pageConfigNo) {
                this.pageConfigNo++;
            }
        }
        if (parent != null) {
            parent.appendChild(paragraphElement);
        } else {
            curPage.appendChild(paragraphElement);
        }

        for (int i = 0; i < paragraph.getChildNodes().getLength(); i++) {
            Element run = (Element) paragraph.getChildNodes().item(i);
            if (run.getNodeType() == Node.ELEMENT_NODE && run.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_RUN.getValue())) {
                processRun(paragraphElement, run);
            }
        }
        //run 처리시 height를 업데이트 함
        float height = Float.parseFloat(paragraphElement.getAttribute("height"));
        prevParagraphLineTop = top + height;
    }

    /**
     *
     * @param paragraphElement
     * @param run
     * @throws Exception
     */
    private void processRun(Element paragraphElement, Element run) throws Exception {
        
        float paragraphTop = 0.0f;
        for (int i = 0; i < run.getChildNodes().getLength(); i++) {
            Element node = (Element) run.getChildNodes().item(i);
            //TEXT
            if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_TEXT.getValue())) {
                Element runElement = createParagraphRunElement(run.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                paragraphElement.appendChild(runElement);

                NodeList tabs = node.getElementsByTagName(HWPXConstant.RUN_TEXT_TAB.getValue());
                if (tabs.getLength() > 0) {
                    runElement.appendChild(createTextElement(node.getFirstChild().getTextContent()));

                    for (int j = 0; j < tabs.getLength(); j++) {
                        Element tab = (Element) tabs.item(j);
                        Element runTabElement = createRunTabElement(tab);
                        runElement.setAttribute("style", run.getAttribute("style") + "display: flex;");
                        runElement.appendChild(runTabElement);

                        Element newTextRunElement = createParagraphRunElement(run.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                        if (tab.getNextSibling() != null) {
                            newTextRunElement.appendChild(createTextElement(tab.getNextSibling().getTextContent()));
                            runElement.appendChild(newTextRunElement);
                        }
                    }
                } else {
                    if (node.getChildNodes().getLength() > 1) {
                        paragraphElement.removeChild(runElement);
                        runNo--;
                        for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                            if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.RUN_TEXT_MARKPEN_BEGIN.getValue())) {
                                Element markPen = (Element) node.getChildNodes().item(j);
                                markPenElement = createParagraphRunMarkPenElement(markPen);
                                runElement.appendChild(markPenElement);
                            } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.RUN_TEXT_MARKPEN_END.getValue())) {
                                markPenElement = null;

                            } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.RUN_TEXT_PLAIN.getValue())) {
                                if (!node.getChildNodes().item(j).getNodeValue().isEmpty()) {
                                    if (markPenElement != null) {
                                        markPenElement.setAttribute("class", classStylePrefix + "_" + "char_" + paragraphElement.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                                        markPenElement.appendChild(createTextElement(node.getChildNodes().item(j).getNodeValue()));
                                    } else {
                                        Element nonMarkPenELlement = createParagraphRunElement(run.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                                        nonMarkPenELlement.appendChild(createTextElement(node.getChildNodes().item(j).getTextContent()));
                                        runElement.appendChild(nonMarkPenELlement);
                                    }
                                }
                            }
                        }
                    } else {
                        runElement.appendChild(createTextElement(node.getTextContent()));
                    }
                }
                //RUN_CTRL
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CTRL.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CTRL_AUTO_NUM.getValue())) {
                        Element runElement = createParagraphRunElement(run.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                        Element autoNumber = (Element) node.getChildNodes().item(j);
                        for(int k =0; k < autoNumber.getChildNodes().getLength(); k++) {
                            if(autoNumber.getChildNodes().item(k).getNodeName().equalsIgnoreCase(HWPXConstant.AUTO_NUMBER_FORMAT.getValue())) {
                                Element autoNumberFormat = (Element)autoNumber.getChildNodes().item(k);
                                runElement.appendChild(createTextElement(autoNumber.getAttribute("num") + autoNumberFormat.getAttribute("suffixChar")));
                            }
                        }
                        paragraphElement.appendChild(runElement);
                        
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.CTRL_FOOTNOTE.getValue())) {
                        Element supElement = createParagraphRunSupElement();
                        Element footNote = (Element) node.getChildNodes().item(j);
                        supElement.appendChild(createTextElement(footNote.getAttribute("number") +  (char)Integer.parseInt(footNote.getAttribute("suffixChar"))));
                        paragraphElement.appendChild(supElement);
                        processNote((Element)node.getChildNodes().item(j), "FOOT");
                        
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.CTRL_ENDNOTE.getValue())) {
                        Element supElement = createParagraphRunSupElement();
                        Element endNote = (Element) node.getChildNodes().item(j);
                        supElement.appendChild(createTextElement(endNote.getAttribute("number") +  (char)Integer.parseInt(endNote.getAttribute("suffixChar"))));
                        paragraphElement.appendChild(supElement);
                        processNote((Element)node.getChildNodes().item(j), "END");
                    }
                }
                //수식 
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_EQUATION.getValue())) {
                Element eqedElement = createParagraphRunElement(run.getAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue()));
                paragraphElement.appendChild(eqedElement);

                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCRIPT.getValue())) {
                        eqedElement.appendChild(createTextElement(getReplacedEQEDScript(node.getChildNodes().item(j).getTextContent())));
                    }
                }
                //TABLE    
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE.getValue())) {
                Element tableElement = createTableElement(node);
                
                if(Float.parseFloat(paragraphElement.getAttribute("height")) < Float.parseFloat(tableElement.getAttribute("height"))) {
                    paragraphElement.setAttribute("height", tableElement.getAttribute("height"));
                }             
                paragraphElement.appendChild(tableElement);
                
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeType() == Node.ELEMENT_NODE
                            && node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_ROW.getValue())) {
                        
                        paragraphTop = Float.parseFloat(paragraphElement.getAttribute("top"));
                        float rowHeight = HWPXHTMLExtractor.getRowMaxHeight((Element) node.getChildNodes().item(j));    
                        if(Integer.parseInt(node.getAttribute("rowCnt")) > 1 && paragraphTop + rowHeight > (this.pageConfigs.get(pageConfigNo).getHeight() / CommonConstant.SIZE_PER_PT.toDouble()))  {
                            
//                            System.out.println(paragraphTop + ", " + rowHeight + ", " + (this.pageConfigs.get(pageConfigNo).getHeight() / CommonConstant.SIZE_PER_PT.toDouble()));
//                            CommonUtil.printDomNode(node.getChildNodes().item(j)); 
                            StringWriter writer = new StringWriter();
                            DOMSource domSource = new DOMSource(this.curPage);
                            StreamResult result = new StreamResult(writer);
                            TransformerFactory tf = TransformerFactory.newInstance();
                            Transformer transformer = tf.newTransformer();
                            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
                            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
                            transformer.setOutputProperty(OutputKeys.METHOD, "html");
                            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
                            transformer.transform(domSource, result);
                            this.pages.add(writer.toString());
                            
                            this.paragraphNo = 1;
                            this.curPage = createPageElement();
                            if (this.pageConfigs.size() - 1 > pageConfigNo) {
                                this.pageConfigNo++;
                            }
                            
                            Element paragraph = (Element) run.getParentNode();
                            paragraphElement = createDividedParagraphElement(paragraph);
                            curPage.appendChild(paragraphElement);
                            tableElement = createTableElement(node);
                            paragraphElement.appendChild(tableElement);
                            
                        } 
                        
                        Element row = (Element) node.getChildNodes().item(j);
                        Element tr = createTableRowElement();
                        tableElement.appendChild(tr);

                        for (int k = 0; k < row.getChildNodes().getLength(); k++) {
                            if (row.getChildNodes().item(k).getNodeType() == Node.ELEMENT_NODE
                                    && row.getChildNodes().item(k).getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL.getValue())) {

                                Element cell = (Element) row.getChildNodes().item(k);
                                Element td = createTableCellElement(cell);
                                td.setAttribute("inMargin", tableElement.getAttribute("inMargin"));
                                tr.appendChild(td);
                                processCell(td, cell);
                            }
                        }
                        
                    } else if (node.getChildNodes().item(j).getNodeType() == Node.ELEMENT_NODE
                            && node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.CAPTION.getValue())) {
                        Element caption = (Element) node.getChildNodes().item(j);
                        processCell(paragraphElement, caption);
                    }
                }
                //그리기 개체
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                processContainer(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_PICTURE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createPictureElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createLineElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createRectElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createArcElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createCurveElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createEllipseElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createPolygonElement(node));
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_OLE.getValue())) {
                Element svgDivElement = createOleDivElement(node);
                
                Element el = doc.createElement("span");
                el.setAttribute("class", classStylePrefix + "_" + "char_0");
                el.appendChild(createTextElement("Unsupported object."));
                svgDivElement.appendChild(el);
                processDrawText(svgDivElement, node);
                processCaption(svgDivElement, node);
                //svgDivElement.appendChild(createOleElement(node));
                //processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);
            }
        }
    }

    /**
     *
     * @param parent
     * @param container
     * @throws Exception
     */
    private void processContainer(Element parent, Element container) throws Exception {
        parent.appendChild(createGroupElement(container));
        processGroupDrawText(parent, container);
    }

    /**
     *
     * @param currentParent
     * @param shapeElement
     * @param shape
     * @throws Exception
     */
    private void appendElement(Element currentParent, Element shapeElement, Element shape) throws Exception {

        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                if (node.getAttribute("vertRelTo").equalsIgnoreCase("PARA")) {
                    currentParent.appendChild(shapeElement);
                } else {
                    curPage.appendChild(shapeElement);
                }
            }
        }
    }

    /**
     *
     * @param parent
     * @param shape
     * @throws Exception
     */
    private void processGroupDrawText(Element parent, Element shape) throws Exception {

        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.DRAW_TEXT.getValue())) {
                processDrawText(parent, node);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.CAPTION.getValue())) {
                processCaption(parent, node);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())) {
                Element drawTextDivElement = createGroupShapesTextDivElement(node);
                processDrawText(drawTextDivElement, node);
                parent.appendChild(drawTextDivElement);
            }
        }
    }

    /**
     * 
     * @param element
     * @param type
     * @throws Exception 
     */
    private void processNote(Element element, String type) throws Exception {
        
        for(int i=0; i< element.getChildNodes().getLength(); i++) {
            if(element.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.SUB_LIST.getValue())) {
                for (int j = 0; j < element.getChildNodes().item(i).getChildNodes().getLength(); j++) {
                    Element paragraph = (Element) element.getChildNodes().item(i).getChildNodes().item(j);
                    Element paragraphElement = createNoteParagraphElement(paragraph, type);
                    
                    //미/각주는 모두 footer쪽으로 
                    if(pageFooter == null) {
                        pageFooter = createPageFooterElement();
                    }
                    curPage.appendChild(pageFooter);
                    pageFooter.appendChild(paragraphElement);
                    
                    for (int k = 0; k < paragraph.getChildNodes().getLength(); k++) {
                        Element run = (Element) paragraph.getChildNodes().item(k);
                        if (run.getNodeType() == Node.ELEMENT_NODE && run.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_RUN.getValue())) {
                            processRun(paragraphElement, run);
                        }
                    }
                }
            }
        }
    }
    /**
     *
     * @param parent
     * @param shape
     */
    private void processDrawText(Element parent, Element shape) throws Exception {

        NodeList drawTexts = shape.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue());

        for (int i = 0; i < drawTexts.getLength(); i++) {
            Element drawText = (Element) drawTexts.item(i);

            for (int j = 0; j < drawText.getChildNodes().getLength(); j++) {
                if (drawText.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SUB_LIST.getValue())) {
                    for (int k = 0; k < drawText.getChildNodes().item(j).getChildNodes().getLength(); k++) {
                        Element paragraph = (Element) drawText.getChildNodes().item(j).getChildNodes().item(k);

                        Element paragraphElement = createParagraphElement(paragraph, true, false);
                        parent.appendChild(paragraphElement);

                        for (int l = 0; l < paragraph.getChildNodes().getLength(); l++) {
                            Element run = (Element) paragraph.getChildNodes().item(l);
                            if (run.getNodeType() == Node.ELEMENT_NODE && run.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_RUN.getValue())) {
                                processRun(paragraphElement, run);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     *
     * @param parent
     * @param shape
     * @throws Exception
     */
    private void processCaption(Element parent, Element shape) throws Exception {

        NodeList captions = shape.getElementsByTagName(HWPXConstant.CAPTION.getValue());
        for (int i = 0; i < captions.getLength(); i++) {
            Element caption = (Element) captions.item(i);
            Element captionElement = createCaptionElement(caption);

            parent.appendChild(captionElement);

            for (int j = 0; j < caption.getChildNodes().getLength(); j++) {
                if (caption.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SUB_LIST.getValue())) {
                    for (int k = 0; k < caption.getChildNodes().item(j).getChildNodes().getLength(); k++) {
                        Element paragraph = (Element) caption.getChildNodes().item(j).getChildNodes().item(k);
                        Element paragraphElement = createParagraphElement(paragraph, true, false);
                        captionElement.appendChild(paragraphElement);

                        for (int l = 0; l < paragraph.getChildNodes().getLength(); l++) {
                            Element run = (Element) paragraph.getChildNodes().item(l);
                            if (run.getNodeType() == Node.ELEMENT_NODE && run.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_RUN.getValue())) {
                                processRun(paragraphElement, run);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     *
     * @param cell
     * @param trElement
     */
    private void processCell(Element tdElement, Element cell) throws Exception {

        for (int i = 0; i < cell.getChildNodes().getLength(); i++) {
            if (cell.getChildNodes().item(i).getNodeType() == Node.ELEMENT_NODE
                    && cell.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.SUB_LIST.getValue())) {

                Element subList = (Element) cell.getChildNodes().item(i);
                for (int j = 0; j < subList.getChildNodes().getLength(); j++) {
                    if (subList.getChildNodes().item(j).getNodeType() == Node.ELEMENT_NODE
                            && subList.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH.getValue())) {

                        Element paragraph = (Element) subList.getChildNodes().item(j);
                        Element paragraphElement = createParagraphElement(paragraph, false, true);
                        paragraphElement.setAttribute("style", String.format("%s%s",
                                paragraphElement.getAttribute("style"), tdElement.getAttribute("inMargin")));

                        tdElement.appendChild(paragraphElement);
                        for (int k = 0; k < paragraph.getChildNodes().getLength(); k++) {
                            Element run = (Element) paragraph.getChildNodes().item(k);
                            if (run.getNodeType() == Node.ELEMENT_NODE && run.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_RUN.getValue())) {
                                processRun(paragraphElement, run);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * secPr 읽어야 함
     *
     * @return
     */
    private Element createPageElement() {
        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (pageNo++));
        el.setAttribute("class", "page" + " " + PAGE_DEFAULT_CLASS);
        
        //헤더, 풋터 초기화
        this.pageHeader = null;
        this.pageFooter = null;
        return el;
    }
    
    /**
     * 
     * @return 
     */
    private Element createPageHeaderElement() {
        Element el = doc.createElement("div");
        el.setAttribute("id", "pageHeader_" + (pageNo));
        return el;
    }
    
    /**
     * 
     * @return 
     */
    private Element createPageFooterElement() {
        Element el = doc.createElement("div");
        el.setAttribute("id", "pageFooter_" + (pageNo-1)); 
        HWPHTMLExtractor.extractPageFooterStyle(el, pageConfigs.get(pageConfigNo), footNoteConfigs.get(pageConfigNo));
        return el;
    }

    /**
     *
     * @param paragraph
     * @param isGSOSubList
     * @param isCellSubList
     * @return
     * @throws Exception
     */
    private Element createParagraphElement(Element paragraph, boolean isGSOSubList, boolean isCellSubList) throws Exception {

        String paraPropertieID = paragraph.getAttribute(HWPXConstant.PARAGRAPH_PROPERTY_ID_REF.getValue());
        if (paraPropertieID == null || paraPropertieID.isEmpty()) {
            throw new DocumentHtmlConverterException(String.format("Invalid Paragraph Shape ref id. (%d)", paraPropertieID), 30247);
        }
        Element el = doc.createElement("div");
        el.setAttribute("id", "p_" + (paragraphNo++));
        el.setAttribute("class", classStylePrefix + "_" + "para_" + paraPropertieID);

        HWPXHTMLExtractor.extractParagraphStyle(el, paragraph, pageConfigs.get(pageConfigNo), isGSOSubList, isCellSubList);
        
        String resource = getClassStyleResource(paraPropertieID);
        if(resource != null && resource.contains("text-align:center")) {
            el.setAttribute("style", el.getAttribute("style") + "display: flex;justify-content: center;");
        }
        return el;
    }
    
    /**
     * 
     * @param paragraph
     * @param isGSOSubList
     * @param isCellSubList
     * @return
     * @throws Exception 
     */
    private Element createDividedParagraphElement(Element paragraph) throws Exception {

        String paraPropertieID = paragraph.getAttribute(HWPXConstant.PARAGRAPH_PROPERTY_ID_REF.getValue());
        if (paraPropertieID == null || paraPropertieID.isEmpty()) {
            throw new DocumentHtmlConverterException(String.format("Invalid Paragraph Shape ref id. (%d)", paraPropertieID), 30247);
        }
        Element el = doc.createElement("div");
        el.setAttribute("id", "p_" + (paragraphNo++));
        el.setAttribute("class", classStylePrefix + "_" + "para_" + paraPropertieID);
        HWPXHTMLExtractor.extractDividedParagraphStyle(el, paragraph, pageConfigs.get(pageConfigNo));       
        String resource = getClassStyleResource(paraPropertieID);
        if(resource != null && resource.contains("text-align:center")) {
            el.setAttribute("style", el.getAttribute("style") + "display: flex;justify-content: center;");
        }
        return el;
    }
    
    /**
     * 
     * @param paragraph
     * @param type
     * @return
     * @throws Exception 
     */
    private Element createNoteParagraphElement(Element paragraph, String type) throws Exception {
        String paraPropertieID = paragraph.getAttribute(HWPXConstant.PARAGRAPH_PROPERTY_ID_REF.getValue());
        if (paraPropertieID == null || paraPropertieID.isEmpty()) {
            throw new DocumentHtmlConverterException(String.format("Invalid Paragraph Shape ref id. (%d)", paraPropertieID), 30247);
        }
        Element el = doc.createElement("div");
        el.setAttribute("id", "p_" + (noteNo++));
        el.setAttribute("class", classStylePrefix + "_" + "para_" + paraPropertieID);
        if(type.equalsIgnoreCase("FOOT")) 
            HWPHTMLExtractor.extractNoteParagraphStyle(el, paragraph, footNoteConfigs.get(pageConfigNo));
        else
           HWPHTMLExtractor.extractNoteParagraphStyle(el, paragraph, endNoteConfigs.get(pageConfigNo));
        
        String resource = getClassStyleResource(paraPropertieID);
        if(resource != null && resource.contains("text-align:center")) {
            el.setAttribute("style", el.getAttribute("style") + "display: flex;justify-content: center;");
        }
        return el;
    }

    /**
     *
     * @param charPropertieID
     * @return
     */
    private Element createParagraphRunElement(String charPropertieID) {

        Element el = doc.createElement("span");
        el.setAttribute("id", "r_" + (runNo++));
        el.setAttribute("class", classStylePrefix + "_" + "char_" + charPropertieID);

        return el;
    }
    
    private Element createParagraphRunSupElement() {
        Element el = doc.createElement("sup");
        el.setAttribute("style", "font-size: 75%;");
        return el;
    }

    /**
     *
     * @param node
     * @param charPropertieID
     * @return
     */
    private Element createRunTabElement(Element node) {
        Element el = doc.createElement("span");
        el.setAttribute("style", HWPXHTMLExtractor.extractTabStyle(node));

        return el;
    }

    /**
     *
     * @param node
     * @param charPropertieID
     * @return
     */
    private Element createParagraphRunMarkPenElement(Element node) {
        Element el = doc.createElement("span");
        el.setAttribute("id", "r_" + (runNo++));
        //el.setAttribute("class", classStylePrefix + "_" + "char_" + charPropertieID);
        el.setAttribute("style", HWPXHTMLExtractor.extractMarkPenStyle(node));
        return el;
    }

    /**
     *
     * @param table
     * @return
     */
    private Element createTableElement(Element table) {

        Element el = doc.createElement("table");
        el.setAttribute("id", "table_" + (tableNo));
        el.setAttribute("style", HWPXHTMLExtractor.extractTableStyle(el, table));
        tableNo++;
        return el;
    }

    /**
     *
     * @return
     */
    private Element createTableRowElement() {
        Element el = doc.createElement("tr");
        return el;
    }

    /**
     *
     * @param rows
     * @param cols
     * @return
     */
    private Element createTableCellElement(Element cell) {

        Element el = doc.createElement("td");
        el.setAttribute("style", HWPHTMLExtractor.extractCellStyle(el, cell, classStylePrefix));
        return el;
    }

    /**
     *
     * @param str
     * @return
     */
    private Text createTextElement(String str) {
        Text text = doc.createTextNode(str);
        return text;
    }

    /**
     *
     * @param shape
     * @return
     */
    private Element createSVGDivElement(Element shape) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "svgImage_" + (svgNo));
        el.setAttribute("style", HWPXHTMLExtractor.extractSVGDivStyle(el, shape, pageConfigs.get(pageConfigNo)));
        svgNo++;
        return el;
    }

    /**
     *
     * @param shape
     * @return
     */
    private Element createGroupShapesTextDivElement(Element shape) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "drawText_" + (drawTextNo));
        el.setAttribute("style", HWPXHTMLExtractor.extractGroupShapesTextDivStyle(el, shape, pageConfigs.get(pageConfigNo)));
        drawTextNo++;
        return el;
    }

    /**
     *
     * @param shape
     * @return
     */
    private Element createCaptionElement(Element shape) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "caption_" + (captionNo));
        el.setAttribute("style", HWPXHTMLExtractor.extractCaptionTextDivStyle(shape));
        captionNo++;
        return el;
    }

    /**
     *
     * @param shape
     * @return
     */
    private Element createOleDivElement(Element shape) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "svgImage_" + (svgNo));
        el.setAttribute("style", HWPHTMLExtractor.extractOleDivStyle(el, shape, pageConfigs.get(pageConfigNo)));
        svgNo++;
        return el;
    }

    /**
     *
     * @param picture
     * @return
     */
    private Element createPictureElement(Element picture) {
        
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makePictureComponent(svg, picture);
        
        for(int i=0; i<svg.getChildNodes().getLength(); i++) {
            Element shape = (Element)svg.getChildNodes().item(i);
            if(shape.getNodeName().equalsIgnoreCase("image")) {
                String imgSrc = "";
                String binaryItemIDRef = shape.getAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue());
                HWPXPictureData pictureData = getPictureData(binaryItemIDRef);
                if (pictureData != null) {
                    imgSrc = String.format("data:image/%s;base64,%s", pictureData.getExtenstion(), Base64.getEncoder().encodeToString(pictureData.getContent()));
                }
                if (!imgSrc.isEmpty()) {
                    shape.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", imgSrc);
                } else {
                    shape.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", "");
                }
            }
            break;
        }
        imageNo++;
        return svg;
    }

    /**
     *
     * @param groupShape
     * @return
     */
    private Element createGroupElement(Element group) {
        
        Element svg = doc.createElementNS(SVGNS, "svg");
        Element groupElement = doc.createElementNS(SVGNS, "g");
        HWPXHTMLExtractor.makeGroupComponent(svg, groupElement, group);
        
        for (int i = 0; i < groupElement.getChildNodes().getLength(); i++) {
            Element node = (Element) groupElement.getChildNodes().item(i);
            
            if (node.getNodeName().equalsIgnoreCase("image")) {
                String imgSrc = "";
                String binaryItemIDRef = node.getAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue());
                HWPXPictureData pictureData = getPictureData(binaryItemIDRef);
                if (pictureData != null) {
                    imgSrc = String.format("data:image/%s;base64,%s", pictureData.getExtenstion(), Base64.getEncoder().encodeToString(pictureData.getContent()));
                }

                if (!imgSrc.isEmpty()) {
                    node.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", imgSrc);
                } else {
                    node.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", "");
                }
            }
        }
        svg.appendChild(groupElement);
        return svg;
    }

    /**
     *
     * @param line
     * @return
     */
    private Element createLineElement(Element line) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makeLineComponent(svg, line);
        return svg;
    }

    /**
     *
     * @param rect
     * @return
     */
    private Element createRectElement(Element rect) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makeRectComponent(svg, rect);
        return svg;
    }

    /**
     *
     * @param arc
     * @return
     */
    private Element createArcElement(Element arc) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makeArcComponent(svg, arc);

        return svg;
    }

    /**
     *
     * @param curve
     * @return
     */
    private Element createCurveElement(Element curve) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makeCurveComponent(svg, curve);
        return svg;
    }

    /**
     *
     * @param ellipse
     * @return
     */
    private Element createEllipseElement(Element ellipse) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makeEllipseComponent(svg, ellipse);
        return svg;
    }

    /**
     *
     * @param polygon
     * @return
     */
    private Element createPolygonElement(Element polygon) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPXHTMLExtractor.makePolygonComponent(svg, polygon);
        return svg;
    }

    /**
     *
     * @param ole
     * @return
     */
    private Element createOleElement(Element ole) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        Element oleElement = doc.createElementNS(SVGNS, "rect");
        HWPHTMLExtractor.makeOleComponent(svg, oleElement, ole);
        svg.appendChild(oleElement);
        return svg;
    }

    /**
     *
     * @param styleName
     * @return
     */
    private boolean isContainedClassStyle(String styleName) {
        for (ClassStyle classStyle : this.classStyles) {
            if (classStyle.getStyleName().equalsIgnoreCase(styleName)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 
     * @param paraPropertieID
     * @return 
     */
    private String getClassStyleResource(String paraPropertieID) {
        for (ClassStyle classStyle : this.classStyles) {
            if(classStyle.getStyleName().equalsIgnoreCase(classStylePrefix + "_" + "para_" + paraPropertieID)) {
                return classStyle.getResource();
            }
        }
        return null;
    }

    /**
     *
     * @param fontRefID
     * @param type
     * @return
     */
    private String getFontName(String fontRefID, String lang) {
        for (int i = 0; i < this.fontFaces.getLength(); i++) {
            Element fontFace = (Element) this.fontFaces.item(i);
            if (fontFace.getAttribute("lang").equalsIgnoreCase(lang)) {
                for (int j = 0; j < fontFace.getChildNodes().getLength(); j++) {
                    Element font = (Element) fontFace.getChildNodes().item(j);
                    if (font.getAttribute("id").equalsIgnoreCase(fontRefID)) {
                        return ((Element) font.getFirstChild()).getAttribute("familyType");
                    }
                }
            }
        }
        return null;
    }

    /**
     *
     * @param id
     * @return
     */
    private HWPXPictureData getPictureData(String id) {
        for (HWPXPictureData pictureData : this.pictures) {
            if (id.equalsIgnoreCase(pictureData.getId())) {
                return pictureData;
            }
        }
        return null;
    }

    /**
     *
     * @param script
     * @return
     */
    private String getReplacedEQEDScript(String script) {

        Matcher matcher = EQED_PATTERN.matcher(script);
        if (matcher.find()) {
            return matcher.group();
        } else {
            return script;
        }
    }

    /**
     *
     * @param top
     * @param paragraph
     * @return
     */
    private boolean isPageBreakContain(float top, Element paragraph) {
        if (prevParagraphLineTop > top && (prevParagraphLineTop - top) > 200.0f) {
            return true;
        }
        return false;
    }
}
