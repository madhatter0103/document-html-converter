/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.converter;

import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.ms.model.XWPFTableWidth;
import madhatter.document.html.converver.ms.model.XWPFWordHTMLExtractor;
import com.microsoft.schemas.vml.CTImageData;
import com.microsoft.schemas.vml.CTRoundRect;
import com.microsoft.schemas.vml.CTShape;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.commons.imaging.ImageFormats;
import org.apache.commons.imaging.Imaging;
import org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy;
import org.apache.poi.xwpf.usermodel.IBody;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.ICell;
import org.apache.poi.xwpf.usermodel.IRunBody;
import org.apache.poi.xwpf.usermodel.IRunElement;
import org.w3c.dom.Document;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFPicture;
import org.apache.poi.xwpf.usermodel.XWPFPictureData;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFSDT;
import org.apache.poi.xwpf.usermodel.XWPFSDTCell;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.SimpleValue;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.XmlObject;
import org.openxmlformats.schemas.drawingml.x2006.spreadsheetDrawing.CTDrawing;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTDecimalNumber;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPicture;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGrid;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGridCol;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTrPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTxbxContent;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STStyleType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.w3c.dom.Attr;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
public class XWPFWordHTMLConveter implements HTMLConverter {

    private final XWPFDocument _doc;
    private List<String> pages;
    private List<ClassStyle> classStyles;
    private String classStylePrefix = "sc";
    protected Document doc;
    private Element curPage;
    private Element header;
    private Element footer;
    private int tableNo = 0;
    private int imageNo = 0;
    private int pageNo = 1;
    private int paragraphNo = 1;
    private int runText = 1;
    XWPFHeaderFooterPolicy headerFooterPolicy;

    /**
     *
     * @param is
     * @throws Exception
     */
    public XWPFWordHTMLConveter(InputStream is) throws Exception {
        _doc = new XWPFDocument(is);
        headerFooterPolicy = _doc.getHeaderFooterPolicy();

        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);

