package madhatter.document.html.converver.hwp.converter;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.constant.HWPCTRLConstant;
import madhatter.document.html.converver.constant.HWPXConstant;
import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.hwp.model.HWPBorderFill;
import madhatter.document.html.converver.hwp.model.HWPCharShape;
import madhatter.document.html.converver.hwp.model.HWPFaceName;
import madhatter.document.html.converver.hwp.model.HWPOLEData;
import madhatter.document.html.converver.hwp.model.HWPPageConfig;
import madhatter.document.html.converver.hwp.model.HWPParagraphShape;
import madhatter.document.html.converver.hwp.model.HWPPictureData;
import madhatter.document.html.converver.hwp.model.HWPStyle;
import madhatter.document.html.converver.hwp.model.HWPTab;
import madhatter.document.html.converver.hwp.model.HWPTagInfo;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.util.ByteUtil;
import madhatter.document.html.converver.util.CommonUtil;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.poi.poifs.filesystem.DirectoryEntry;
import org.apache.poi.poifs.filesystem.DirectoryNode;
import org.apache.poi.poifs.filesystem.DocumentEntry;
import org.apache.poi.poifs.filesystem.DocumentInputStream;
import org.apache.poi.poifs.filesystem.Entry;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.util.LittleEndian;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

public class HWPHTMLConverter implements HTMLConverter {

    private final POIFSFileSystem _hwp;

    protected Document doc;
    private Element curPage;
    private HWPSectionParser sectionParser = null;

    private List<String> pages;
    private List<ClassStyle> classStyles;
    private String classStylePrefix = "sc";

    private List<HWPStyle> styles;
    private List<HWPFaceName> fontNames;
    private List<HWPTab> tabs;
    private List<HWPParagraphShape> paraShapes;
    private List<HWPPictureData> pictureDatas;
    private List<HWPOLEData> oleDatas;
    private List<HWPPageConfig> pageConfigs;

    private static final int HWPTAG_BEGIN = 0x010;
    private static final String PAGE_DEFAULT_CLASS = CommonConstant.PAGE_DEFAULT_CLASS.toString();
    private static final String SVGNS = CommonConstant.SVGNS.toString();

    private static final String HEADER = "FileHeader";
    private static final String BODY = "BodyText";
    private static final String SECTION = "Section";
    private static final String DOCINFO = "DocInfo";
    private static final String BINDATA = "BinData";

    private int pageNo = 1;
    private int paragraphNo = 1;
    private int runNo = 1;
    private int tableNo = 1;
    private int svgNo = 0;
    private int imageNo = 0;
    private int pageConfigNo = 0;
    private int drawTextNo = 0;
    private int captionNo = 0;

    private float prevParagraphLineTop = 0;

    private static final Pattern EQED_PATTERN = Pattern.compile("(?<=rm )(.*?)(?= it)");

    /**
     *
     * @return @throws Exception
     */
    public HWPHTMLConverter(InputStream is) throws Exception {

        _hwp = new POIFSFileSystem(is);

        this.pages = new ArrayList<>();
        this.classStyles = new ArrayList<>();

        this.styles = new ArrayList<>();
        this.tabs = new ArrayList<>();
        this.fontNames = new ArrayList<>();
        this.paraShapes = new ArrayList<>();
        this.pictureDatas = new ArrayList<>();
        this.oleDatas = new ArrayList<>();
        this.pageConfigs = new ArrayList<>();

    }

    @Override
    public List<String> convertHTML() throws Exception {
        parseDocument();
        processDocument();
        return this.pages;
    }

    /**
     *
     * @return
     */
    @Override
    public POIFSFileSystem getFilesystem() {
        return _hwp;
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
     *
     * @param classStylePrefix
     */
    @Override
    public void setClassStylePrefix(String classStylePrefix) {
    }

    /**
     *
     * @throws Exception
     */
    private void parseDocument() throws Exception {
        DocumentInputStream headerStream = null;
        try {

            DirectoryNode root = _hwp.getRoot();
            //Header
            Entry headerEntry = root.getEntry(HEADER);
            if (!headerEntry.isDocumentEntry()) {
                throw new DocumentHtmlConverterException("Unsupported version or file format.", 30240);
            }
            byte[] headBytes = new byte[256]; // FileHeader 길이는 256
            headerStream = new DocumentInputStream((DocumentEntry) headerEntry);
            headerStream.read(headBytes);

            long flag = LittleEndian.getUInt(ByteUtil.getBytes(headBytes, 36, 4));
            if ((flag & 0x02) == 0x02) {
                throw new DocumentHtmlConverterException("This document encrypted and copying of text from this document is not allowed.", 30241);
            }

            if ((flag & 0x10) == 0x10) {
                throw new DocumentHtmlConverterException("DRM security document.", 30242);
            }

            if ((flag & 0x04) == 0x04) {
                throw new DocumentHtmlConverterException("Cannot be extracted into a document for distribution.", 30243);
            }
            //DocInfo 
            Entry docInfoEntry = root.getEntry(DOCINFO);
            if (!docInfoEntry.isDocumentEntry()) {
                throw new DocumentHtmlConverterException("Incorrect Document Information entry.", 30244);
            }
            try (DocumentInputStream docInfoStream = new DocumentInputStream((DocumentEntry) docInfoEntry)) {
                int docInfoSize = docInfoStream.available();
                byte[] docInfo = new byte[docInfoSize];
                docInfoStream.readFully(docInfo);

                if ((flag & 0x01) == 0x01) {
                    docInfo = CommonUtil.uncompress(docInfo);
                }
                try (BufferedInputStream input = new BufferedInputStream(new ByteArrayInputStream(docInfo))) {
                    parseDocInfo(input);
                }
            }
            //BinaryData
            if (root.hasEntry(BINDATA)) {
                DirectoryEntry binDataEntry = (DirectoryEntry) root.getEntry(BINDATA);
                if (!binDataEntry.isDirectoryEntry()) {
                    throw new DocumentHtmlConverterException("Incorrect Binary Data entry.", 30245);
                }

                Iterator<Entry> itr = binDataEntry.getEntries();
                while (itr.hasNext()) {
                    Entry entry = itr.next();
                    try (DocumentInputStream binaryStream = new DocumentInputStream((DocumentEntry) entry)) {
                        int binaryDataSize = binaryStream.available();
                        byte[] binaryData = new byte[binaryDataSize];
                        binaryStream.readFully(binaryData);

                        if ((flag & 0x01) == 0x01) {
                            try {
                                binaryData = CommonUtil.uncompress(binaryData);
                            } catch (Exception ex) {
                                ;
                            }
                        }
                        String extension = FileNameUtils.getExtension(entry.getName()).toUpperCase();
                        switch (extension) {
                            case "OLE":
                                HWPOLEData oleData = new HWPOLEData(binaryData);
                                oleData.setFileName(entry.getName());
                                oleData.setExtenstion(FilenameUtils.getExtension(entry.getName()));
                                this.oleDatas.add(oleData);
                                break;
                            case "PNG":
                            case "BMP":
                            case "JPG":
                            case "JPEG":
                            case "GIF":
                            case "TIFF":
                            case "SVG":
                                HWPPictureData pictureData = new HWPPictureData();
                                pictureData.setFileName(entry.getName());
                                pictureData.setContent(binaryData);
                                pictureData.setExtenstion(FilenameUtils.getExtension(entry.getName()));
                                this.pictureDatas.add(pictureData);
                                break;
                            default:
                                break;

                        }
                    }
                }
            }

            //Section
            DirectoryEntry bodyText = (DirectoryEntry) root.getEntry(BODY);
            ArrayList<Integer> sectionEntryList = new ArrayList();
            Iterator<Entry> iterator = bodyText.getEntries();
            while (iterator.hasNext()) {
                Entry entry = iterator.next();
                if (entry.getName().startsWith(SECTION) == false) {
                    continue;
                } else {
                    sectionEntryList.add(Integer.valueOf(entry.getName().replace(SECTION, "")));
                }
            }
            Collections.sort(sectionEntryList);
            sectionParser = new HWPSectionParser(this.classStyles, this.pageConfigs);

            for (int i = 0; i < sectionEntryList.size(); i++) {
                String sectionName = SECTION + Integer.toString(sectionEntryList.get(i));
                DocumentEntry sectionEntry = (DocumentEntry) bodyText.getEntry(sectionName);
                try (DocumentInputStream sectionStream = new DocumentInputStream(sectionEntry)) {
                    int sectionSize = sectionStream.available();
                    byte[] section = new byte[sectionSize];
                    sectionStream.readFully(section);

                    if ((flag & 0x01) == 0x01) {
                        section = CommonUtil.uncompress(section);
                    }
                    try (BufferedInputStream input = new BufferedInputStream(new ByteArrayInputStream(section))) {
                        sectionParser.parseSection(input);
                    }
                }

            }

            headerStream.close();
        } catch (Exception e) {
            throw e;
        } finally {
            if (headerStream != null) {
                headerStream.close();
            }
        }
    }

    /**
     *
     * @throws Exception
     */
    private void processDocument() throws Exception {
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);

        this.curPage = createPageElement();

        processSection();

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
     * @throws Exception
     */
    private void processSection() throws Exception {

        if (sectionParser == null) {
            throw new DocumentHtmlConverterException("The section parser has not been created.", 30248);
        }

        for (Document sectionDoc : sectionParser.getSectionDocs()) {
            NodeList sections = sectionDoc.getElementsByTagName(HWPXConstant.SECTION.getValue());

            for (int i = 0; i < sections.getLength(); i++) {
                Element section = (Element) sections.item(i);
                for (int j = 0; j < section.getChildNodes().getLength(); j++) {
                    Element paragraph = (Element) section.getChildNodes().item(j);
                    if (paragraph.getNodeType() == Node.ELEMENT_NODE && paragraph.getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH.getValue())) {
                        try {
                            processParagraph(null, paragraph);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.writeLog(Log.ERROR, HWPHTMLConverter.class.toGenericString(), "processSection", e.getMessage());
                        }
                    }
                }

            }
            //CommonUtil.printDomNode(sectionDoc);
        }
    }