        this.pages = new ArrayList<>();
        this.classStyles = new ArrayList<>();

    }

    /**
     *
     * @return
     */
    @Override
    public XWPFDocument getFilesystem() {
        return _doc;
    }

    @Override
    public List<String> convertHTML() throws Exception {
        processDocument();
        return this.pages;
    }

    @Override
    public List<ClassStyle> getClassStyles() {
        return classStyles;
    }

    public void setClassStyles(List<ClassStyle> classStyles) {
        this.classStyles = classStyles;
    }
    
    /**
     * 
     * @param classStylePrefix 
     */
    @Override
    public void setClassStylePrefix(String classStylePrefix) {
        this.classStylePrefix = classStylePrefix;
    }

    /**
     *
     * @throws Exception
     */
    private void processDocument() throws Exception {

        processHeader();
        this.curPage = createPageElement();
        
        for (IBodyElement element : _doc.getBodyElements()) {
            if (element instanceof XWPFParagraph) {

                XWPFParagraph paragraph = (XWPFParagraph) element;
                processParagraph(paragraph);

            } else if (element instanceof XWPFTable) {
                XWPFTable table = (XWPFTable) element;
                Element tableElement = createTableElement(table);

                for (int i = 0; i < table.getRows().size(); i++) {
                    XWPFTableRow row = table.getRow(i);
                    processRow(tableElement, row, i);
                }
                curPage.appendChild(tableElement);
            } else if (element instanceof XWPFSDT) {
                ;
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
     * @param table
     * @return
     */
    private Element createTableElement(XWPFTable table) {

        Element el = doc.createElement("table");
        String tableClassName = createTableStyle(table, this.tableNo++);
        el.setAttribute("class", tableClassName);
        el.setAttribute("style", XWPFWordHTMLExtractor.extractTableStyle(table));
        return el;
    }

    /**
     *
     * @param table
     * @param tableNo
     * @return
     */
    private String createTableStyle(XWPFTable table, int tableNo) {

        ClassStyle tableClassStyle = new ClassStyle();
        String tableStyleName = "table_" + tableNo;
        tableClassStyle.setStyleName(tableStyleName);

        tableClassStyle.setResource(XWPFWordHTMLExtractor.extractTableStyle(table, tableNo));
        if (!this.isContainedClassStyle(tableStyleName)) {
            this.classStyles.add(tableClassStyle);
        }

        ClassStyle tableCellClassStyle = new ClassStyle();
        String tableCellStyleName = tableStyleName + " td";
        tableCellClassStyle.setStyleName(tableCellStyleName);
        tableCellClassStyle.setResource(XWPFWordHTMLExtractor.extractTableCellStyle(table));

        if (!isContainedClassStyle(tableCellStyleName)) {
            this.classStyles.add(tableCellClassStyle);
        }

        return tableStyleName;
    }

    /**
     *
     * @param tableElement
     * @param tableRow
     * @param rowIndex
     */
    private void processRow(Element tableElement, XWPFTableRow tableRow, int rowIndex) {

        Element trElement = doc.createElement("tr");

        List<ICell> cells = tableRow.getTableICells();
        for (int i = 0; i < cells.size(); i++) {
            ICell cell = cells.get(i);
            if (cell instanceof XWPFTableCell) {
                XWPFTableCell tableCell = (XWPFTableCell) cell;
                if (isVMergeStartCell(tableCell)) {
                    int rowSpan = getMergedRowCount(tableCell, rowIndex);
                    processCell(trElement, tableCell, rowSpan);
                } else {
                    if(!isVMergeContinueCell(tableCell))
                        processCell(trElement, tableCell, 1);
                }
            } else if (cell instanceof XWPFSDTCell) {
                ;
            }
        }
        trElement.setAttribute("style", XWPFWordHTMLExtractor.extractTableRowStyle(tableRow));
        tableElement.appendChild(trElement);
    }

    /**
     *
     * @param trElement
     * @param tableCell
     * @param rowSpan
     */
    private void processCell(Element trElement, XWPFTableCell tableCell, int rowSpan) {

        Element tdElement = doc.createElement("td");

        if (rowSpan > 1) {
            tdElement.setAttribute("rowspan", "" + rowSpan);
        }

        if (tableCell.getCTTc().isSetTcPr()) {
            CTTcPr tcPR = tableCell.getCTTc().getTcPr();
            if (tcPR.isSetGridSpan()) {
                tdElement.setAttribute("colspan", "" + tcPR.getGridSpan().getVal());
            }
        }
        tdElement.setAttribute("style", XWPFWordHTMLExtractor.extractTableCellStyle(tableCell));

        for (XWPFParagraph paragraph : tableCell.getParagraphs()) {
            Element paragraphElement = createParagraphElement(paragraph);

            tdElement.appendChild(paragraphElement);
            for (IRunElement iRunElement : paragraph.getRuns()) {
                try {
                    processRun(paragraphElement, paragraph, iRunElement);
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.writeLog(Log.WARN, XWPFWordHTMLConveter.class.toGenericString(), "processCell", e.getMessage());
                }
            }
        }
        trElement.appendChild(tdElement);
    }

    /**
     *
     * @param paragraph
     */
    private void processParagraph(XWPFParagraph paragraph) {
        try {
            if (paragraph.getCTP().getPPr() != null && paragraph.getCTP().getPPr().getSectPr() != null && 
                    paragraph.getCTP().getPPr().getSectPr().getCols() != null && paragraph.getCTP().getPPr().getSectPr().getCols().sizeOfColArray() == 0) {
                //lastParagraph
                headerFooterPolicy = new XWPFHeaderFooterPolicy(_doc, paragraph.getCTP().getPPr().getSectPr());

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
                this.curPage = createPageElement();

            } 
            
            Element paragraphElement = createParagraphElement(paragraph);
            curPage.appendChild(paragraphElement);
            
            if(paragraph.getCTPPr() != null && paragraph.getCTPPr().getNumPr() != null) {
                //System.out.println(paragraph.getCTPPr().getNumPr().getNumId().getVal());
            }
            for (IRunElement iRunElement : paragraph.getRuns()) {
                processRun(paragraphElement, paragraph, iRunElement);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.writeLog(Log.WARN, XWPFWordHTMLConveter.class.toGenericString(), "processParagraph", e.getMessage());
        }
    }

    /**
     *
     */
    private void processHeader() {

        XWPFHeader header = null;

        if (headerFooterPolicy.getFirstPageHeader() != null && pageNo == 1) {
            header = headerFooterPolicy.getFirstPageHeader();
        }

        if (headerFooterPolicy.getEvenPageHeader() != null && pageNo % 2 == 0) {
            header = headerFooterPolicy.getEvenPageHeader();
        }

        if (headerFooterPolicy.getOddPageHeader() != null && pageNo % 2 == 1) {
            header = headerFooterPolicy.getOddPageHeader();
        }

        if (header != null) {
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                for (XWPFRun run : paragraph.getRuns()) {
                    //System.out.println(run.getCTR().xmlText());
                }
            }
        }

    }

    /**
     *
     * @param paragraphElement
     * @param iRunElement
     * @throws Exception
     */
    private void processRun(Element paragraphElement, XWPFParagraph paragraph, IRunElement iRunElement) throws Exception {

        if (iRunElement instanceof XWPFRun) {
            XWPFRun run = (XWPFRun) iRunElement;
            CTR ctr = run.getCTR();
            if(ctr.getLastRenderedPageBreakArray().length > 0) {
            //lastParagraph
                headerFooterPolicy = new XWPFHeaderFooterPolicy(_doc, ((XWPFParagraph)run.getParent()).getCTP().getPPr().getSectPr());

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
                this.curPage = createPageElement();   
            }
            
            //w:br w:type="textWrapping" 이 앞인지 뒤인지 확인 필요
            if(!ctr.getBrList().isEmpty()) {
                paragraphElement = null;
                paragraphElement = createParagraphElement(paragraph);
                curPage.appendChild(paragraphElement);
            }
            
            Element runElement = createParagraphRunElement(run);
            if(!run.text().isEmpty()) {
                runElement.appendChild(createTextElement(run.text()));
            }
            paragraphElement.appendChild(runElement);
            //doc -> docx로 변환된 파일은 임베딩 목록으로 추출
            for(XWPFPicture picture : run.getEmbeddedPictures()) {
                if (picture.getPictureData() != null) { 
                    
                    Element imageDiv = createImageDivElement(picture.getCTPicture());
                    imageDiv.appendChild(createImageElement(picture.getPictureData()));
                    runElement.appendChild(imageDiv);
                }
            }
            
            for (CTDrawing ctDrawing : getAllDrawings(run)) {
                for (CTTxbxContent txbxContent : getTextBoxContent(ctDrawing)) {
                    //if textBox exist
                    Element textBoxELement = createTextBoxElement(ctDrawing);
                    runElement.appendChild(textBoxELement);
                    //paragraph
                    for (CTP textBoxCTP : txbxContent.getPList()) {
                        XWPFParagraph textBoxPara = new XWPFParagraph(textBoxCTP, (IBody) run.getParent().getPart());
                        
                        Element textBoxParagraphElement = createParagraphElement(textBoxPara, true);
                        textBoxELement.appendChild(textBoxParagraphElement);

                        for (CTR textBoxCTR : textBoxCTP.getRList()) {
                            XWPFRun textBoxRun = new XWPFRun(textBoxCTR, (IRunBody) textBoxPara);
                            if (textBoxRun.getCTR().getRPr().getColorArray().length > 0) {
                                textBoxRun.setColor(textBoxRun.getCTR().getRPr().getColorArray(0).xgetVal().getStringValue());
                            }                  
                            if (textBoxRun.getCTR().getRPr().getSzArray().length > 0) {
                                textBoxRun.setFontSize(Double.parseDouble(textBoxRun.getCTR().getRPr().getSzArray(0).xgetVal().getStringValue()) / 2);
                            } 
                            if (textBoxRun.getCTR().getRPr().getRFontsArray().length > 0) {
                                textBoxRun.setFontFamily(textBoxRun.getCTR().getRPr().getRFontsArray(0).xgetEastAsia().getStringValue());
                            }
                            Element textBoxRunElement = createParagraphRunElement(textBoxRun);
                            textBoxParagraphElement.appendChild(textBoxRunElement);
                            StringBuilder sb = new StringBuilder();
                            for (CTText text : textBoxCTR.getTList()) {
                                sb.append(text.getStringValue());
                            }
                            
                            if(!sb.toString().trim().isEmpty()) {
                                textBoxRunElement.appendChild(createTextElement(sb.toString()));
                            }
                        }
                    }

                }
            }

            for (CTPicture picture : ctr.getPictList()) {
                XmlCursor pictureCur = picture.newCursor();
                pictureCur.selectPath("./*");
                while (pictureCur.toNextSelection()) {
                    XmlObject obj = pictureCur.getObject();
                    if (obj instanceof CTShape) {
                        CTShape shape = (CTShape) obj;
                        for (CTImageData imageData : shape.getImagedataList()) {
                            XWPFPictureData pictureData = _doc.getPictureDataByID(imageData.getId2());

                            if (pictureData != null) {
                                Element imageDiv = createImageDivElement(shape.getStyle());
                                imageDiv.appendChild(createImageElement(pictureData));
                                runElement.appendChild(imageDiv);
                            }

                        }
                    } else if (obj instanceof CTRoundRect) {
                        CTRoundRect rect = (CTRoundRect) obj;
                        for (CTImageData imageData : rect.getImagedataList()) {
                            XWPFPictureData pictureData = _doc.getPictureDataByID(imageData.getId2());

                            if (pictureData != null) {
                                Element imageDiv = createImageDivElement(rect.getStyle());
                                imageDiv.appendChild(createImageElement(pictureData));
                                runElement.appendChild(imageDiv);
                            }
                        }
                    }
                }
                pictureCur.dispose();
            }

        }
    }

    /**
     *
     * @param run
     * @return
     * @throws Exception
     */
    private static List<CTDrawing> getAllDrawings(XWPFRun run) throws Exception {
        CTR ctR = run.getCTR();
        XmlCursor cursor = ctR.newCursor();
        cursor.selectPath("declare namespace w='http://schemas.openxmlformats.org/wordprocessingml/2006/main' .//w:drawing");
        List<CTDrawing> drawings = new ArrayList<CTDrawing>();
        while (cursor.hasNextSelection()) {
            cursor.toNextSelection();
            XmlObject obj = cursor.getObject();
            CTDrawing drawing = CTDrawing.Factory.parse(obj.newInputStream());
            drawings.add(drawing);
        }
        return drawings;
    }

    /**
     *
     * @param drawing
     * @return
     * @throws Exception
     */
    private static List<CTTxbxContent> getTextBoxContent(CTDrawing drawing) throws Exception {
        XmlCursor cursor = drawing.newCursor();
        cursor.selectPath("declare namespace w='http://schemas.openxmlformats.org/wordprocessingml/2006/main' .//w:txbxContent");
        List<CTTxbxContent> txbxContents = new ArrayList<CTTxbxContent>();
        while (cursor.hasNextSelection()) {
            cursor.toNextSelection();
            XmlObject obj = cursor.getObject();
            CTTxbxContent txbxContent = CTTxbxContent.Factory.parse(obj.newInputStream());
            txbxContents.add(txbxContent);
            break;
        }

        return txbxContents;
    }

    /**
     *
     * @param style
     * @return
     * @throws Exception
     */
    private Element createImageDivElement(String style) throws Exception {

        Element el = doc.createElement("div");
        el.setAttribute("id", "pageImage_" + (imageNo++));
        el.setAttribute("style", XWPFWordHTMLExtractor.extractImageDivStyle(style));
        return el;
    }

    /**
     * 
     * @param picture
     * @return
     * @throws Exception 
     */
    private Element createImageDivElement(org.openxmlformats.schemas.drawingml.x2006.picture.CTPicture picture) throws Exception {

        Element el = doc.createElement("div");
        el.setAttribute("id", "pageImage_" + (imageNo++));
        if(picture.getSpPr()!= null)
            el.setAttribute("style", XWPFWordHTMLExtractor.extractImageDivStyle(picture.getSpPr()));
        return el;
    }
    
    /**
     *
     * @param pictureData
     * @return
     * @throws Exception
     */
    private Element createImageElement(XWPFPictureData pictureData) throws Exception {
        Element el = doc.createElement("img");
        el.setAttribute("style", XWPFWordHTMLExtractor.extractImageStyle());
        
        String imgSrc =""; 
        
        if (pictureData.suggestFileExtension().equalsIgnoreCase("tiff")) {
            BufferedImage origin = ImageIO.read(new ByteArrayInputStream(pictureData.getData()));    
            imgSrc = String.format("data:image/%s;base64,%s", ImageFormats.PNG, Base64.getEncoder().encodeToString(Imaging.writeImageToBytes(origin, ImageFormats.PNG)));
        } else {
            imgSrc = String.format("data:image/%s;base64,%s", pictureData.suggestFileExtension(), Base64.getEncoder().encodeToString(pictureData.getData()));
        }

        if (!imgSrc.isEmpty()) {
            el.setAttribute("src", imgSrc);
        } else {
            el.setAttribute("src", "");
        }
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
     * @param run
     * @return
     */
    private Element createParagraphRunElement(XWPFRun run) {
        Element el = doc.createElement("span");
        el.setAttribute("id", "r_" + (runText++));
        el.setAttribute("style", XWPFWordHTMLExtractor.extractParagraphRunStyle(run));
        return el;
    }

    /**
     *
     * @return
     */
    private Element createPageElement() {
        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (pageNo++));
        el.setAttribute("class", "page");
        if(_doc.getDocument().getBody().getSectPr() != null)
            el.setAttribute("style", XWPFWordHTMLExtractor.extractPageStyle(_doc.getDocument().getBody().getSectPr()));
        return el;
    }

    /**
     *
     * @param ctDrawing
     * @return
     */
    private Element createTextBoxElement(CTDrawing ctDrawing) {
        Element el = doc.createElement("div");
        el.setAttribute("style", XWPFWordHTMLExtractor.extractTextBoxStyle(ctDrawing));
        return el;
    }

    /**
     *
     * @param paragraph
     * @param isTextBox
     * @return
     */
    private Element createParagraphElement(XWPFParagraph paragraph, boolean isTextBox) {
        Element el = doc.createElement("p");
        el.setAttribute("id", "p_" + (paragraphNo++));
        el.setAttribute("style", XWPFWordHTMLExtractor.extractParagraphStyle(paragraph, isTextBox));

        return el;
    }

    /**
     *
     * @param paragraph
     * @return
     */
    private Element createParagraphElement(XWPFParagraph paragraph) {
        Element el = doc.createElement("p");
        el.setAttribute("id", "p_" + (paragraphNo++));
        el.setAttribute("style", XWPFWordHTMLExtractor.extractParagraphStyle(paragraph, false));

        return el;
    }

    /**
     *
     * @param cell
     * @return
     */
    private static boolean isVMergeStartCell(XWPFTableCell cell) {
        if (cell.getCTTc().isSetTcPr()) {
            CTTcPr tcPR = cell.getCTTc().getTcPr();
            if (tcPR.isSetVMerge() && tcPR.getVMerge().getVal() == STMerge.RESTART) {
                return true;
            }

        }
        return false;
    }
    
    /**
     *
     * @param cell
     * @return
     */
    private static boolean isVMergeContinueCell(XWPFTableCell cell) {
        if (cell.getCTTc().isSetTcPr()) {
            CTTcPr tcPR = cell.getCTTc().getTcPr();
            if (tcPR.isSetVMerge() && tcPR.getVMerge().getVal() == STMerge.CONTINUE || tcPR.isSetVMerge() && tcPR.getVMerge().getVal() == null) {
                return true;
            }

        }
        return false;
    }

    /**
     *
     * @param cell
     * @return
     */
    private int getMergedRowCount(XWPFTableCell curCell, int rowIndex) {

        int count = 1;
        if (curCell.getCTTc().isSetTcPr()) {
            CTTcPr curCellPR = curCell.getCTTc().getTcPr();
            if (curCellPR.isSetVMerge() && curCellPR.getVMerge().getVal() == STMerge.RESTART) {
                XWPFTable table = curCell.getTableRow().getTable();

                int i = rowIndex + 1;
                while (true) {
                    if (i >= table.getRows().size()) {
                        break;
                    }
                    if (isVMergeStartRow(table.getRow(i))) {
                        break;
                    }
                    count++;
                    i++;
                }

            }
        }
        return count;
    }

    /**
     *
     * @param row
     * @return
     */
    private static boolean isVMergeStartRow(XWPFTableRow row) {

        for (int i = 0; i < row.getTableICells().size(); i++) {
            ICell cell = row.getTableICells().get(i);
            if (cell instanceof XWPFTableCell) {
                XWPFTableCell tableCell = (XWPFTableCell) cell;
                if (isVMergeStartCell(tableCell)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     *
     * @param table
     * @return
     */
    private static float[] computeColWidths(XWPFTable table) {

        XWPFTableRow firstRow = getFirstRow(table);
        float[] colWidths;
        // Get first row to know if there is cell which have gridSpan to compute
        // columns number.
        int nbCols = getNumberOfColumns(firstRow);

        // Compare nbCols computed with number of grid colList
        CTTblGrid grid = table.getCTTbl().getTblGrid();
        List<CTTblGridCol> cols = getGridColList(grid);
        if (nbCols > cols.size()) {
            Collection<Float> maxColWidths = null;
            Collection<Float> currentColWidths = null;

            // nbCols computed is not equals to number of grid colList
            // columns width must be computed by looping for each row/cells
            List<XWPFTableRow> rows = table.getRows();
            for (XWPFTableRow row : rows) {
                currentColWidths = computeColWidths(row);
                if (maxColWidths == null) {
                    maxColWidths = currentColWidths;
                } else {
                    if (currentColWidths.size() > maxColWidths.size()) {
                        maxColWidths = currentColWidths;
                    }
                }
            }

            colWidths = new float[maxColWidths.size()];
            int i = 0;
            for (Float colWidth : maxColWidths) {
                colWidths[i++] = colWidth;
            }
            return colWidths;

        } else {
            // If w:gridAfter is defined, ignore the last columns defined on the gridColumn
            int nbColumnsToIgnoreBefore = getNbColumnsToIgnore(firstRow, true);
            int nbColumnsToIgnoreAfter = getNbColumnsToIgnore(firstRow, false);
            int nbColumns = cols.size() - nbColumnsToIgnoreBefore - nbColumnsToIgnoreAfter;

            // nbCols computed is equals to number of grid colList
            // columns width can be computed by using the grid colList
            colWidths = new float[nbColumns];
            for (int i = nbColumnsToIgnoreBefore; i < colWidths.length; i++) {
                CTTblGridCol tblGridCol = cols.get(i);
                colWidths[i] = (float) ((SimpleValue) tblGridCol.xgetW()).getFloatValue() / 20;
            }
        }
        return colWidths;
    }

    /**
     *
     * @param row
     * @return
     */
    private static Collection<Float> computeColWidths(XWPFTableRow row) {
        List<Float> colWidths = new ArrayList<Float>();
        List<XWPFTableCell> cells = row.getTableCells();
        for (XWPFTableCell cell : cells) {

            // Width
            CTTblWidth width = getWidth(cell);
            if (width != null) {
                int nb = 1;
                CTDecimalNumber gridSpan = getGridSpan(cell);
                XWPFTableWidth tableCellWidth = getTableWidth(cell);
                if (gridSpan != null) {
                    nb = gridSpan.getVal().intValue();
                }
                for (int i = 0; i < nb; i++) {
                    colWidths.add(tableCellWidth.width / nb);
                }
            }
        }
        return colWidths;
    }

    /**
     *
     * @param cell
     * @return
     */
    private static XWPFTableWidth getTableWidth(XWPFTableCell cell) {
        float width = 0;
        boolean percentUnit = false;
        CTTcPr tcPr = cell.getCTTc().getTcPr();
        if (tcPr != null && tcPr.isSetTcW()) {
            CTTblWidth tblWidth = tcPr.getTcW();
            return getTableWidth(tblWidth);
        }
        return new XWPFTableWidth(width, percentUnit);
    }

    /**
     *
     * @param tblWidth
     * @return
     */
    private static XWPFTableWidth getTableWidth(CTTblWidth tblWidth) {
        if (tblWidth == null) {
            return null;
        }
        Float width = getTblWidthW(tblWidth);
        if (width == null) {
            return null;
        }
        boolean percentUnit = (STTblWidth.INT_PCT == tblWidth.getType().intValue());
        if (percentUnit) {
            width = width / 100f;
        } else {
            width = width / 20;
        }
        return new XWPFTableWidth(width, percentUnit);
    }

    /**
     *
     * @param tblWidth
     * @return
     */
    private static Float getTblWidthW(CTTblWidth tblWidth) {
        try {
            return ((SimpleValue) tblWidth.xgetW()).getFloatValue();
        } catch (Throwable e) {
            // float value.Ex : <w:tblW w:w="9288.0" w:type="dxa" />
            Attr attr = (Attr) tblWidth.getDomNode().getAttributes().getNamedItemNS("http://schemas.openxmlformats.org/wordprocessingml/2006/main",
                    "w");
            if (attr != null) {
                return Float.valueOf(attr.getValue());
            }
        }
        return null;
    }

    /**
     *
     * @param cell
     * @return
     */
    private static CTDecimalNumber getGridSpan(XWPFTableCell cell) {
        if (cell.getCTTc().getTcPr() != null) {
            return cell.getCTTc().getTcPr().getGridSpan();
        }

        return null;
    }

    private static CTTblWidth getWidth(XWPFTableCell cell) {
        CTTcPr tcPr = cell.getCTTc().getTcPr();
        if (tcPr == null) {
            return null;
        }
        return tcPr.getTcW();
    }

    /**
     *
     * @param row
     * @param before
     * @return
     */
    private static int getNbColumnsToIgnore(XWPFTableRow row, boolean before) {
        CTTrPr trPr = row.getCtRow().getTrPr();
        if (trPr == null) {
            return 0;
        }

        List<CTDecimalNumber> gridBeforeAfters = before ? trPr.getGridBeforeList() : trPr.getGridAfterList();
        if (gridBeforeAfters == null || gridBeforeAfters.size() < 1) {
            return 0;
        }
        int nbColumns = 0;
        BigInteger val = null;
        for (CTDecimalNumber gridBeforeAfter : gridBeforeAfters) {
            val = gridBeforeAfter.getVal();
            if (val != null) {
                nbColumns += val.intValue();
            }
        }

        return nbColumns;
    }

    /**
     *
     * @param grid
     * @return
     */
    private static List<CTTblGridCol> getGridColList(CTTblGrid grid) {
        List<CTTblGridCol> newCols = new ArrayList<CTTblGridCol>();
        List<CTTblGridCol> cols = grid.getGridColList();
        for (CTTblGridCol col : cols) {
            if (((SimpleValue) col.xgetW()).getFloatValue() >= 0) {
                newCols.add(col);
            }
        }
        return newCols;
    }

    /**
     *
     * @param row
     * @return
     */
    private static int getNumberOfColumns(XWPFTableRow row) {
        if (row == null) {
            return 0;
        }
        int nbCols = 0;
        List<XWPFTableCell> tableCellsOffFirstRow = row.getTableCells();
        for (XWPFTableCell tableCellOffFirstRow : tableCellsOffFirstRow) {
            CTDecimalNumber gridSpan = getGridSpan(tableCellOffFirstRow);
            if (gridSpan != null) {
                nbCols += gridSpan.getVal().intValue();
            } else {
                nbCols += 1;
            }
        }
        return nbCols;
    }

    /**
     *
     * @param table
     * @return
     */
    private static XWPFTableRow getFirstRow(XWPFTable table) {
        int numberOfRows = table.getNumberOfRows();
        if (numberOfRows > 0) {
            return table.getRow(0);
        }
        return null;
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
     * not update simple parsing
     *
     * @param styleID
     */
    private void updateClassStyle(String styleID, STStyleType.Enum type) {

        if (!isContainedClassStyle(styleID)) {
            XWPFStyle style = _doc.getStyles().getStyle(styleID);

            if (style.getType().equals(type)) {
                ClassStyle classStyle = new ClassStyle();
                classStyle.setStyleName(styleID);
                classStyle.setResource(XWPFWordHTMLExtractor.extractStyle(style));
                this.classStyles.add(classStyle);
            }
        }

    }
}