    /**
     *
     * @param paragraph
     * @throws Exception
     */
    private void processParagraph(Element parent, Element paragraph) throws Exception {

        Element paragraphElement = createParagraphElement(paragraph, false, false);
        float top = Float.parseFloat(paragraphElement.getAttribute("top"));
        float height = Float.parseFloat(paragraphElement.getAttribute("height"));

        if (isPageBreakContain(top)) {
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
                if (sectionParser.resetRunText(run)) {
                    run.getParentNode().removeChild(run);
                } else {
                    processRun(run, paragraphElement);
                }
            }
        }
        prevParagraphLineTop = top + height;
    }

    /**
     *
     * @param run
     * @param paragraphElement
     * @throws Exception
     */
    private void processRun(Element run, Element paragraphElement) throws Exception {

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
                        paragraphElement.appendChild(runTabElement);
                        //tab이 나오면 새로운 run text로 생성하게끔 해놓음
                    }
                } else {
                    if (node.getTextContent().contains(HWPCTRLConstant.ENTITY_CTRL_EQED.getValue())) {
                        NodeList eqeds = node.getElementsByTagName(HWPXConstant.RUN_EQUATION.getValue());

                        if (eqeds.getLength() == 0) {
                            runElement.appendChild(createTextElement(node.getTextContent()));
                            Log.writeLog(Log.WARN, HWPHTMLConverter.class.toGenericString(), "processRun", "equation child does exist.");
                        } else {
                            for (int j = 0; j < eqeds.getLength(); j++) {
                                Element eqed = (Element) eqeds.item(j);
                                for (int k = 0; k < eqed.getChildNodes().getLength(); k++) {
                                    Element eqedProperty = (Element) eqed.getChildNodes().item(k);
                                    if (eqedProperty.getNodeName().equalsIgnoreCase(HWPXConstant.SCRIPT.getValue())) {
                                        runElement.appendChild(createTextElement(node.getTextContent().replaceAll(HWPCTRLConstant.TEXT_CTRL_EQED.getValue(), "")
                                                + getReplacedEQEDScript(eqedProperty.getAttribute("str"))));
                                    }
                                }
                            }
                        }
                    } else {
                        runElement.appendChild(createTextElement(node.getTextContent()));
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
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createLineElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createRectElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createArcElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createCurveElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createEllipseElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())) {
                Element svgDivElement = createSVGDivElement(node);
                svgDivElement.appendChild(createPolygonElement(node));
                processDrawText(svgDivElement, node);
                appendElement(paragraphElement, svgDivElement, node);

            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_OLE.getValue())) {
                //Element svgDivElement = createOleDivElement(node);
                //svgDivElement.appendChild(createOleElement(node));
                //processDrawText(svgDivElement, node);
                //paragraphElement.appendChild(svgDivElement);

                //TABLE    
            } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE.getValue())) {
                Element tableElement = createTableElement(node);
                paragraphElement.appendChild(tableElement);

                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeType() == Node.ELEMENT_NODE
                            && node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_ROW.getValue())) {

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
            }
        }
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
     * @param container
     * @throws Exception
     */
    private void processContainer(Element parent, Element container) throws Exception {
        
        parent.appendChild(createGroupElement(container));
        processGroupDrawText(parent, container);
        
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
                                if (sectionParser.resetRunText(run)) {
                                    run.getParentNode().removeChild(run);
                                } else {
                                    processRun(run, paragraphElement);
                                }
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
                                if (sectionParser.resetRunText(run)) {
                                    run.getParentNode().removeChild(run);
                                } else {
                                    processRun(run, paragraphElement);
                                }
                            }

                        }
                    }
                }
            }
        }
    }

    /**
     *
     * @param docInfo
     */
    private void parseDocInfo(BufferedInputStream docInfo) {

        HWPTagInfo tagInfo = new HWPTagInfo();
        BufferedInputStream bis = null;
        int boderSeq = 1;
        int charSeq = 0;
        int paraSeq = 0;
        try {
            while (true) {
                if (!tagInfo.readTagInfo(docInfo)) {
                    break;
                }
                byte[] record = new byte[tagInfo.getRecordSize()];
                docInfo.read(record);

                ClassStyle classStyle = new ClassStyle();

                switch (tagInfo.getRecordID()) {
                    case HWPTAG_BEGIN:
                        break;
                    case HWPTAG_BEGIN + 1: //아이디 매핑헤더 -> 매핑된 갯수 
                        break;
                    case HWPTAG_BEGIN + 2: //BinaryData
                        break;
                    case HWPTAG_BEGIN + 3: //font face
                        HWPFaceName faceName = new HWPFaceName(record);
                        fontNames.add(faceName);
                        break;
                    case HWPTAG_BEGIN + 4: //border
                        HWPBorderFill borderFill = new HWPBorderFill(record);
                        classStyle.setStyleName(classStylePrefix + "_" + "border_" + boderSeq++);
                        classStyle.setResource(borderFill.getResource());
                        break;
                    case HWPTAG_BEGIN + 5: //char shape
                        HWPCharShape charShape = new HWPCharShape(record, fontNames);
                        classStyle.setStyleName(classStylePrefix + "_" + "char_" + charSeq++);
                        classStyle.setResource(charShape.getResource());
                        break;
                    case HWPTAG_BEGIN + 6: //탭 정의
                        HWPTab tab = new HWPTab(record);
                        this.tabs.add(tab);
                        break;
                    case HWPTAG_BEGIN + 9:
                        HWPParagraphShape paragraphShape = new HWPParagraphShape(record);
                        paragraphShape.setId(paraSeq);
                        classStyle.setStyleName(classStylePrefix + "_" + "para_" + paraSeq++);
                        classStyle.setResource(paragraphShape.getResource());
                        paraShapes.add(paragraphShape);
                        break;
                    case HWPTAG_BEGIN + 10:
                        HWPStyle style = new HWPStyle(record);
                        styles.add(style);
                    default:
                        break;
                }

                if (classStyle.getStyleName() != null && !isContainedClassStyle(classStyle.getStyleName())) {
                    this.classStyles.add(classStyle);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.writeLog(Log.WARN, HWPHTMLConverter.class.toGenericString(), "parseDocInfo", e.getMessage());
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Log.writeLog(Log.WARN, HWPHTMLConverter.class.toGenericString(), "parseDocInfo", ex.getMessage());
            }
        }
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
     * @param paraShapeId
     * @return
     */
    private HWPParagraphShape getParagraphShape(int paraShapeId) {
        if (paraShapeId < this.paraShapes.size()) {
            return this.paraShapes.get(paraShapeId);
        } else {
            return null;
        }
    }

    /**
     *
     * @return
     */
    private Element createPageElement() {
        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (pageNo++));
        el.setAttribute("class", "page" + " " + PAGE_DEFAULT_CLASS);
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

        int paraPropertieID = Integer.parseInt(paragraph.getAttribute(HWPXConstant.PARAGRAPH_PROPERTY_ID_REF.getValue()));
        HWPParagraphShape paraShape = getParagraphShape(paraPropertieID);
        if (paraShape == null) {
            throw new DocumentHtmlConverterException(String.format("Invalid Paragraph Shape ref size. (%d), id (%d)", paraShapes.size(), paraPropertieID), 30247);
        }
        Element el = doc.createElement("div");
        el.setAttribute("id", "p_" + (paragraphNo++));
        el.setAttribute("class", classStylePrefix + "_" + "para_" + paraPropertieID);

        HWPHTMLExtractor.extractParagraphStyle(el, paragraph, pageConfigs.get(pageConfigNo), isGSOSubList, isCellSubList);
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

    /**
     *
     * @param ctrlHeader
     * @return
     */
    private Element createTableElement(Element table) {
        Element el = doc.createElement("table");
        el.setAttribute("id", "table_" + (tableNo));
        el.setAttribute("style", HWPHTMLExtractor.extractTableStyle(el, table));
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
     * @param width
     * @param type
     * @return
     */
    private Element createRunTabElement(Element tab) {
        Element el = doc.createElement("span");
        el.setAttribute("style", HWPHTMLExtractor.extractTab(tab));
        return el;
    }

    /**
     *
     * @param shape
     * @return
     */
    private Element createSVGDivElement(Element shape) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "svgImage_" + (svgNo));
        el.setAttribute("style", HWPHTMLExtractor.extractSVGDivStyle(el, shape, pageConfigs.get(pageConfigNo)));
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
        el.setAttribute("style", HWPHTMLExtractor.extractGroupShapesTextDivStyle(el, shape, pageConfigs.get(pageConfigNo)));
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
        el.setAttribute("style", HWPHTMLExtractor.extractCaptionTextDivStyle(shape));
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
        HWPHTMLExtractor.makePictureComponent(svg, picture, imageNo);
        
        for(int i=0; i<svg.getChildNodes().getLength(); i++) {
            Element shape = (Element)svg.getChildNodes().item(i);
            if(shape.getNodeName().equalsIgnoreCase("image")) {
                String imgSrc = "";
                String binaryItemIDRef = shape.getAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue());
                HWPPictureData pictureData = this.pictureDatas.get(Integer.parseInt(binaryItemIDRef));
                if (pictureData != null) {
                    imgSrc = String.format("data:image/%s;base64,%s", pictureData.getExtenstion(), Base64.getEncoder().encodeToString(pictureData.getContent()));
                }            
                if (!imgSrc.isEmpty()) {
                    shape.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", imgSrc);
                } else {
                    shape.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", "");
                }
                imageNo++;
            }
            break;
        }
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
        HWPHTMLExtractor.makeGroupComponent(svg, groupElement, group, imageNo);
        
        for (int i = 0; i < groupElement.getChildNodes().getLength(); i++) {
            Element node = (Element) groupElement.getChildNodes().item(i);
            
            if (node.getNodeName().equalsIgnoreCase("image")) {
                String imgSrc = "";
                String binaryItemIDRef = node.getAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue());
                HWPPictureData pictureData = this.pictureDatas.get(Integer.parseInt(binaryItemIDRef));
                if (pictureData != null) {
                    imgSrc = String.format("data:image/%s;base64,%s", pictureData.getExtenstion(), Base64.getEncoder().encodeToString(pictureData.getContent()));
                }

                if (!imgSrc.isEmpty()) {
                    node.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", imgSrc);
                } else {
                    node.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", "");
                }
                imageNo++;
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
        HWPHTMLExtractor.makeLineComponent(svg, line);
        return svg;
    }

    /**
     *
     * @param rect
     * @return
     */
    private Element createRectElement(Element rect) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPHTMLExtractor.makeRectComponent(svg, rect);
        return svg;
    }

    /**
     *
     * @param arc
     * @return
     */
    private Element createArcElement(Element arc) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPHTMLExtractor.makeArcComponent(svg, arc);
        return svg;
    }

    /**
     *
     * @param curve
     * @return
     */
    private Element createCurveElement(Element curve) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPHTMLExtractor.makeCurveComponent(svg, curve);
        return svg;
    }

    /**
     *
     * @param ellipse
     * @return
     */
    private Element createEllipseElement(Element ellipse) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPHTMLExtractor.makeEllipseComponent(svg, ellipse);
        return svg;
    }

    /**
     *
     * @param polygon
     * @return
     */
    private Element createPolygonElement(Element polygon) {
        Element svg = doc.createElementNS(SVGNS, "svg");
        HWPHTMLExtractor.makePolygonComponent(svg, polygon);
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
     * @param verticalPositions
     * @return
     */
    private boolean isPageBreakContain(float top) {
        if (prevParagraphLineTop > top && (prevParagraphLineTop - top) > 200.0f) {
            return true;
        }

        return false;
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
}
