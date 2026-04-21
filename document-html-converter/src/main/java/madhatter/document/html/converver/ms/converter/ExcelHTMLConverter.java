/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.converter;

import madhatter.document.html.converver.model.ClassStyle;
import static madhatter.document.html.converver.constant.CommonConstant.LINE_SEPARATOR;
import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.ms.model.SheetDrawingPosition;
import madhatter.document.html.converver.util.CommonUtil;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import lombok.Data;
import org.apache.poi.hssf.extractor.ExcelExtractor;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFDataFormatter;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFPictureData;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFShape;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFTextbox;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.formula.eval.ErrorEval;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import static org.apache.poi.ss.usermodel.CellType.BLANK;
import static org.apache.poi.ss.usermodel.CellType._NONE;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PictureData;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
@Data
public class ExcelHTMLConverter implements HTMLConverter {

    private final HSSFWorkbook _wb;
    private final HSSFDataFormatter _formatter;
    private final HSSFPalette _colors;

    private static final Map<HorizontalAlignment, String> HALIGN = mapFor(
            HorizontalAlignment.LEFT, "left",
            HorizontalAlignment.CENTER, "center",
            HorizontalAlignment.RIGHT, "right",
            HorizontalAlignment.FILL, "left",
            HorizontalAlignment.JUSTIFY, "left",
            HorizontalAlignment.CENTER_SELECTION, "center");

    private static final Map<VerticalAlignment, String> VALIGN = mapFor(
            VerticalAlignment.BOTTOM, "bottom",
            VerticalAlignment.CENTER, "middle",
            VerticalAlignment.TOP, "top");

    private static final Map<BorderStyle, String> BORDER = mapFor(
            BorderStyle.DASH_DOT, "dashed 1pt",
            BorderStyle.DASH_DOT_DOT, "dashed 1pt",
            BorderStyle.DASHED, "dashed 1pt",
            BorderStyle.DOTTED, "dotted 1pt",
            BorderStyle.DOUBLE, "double 3pt",
            BorderStyle.HAIR, "solid 1pt",
            BorderStyle.MEDIUM, "solid 2pt",
            BorderStyle.MEDIUM_DASH_DOT, "dashed 2pt",
            BorderStyle.MEDIUM_DASH_DOT_DOT, "dashed 2pt",
            BorderStyle.MEDIUM_DASHED, "dashed 2pt",
            BorderStyle.NONE, "none",
            BorderStyle.SLANTED_DASH_DOT, "dashed 2pt",
            BorderStyle.THICK, "solid 3pt",
            BorderStyle.THIN, "dashed 1pt");

    private static final int IDX_TABLE_WIDTH = -2;
    private static final int IDX_HEADER_COL_WIDTH = -1;

    private static final String TYPE_PICTURE = "pitcure";
    private static final String TYPE_TEXTBOX = "textbox";

    private static final HSSFColor HSSF_AUTO = HSSFColorPredefined.AUTOMATIC.getColor();

    protected Document doc;
    protected Element curSheet;
    protected String curSheetName;

    private String globalStyle;
    private List<ClassStyle> classStyles;
    private List<String> sheetsHTML;
    private String classStylePrefix = "sc";

    private boolean gotBounds;
    private int firstColumn;
    private int endColumn;

    private static final String UNIT = "px";
    private int imageCount = 0;
    private int rowSeq = 1;
    private int colSeq = 1;
    private static final int MAX_BLANK_ROW_SIZE = 50;

    /**
     *
     * @param <K>
     * @param <V>
     * @param mapping
     * @return
     */
    @SuppressWarnings({"unchecked"})
    private static <K, V> Map<K, V> mapFor(Object... mapping) {
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < mapping.length; i += 2) {
            map.put((K) mapping[i], (V) mapping[i + 1]);
        }
        return map;
    }

    /**
     *
     * @param is
     * @throws Exception
     */
    public ExcelHTMLConverter(InputStream is) throws Exception {
        _wb = new HSSFWorkbook(new POIFSFileSystem(is));
        _wb.setMissingCellPolicy(Row.MissingCellPolicy.RETURN_NULL_AND_BLANK);

        _formatter = new HSSFDataFormatter();
        _colors = _wb.getCustomPalette();

        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);

        this.classStyles = new ArrayList<>();
        this.sheetsHTML = new ArrayList<>();
    }

    /**
     *
     * @return @throws Exception
     */
    @Override
    public List<String> convertHTML() throws Exception {
        convert();

        return this.sheetsHTML;
    }

    @Override
    public HSSFWorkbook getFilesystem() {
        return _wb;
    }

    @Override
    public List<ClassStyle> getClassStyles() {
        return this.classStyles;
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

    /**
     *
     * @throws Exception
     */
    public void convert() throws Exception {

        try {
            ExcelExtractor extractor = new ExcelExtractor(_wb);
            extractor.setIncludeSheetNames(true);
            extractor.setIncludeHeadersFooters(true);
            extractor.setIncludeBlankCells(true);
            extractor.setIncludeCellComments(true);

            StringBuilder sb = new StringBuilder();
            this.globalStyle = sb.toString();
            convertSheets();

        } catch (Exception e) {
            throw e;
        }

    }

    /**
     *
     * @return
     */
    private void convertSheets() throws Exception {

        for (int i = 0; i < _wb.getNumberOfSheets(); i++) {
            HSSFSheet sheet = _wb.getSheetAt(i);
            this.rowSeq = 1;
            this.colSeq = 1;
            int sheetNo = i + 1;
            //page
            this.curSheet = createPageElement(sheetNo);
            this.curSheetName = sheet.getSheetName();

            curSheet.appendChild(createSheetTitleElement(sheet.getSheetName(), sheetNo));
            //table
            Element tableElement = createTableElement(sheet);

            List<SheetDrawingPosition> drawingPositions = new ArrayList<>();
            if (sheet.getDrawingPatriarch() != null) {
                setSheetDrawingPosition(sheet, sheet.getDrawingPatriarch().getChildren(), drawingPositions);
            }

//            for (SheetDrawingPosition drawingPosition : drawingPositions) {
//                System.out.println(drawingPosition.toString());
//            }
            int rowSize = checkBlankRow(sheet);
            if (rowSize < MAX_BLANK_ROW_SIZE) {
                rowSize = MAX_BLANK_ROW_SIZE;
            }
            int colCount = getColMaxCount(sheet);

            this.imageCount = 0;
            for (int j = 0; j < rowSize; j++) {
                HSSFRow row = (HSSFRow) sheet.getRow(j);
                if (row != null) {
                    processRow(tableElement, row, colCount, j, drawingPositions);
                }
            }

            setEmptyRowDrawingPosition(tableElement, rowSize, drawingPositions);
            curSheet.appendChild(tableElement);

            //텍스트박스 (주석 포함) 테이블 위에 div로 올리는 형태로?
            StringWriter writer = new StringWriter();
            DOMSource domSource = new DOMSource(curSheet);

            StreamResult result = new StreamResult(writer);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
            transformer.transform(domSource, result);

            this.sheetsHTML.add(writer.toString());

        }
    }

    /**
     *
     * @param tableElement
     * @param rowSize
     * @param drawingPositions
     */
    private void setEmptyRowDrawingPosition(Element tableElement, int rowSize, List<SheetDrawingPosition> drawingPositions) {
        try {
            for (SheetDrawingPosition drawingPosition : drawingPositions) {
                if (drawingPosition.getY1() > rowSize) { //row에 내용이 없고 위에 위치하는 경우 마지막 row의 위치에  
                    Element lastTR = (Element) tableElement.getChildNodes().item(tableElement.getChildNodes().getLength() - 1);

                    if (drawingPosition.getX1() > lastTR.getChildNodes().getLength()) { //merged case
                        Element lastTD = (Element) lastTR.getChildNodes().item(lastTR.getChildNodes().getLength() - 1);
                        lastTD.setAttribute("style", lastTD.getAttribute("style").concat("position:relative;"));

                        if (drawingPosition.getType().equalsIgnoreCase(TYPE_PICTURE)) {
                            Element imageDiv = createImageDivElement(drawingPosition, true);
                            imageDiv.appendChild(createImageElement(drawingPosition.getPictureData()));
                            lastTD.appendChild(imageDiv);
                        } else if (drawingPosition.getType().equalsIgnoreCase(TYPE_TEXTBOX)) {
                            lastTD.appendChild(drawingPosition.getElement());
                        }
                    } else {
                        Element lastTD = (Element) lastTR.getChildNodes().item(drawingPosition.getX1() - 1);
                        lastTD.setAttribute("style", lastTD.getAttribute("style").concat("position:relative;"));

                        if (drawingPosition.getType().equalsIgnoreCase(TYPE_PICTURE)) {
                            Element imageDiv = createImageDivElement(drawingPosition, false);
                            imageDiv.appendChild(createImageElement(drawingPosition.getPictureData()));
                            lastTD.appendChild(imageDiv);
                        } else if (drawingPosition.getType().equalsIgnoreCase(TYPE_TEXTBOX)) {
                            lastTD.appendChild(drawingPosition.getElement());
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, ExcelHTMLConverter.class.toGenericString(), "setEmptyRowDrawingPosition", e.getMessage());
        }
    }

    /**
     *
     * @param sheet
     * @return
     */
    private void setSheetDrawingPosition(HSSFSheet sheet, List<HSSFShape> shapes, List<SheetDrawingPosition> drawingPositions) {

        try {
            for (HSSFShape shape : shapes) {
                if (shape instanceof HSSFPicture) {
                    HSSFPicture picture = (HSSFPicture) shape;

                    HSSFPictureData pictureData = picture.getPictureData();
                    HSSFClientAnchor clientAnchor = picture.getClientAnchor();

                    SheetDrawingPosition picturePosition = new SheetDrawingPosition();
                    picturePosition.setType(TYPE_PICTURE);
                    picturePosition.setX1(clientAnchor.getCol1());
                    picturePosition.setX2(clientAnchor.getCol2());
                    picturePosition.setY1(clientAnchor.getRow1());
                    picturePosition.setY2(clientAnchor.getRow2());
                    picturePosition.setWidth(picture.getImageDimension().width);
                    picturePosition.setHeight(picture.getImageDimension().height);
                    picturePosition.setPictureData(pictureData);

                    drawingPositions.add(picturePosition);

                } else if (shape instanceof HSSFTextbox) {
                    HSSFTextbox textbox = (HSSFTextbox) shape;
                    HSSFClientAnchor clientAnchor = (HSSFClientAnchor) textbox.getAnchor();

                    SheetDrawingPosition textBoxPosition = new SheetDrawingPosition();
                    textBoxPosition.setType(TYPE_TEXTBOX);
                    textBoxPosition.setX1(clientAnchor.getCol1());
                    textBoxPosition.setX2(clientAnchor.getCol2());
                    textBoxPosition.setY1(clientAnchor.getRow1());
                    textBoxPosition.setY2(clientAnchor.getRow2());
                    textBoxPosition.setWidth(textbox.getOptRecord().getRecordSize());
                    textBoxPosition.setHeight((int) clientAnchor.getAnchorHeightInPoints(sheet));
                    textBoxPosition.setElement(createSimpleShapeTextBoxElement(textbox, textBoxPosition));
                    drawingPositions.add(textBoxPosition);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.writeLog(Log.WARN, ExcelHTMLConverter.class.toGenericString(), "setSheetDrawingPosition", e.getMessage());
        }
    }

    /**
     *
     * @param textbox
     * @param drawingPosition
     * @return
     * @throws Exception
     */
    private Element createSimpleShapeTextBoxElement(HSSFTextbox textBox, SheetDrawingPosition drawingPosition) throws Exception {
        Element textBoxElement = doc.createElement("div");

        textBoxElement.setAttribute("id", "textBox_" + (textBox.getShapeId()));
        textBoxElement.setAttribute("row", drawingPosition.getY1() + "-" + drawingPosition.getY2());
        textBoxElement.setAttribute("col", drawingPosition.getX1() + "-" + drawingPosition.getX2());

        //특정 td 하위로 div를 생성하므로 left, top = 0으로 set
        StringBuilder textBoxStyle = new StringBuilder();
        textBoxStyle.append("left:").append(0).append(UNIT).append(';');
        textBoxStyle.append("top:").append(0).append(UNIT).append(';'); //for scroll-x position
        textBoxStyle.append("position: absolute;");
        textBoxStyle.append("margin-top:").append(textBox.getMarginTop()).append(UNIT).append(';');
        textBoxStyle.append("margin-bottom:").append(textBox.getMarginBottom()).append(UNIT).append(';');
        textBoxStyle.append("margin-left:").append(textBox.getMarginLeft()).append(UNIT).append(';');
        textBoxStyle.append("margin-right:").append(textBox.getMarginRight()).append(UNIT).append(';');
        textBoxStyle.append("color:#").append(String.format("%06X", (0xFFFFFF & textBox.getFillColor()))).append(';');
        //border
        textBoxStyle.append("border-style:").append(textBox.getLineStyle()).append(';');
        textBoxStyle.append("border-width:").append(Units.toPoints((long) textBox.getLineWidth())).append(UNIT).append(';');
        textBoxStyle.append("border-color:#").append(String.format("%06X", (0xFFFFFF & textBox.getLineStyleColor()))).append(';');
        textBoxStyle.append("width:").append(drawingPosition.getWidth()).append(UNIT).append(';');
        textBoxStyle.append("height:").append(drawingPosition.getHeight()).append(UNIT).append(';');

        textBoxElement.setAttribute("style", textBoxStyle.toString());
        Text text = doc.createTextNode(textBox.getString().getString());
        textBoxElement.appendChild(text);

        return textBoxElement;
    }

    /**
     *
     * @param sheet
     * @return
     */
    private int getColMaxCount(HSSFSheet sheet) {
        int count = -1;
        //rows
        Iterator<Row> rows = sheet.iterator();
        while (rows.hasNext()) {
            Row row = rows.next();
            if (row instanceof HSSFRow) {
                short c = (short) (row.getLastCellNum());
                if (count < c) {
                    count = c;
                }
            }
        }
        return count;
    }

    /**
     *
     * @param sheet
     * @return
     */
    private int checkBlankRow(HSSFSheet sheet) {

        int rowCount = 0;
        int cellDataRowCount = 0;
        try {
            for (Object object : sheet) {
                HSSFRow row = (HSSFRow) object;
                rowCount++;
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    HSSFCell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    String cellContent = extractCellContent(cell);
                    if (!cellContent.isEmpty()) {
                        cellDataRowCount = rowCount;
                    }
                }
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, ExcelHTMLConverter.class.toGenericString(), "checkBlankRow", e.getMessage());
        }

        return cellDataRowCount;
    }

    /**
     *
     * @param drawingPosition
     * @param merged
     * @return
     * @throws Exception
     */
    private Element createImageDivElement(SheetDrawingPosition drawingPosition, boolean merged) throws Exception {

        Element el = doc.createElement("div");
        el.setAttribute("id", "pageImage_" + (imageCount));
        el.setAttribute("row", drawingPosition.getY1() + "-" + drawingPosition.getY2());
        el.setAttribute("col", drawingPosition.getX1() + "-" + drawingPosition.getX2());

        //특정 td 하위로 div를 생성하므로 left, top = 0으로 set
        StringBuilder pstyle = new StringBuilder();

        if (merged) {//cell이 merged 된 경우여서 right로 붙여 주어야 함. 마지막 td 하위로 붙으므로 
            pstyle.append("right:").append(0).append(UNIT).append(';');
        } 
        else {//특정 td 하위로 div를 생성하므로 left, top = 0으로 set
            pstyle.append("left:").append(0).append(UNIT).append(';');
        }

        pstyle.append("bottom:").append(0).append(UNIT).append(';'); //for scroll-x position
        pstyle.append("width:").append(drawingPosition.getWidth()).append(UNIT).append(';');
        pstyle.append("height:").append(drawingPosition.getHeight()).append(UNIT).append(';');
        pstyle.append("position: absolute;z-index:100;");

        el.setAttribute("style", pstyle.toString());

        imageCount++;

        return el;
    }

    /**
     *
     * @param sheetNo
     * @param pictureData
     * @return
     * @throws Exception
     */
    private Element createImageElement(PictureData pictureData) throws Exception {

        StringBuilder pstyle = new StringBuilder();
        pstyle.append("width:100%;");
        pstyle.append("object-fit:cover;");

        Element el = doc.createElement("img");
        el.setAttribute("style", pstyle.toString());

        String imgSrc = String.format("data:%s;base64,%s", pictureData.getMimeType(), Base64.getEncoder().encodeToString(pictureData.getData()));

        if (!imgSrc.isEmpty()) {
            el.setAttribute("src", imgSrc);
        } else {
            el.setAttribute("src", "");
        }
        return el;
    }

    /**
     *
     * @param table
     * @param row
     * @param colCount
     * @param rowIndex
     * @param picturePositions
     */
    private void processRow(Element table, HSSFRow row, int colCount, int rowIndex, List<SheetDrawingPosition> drawingPositions) {

        Element trElement = doc.createElement("tr");
        trElement.setAttribute("id", "row_" + (rowSeq++));
        this.colSeq = 1;

        if (row.isFormatted()) {
            //TODO build row style...
        }
        if (row.getHeight() > 0) {
            trElement.setAttribute("style", "height:".concat(String.valueOf(row.getHeightInPoints())).concat("pt;"));
        }

        for (int col = 0; col < colCount; col++) {
            HSSFCell cell = row.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            CellStyle cellStyle = cell.getCellStyle();
            if (!isContainClassStyle(cell, cellStyle)) {
                this.classStyles.add(getCellStyle(cell, cellStyle));
            }

            SheetDrawingPosition drawingPosition = getDrawingPositionWithRowCol((rowIndex + 1), (col + 1), drawingPositions);
            processCell(trElement, (HSSFCell) cell, col, rowIndex, drawingPosition);
        }
        table.appendChild(trElement);
    }

    /**
     * *
     *
     * @param row
     * @param col
     * @param drawingPositions
     * @return
     */
    private SheetDrawingPosition getDrawingPositionWithRowCol(int row, int col, List<SheetDrawingPosition> drawingPositions) {

        for (SheetDrawingPosition picturePosition : drawingPositions) {
            if (row == picturePosition.getY1() && col == picturePosition.getX1()) {
                return picturePosition;
            }
        }
        return null;
    }

    /**
     *
     * @param cell
     * @param cellStyle
     * @return
     */
    private boolean isContainClassStyle(Cell cell, CellStyle cellStyle) {

        for (ClassStyle classStyle : this.classStyles) {
            if (classStyle.getStyleName().equalsIgnoreCase(styleName(cell, cellStyle))) {
                return true;
            }
        }
        return false;
    }

    /**
     *
     * @param tr
     * @param cell
     * @param colIndex
     * @param rowIndex
     * @param drawingPosition
     */
    private void processCell(Element tr, HSSFCell cell, int colIndex, int rowIndex, SheetDrawingPosition drawingPosition) {

        try {
            int cols = 1;
            int rows = 1;

            int num = cell.getSheet().getNumMergedRegions();
            for (int i = 0; i < num; i++) {

                CellRangeAddress c = cell.getSheet().getMergedRegion(i);
                int x0 = c.getFirstColumn();
                int x1 = c.getLastColumn();
                int y0 = c.getFirstRow();
                int y1 = c.getLastRow();
                if (x0 == colIndex && y0 == rowIndex) {
                    cols = c.getLastColumn() - c.getFirstColumn() + 1;
                    rows = c.getLastRow() - c.getFirstRow() + 1;
                } else if ((x0 <= colIndex) && (colIndex <= x1) && (y0 <= rowIndex) && (rowIndex <= y1)) {
                    if (drawingPosition != null && tr.getChildNodes().getLength() > 0) {
                        Element lastTD = (Element) tr.getChildNodes().item(tr.getChildNodes().getLength() - 1);
                        lastTD.setAttribute("style", lastTD.getAttribute("style").concat("position:relative;"));
                        if (drawingPosition.getType().equalsIgnoreCase(TYPE_PICTURE)) {
                            Element imageDiv = createImageDivElement(drawingPosition, true);
                            imageDiv.appendChild(createImageElement(drawingPosition.getPictureData()));
                            lastTD.appendChild(imageDiv);
                        } else if (drawingPosition.getType().equalsIgnoreCase(TYPE_TEXTBOX)) {
                            lastTD.appendChild(drawingPosition.getElement());
                        }
                    }
                    return;
                }
            }

            Element td = createTableCellElement(cell, cols, rows);

            if (drawingPosition != null) {
                td.setAttribute("style", td.getAttribute("style").concat("position:relative;"));
                if (drawingPosition.getType().equalsIgnoreCase(TYPE_PICTURE)) {
                    Element imageDiv = createImageDivElement(drawingPosition, false);
                    imageDiv.appendChild(createImageElement(drawingPosition.getPictureData()));
                    td.appendChild(imageDiv);
                } else if (drawingPosition.getType().equalsIgnoreCase(TYPE_TEXTBOX)) {
                    td.appendChild(drawingPosition.getElement());
                }
            }

            tr.appendChild(td);
        } catch (Exception e) {
            Log.writeLog(Log.WARN, ExcelHTMLConverter.class.toGenericString(), "processCell", e.getMessage());
        }
    }

    /**
     *
     * @param cell
     * @return
     * @throws Exception
     */
    private Element createTableCellElement(HSSFCell cell, int cols, int rows) throws Exception {

        Element el = doc.createElement("td");
        el.setAttribute("id", "col_" + (colSeq++));
        CellStyle cellStyle = cell.getCellStyle();

        if (cols > 1) {
            el.setAttribute("colspan", "" + cols);
        }

        if (rows > 1) {
            el.setAttribute("rowspan", "" + rows);
        }
        el.setAttribute("class", styleName(cell, cellStyle));

        String cellContent = extractCellContent(cell);
        if (!cellContent.isEmpty()) {
            el.setAttribute("style", String.format("width:%dpx;", widthToPixels((cellContent.length() + 1) * 256.0)));
        } else {
            el.setAttribute("style", String.format("width:%dpx;height:%dpx;", widthToPixels(1 * 256.0), widthToPixels(2 * 256.0)));
        }

        el.appendChild(createTextElement(cellContent));

        return el;

    }

    /**
     *
     * @param cell
     * @return
     * @throws Exception
     */
    private String extractCellContent(HSSFCell cell) throws Exception {

        String text = "";
        switch (cell.getCellType()) {
            case STRING:
                text = extractStringCell(cell);
                break;
            case NUMERIC:
                text = _formatter.formatCellValue(cell);
                break;
            case BOOLEAN:
                text = Boolean.toString(cell.getBooleanCellValue());
                break;
            case ERROR:
                text = ErrorEval.getText(cell.getErrorCellValue());
                break;
            case FORMULA:
                switch (cell.getCachedFormulaResultType()) {
                    case STRING:
                        text = extractStringCell(cell);
                        break;
                    case NUMERIC:
                        text = extractFormulaNumericCell(cell);
                        break;
                    case BOOLEAN:
                        text = Boolean.toString(cell.getBooleanCellValue());
                        break;
                    case ERROR:
                        text = ErrorEval.getText(cell.getErrorCellValue());
                        break;
                    case BLANK:
                    case _NONE:
                        break;
                    default:
                        Log.writeLog(Log.ERROR, ExcelHTMLConverter.class.toGenericString(), "extractCellContent",
                                String.format("Unexpected cell cached formula (%s) in %s.", cell.getCachedFormulaResultType(), this.curSheetName));

                }
                break;
            case BLANK:
            case _NONE:
                break;
            default:
                throw new RuntimeException(String.format("Unexpected cell type (%s) in %s", cell.getCellType(), cell.getSheet().getSheetName()));
        }
        return text;
    }

    /**
     *
     * @param cell
     * @return
     * @throws Exception
     */
    private String extractStringCell(Cell cell) throws Exception {
        String cellContent = cell.getRichStringCellValue().getString();
        CommonUtil.checkMaxTextSize(cellContent);
        return cellContent;
    }

    /**
     *
     * @param cell
     * @return
     * @throws Exception
     */
    private String extractFormulaNumericCell(Cell cell) throws Exception {
        String cellContent = _formatter.formatRawCellContents(cell.getNumericCellValue(), cell.getCellStyle().getDataFormat(), cell.getCellStyle().getDataFormatString());
        CommonUtil.checkMaxTextSize(cellContent);
        return cellContent;
    }

    /**
     *
     * @param sheetName
     * @param sheetNo
     * @return
     */
    private Element createSheetTitleElement(String sheetName, int sheetNo) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "pageTitle_" + (sheetNo));
        el.setAttribute("class", "title");
        el.setAttribute("style", "transform: rotateX(180deg);");
        el.appendChild(createTextElement(sheetName));
        return el;
    }

    /**
     *
     * @param sheet
     */
    private Element createTableElement(HSSFSheet sheet) {
        Map<Integer, Integer> widths = computeWidths(sheet);
        int tableWidth = widths.get(IDX_TABLE_WIDTH);

        Element el = doc.createElement("table");
        el.setAttribute("style", String.format("width:%dpx;transform: rotateX(180deg);", tableWidth));

        return el;
    }

    /**
     *
     * @param data
     * @return
     */
    private Text createTextElement(String data) {
        Text text = doc.createTextNode(data);
        return text;
    }

    /**
     *
     * @param sheetNo
     * @return
     */
    private Element createPageElement(int sheetNo) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (sheetNo));
        el.setAttribute("style", "width:90%;overflow: auto;transform: rotateX(180deg);");
        el.setAttribute("class", "page");

        return el;
    }

    /**
     *
     * @param style
     * @return
     */
    private ClassStyle getCellStyle(Cell cell, CellStyle style) {

        ClassStyle classStyle = new ClassStyle();
        classStyle.setStyleName(styleName(cell, style));

        StringBuilder sb = new StringBuilder();
        //align
        sb.append(styleOut("text-align", style.getAlignment(), HALIGN));
        sb.append(styleOut("vertical-align", style.getVerticalAlignment(), VALIGN));
        //font
        sb.append(fontStyle(style));
        //border
        sb.append(styleOut("border-left", style.getBorderLeft(), BORDER));
        sb.append(styleOut("border-right", style.getBorderRight(), BORDER));
        sb.append(styleOut("border-top", style.getBorderTop(), BORDER));
        sb.append(styleOut("border-bottom", style.getBorderBottom(), BORDER));
        //color 
        HSSFCellStyle cellStyle = (HSSFCellStyle) style;
        sb.append(styleColor("background-color", cellStyle.getFillForegroundColor()));
        sb.append(styleColor("color", cellStyle.getFont(_wb).getColor()));
        sb.append(styleColor("border-left-color", cellStyle.getLeftBorderColor()));
        sb.append(styleColor("border-right-color", cellStyle.getRightBorderColor()));
        sb.append(styleColor("border-top-color", cellStyle.getTopBorderColor()));
        sb.append(styleColor("border-bottom-color", cellStyle.getBottomBorderColor()));

        classStyle.setResource(sb.toString());
        return classStyle;
    }

    /**
     *
     * @param style
     * @return
     */
    private String styleName(Cell cell, CellStyle style) {
        if (style == null) {
            Log.writeLog(Log.WARN, ExcelHTMLConverter.class.toGenericString(), "styleName",
                    String.format("null CellStyle row : %s, column : %s", cell.getRowIndex(), cell.getColumnIndex()));

            return String.format("%s_style_%05d", this.classStylePrefix, _wb.getCellStyleAt(0).getIndex());
        }
        return String.format("%s_style_%05d", this.classStylePrefix, style.getIndex());
    }

    /**
     *
     * @param <K>
     * @param attr
     * @param key
     * @param mapping
     */
    private <K> String styleOut(String attr, K key, Map<K, String> mapping) {
        String value = mapping.get(key);
        if (value != null) {
            return String.format("  %s: %s;%s", attr, value, LINE_SEPARATOR.toString());
        } else {
            return "";
        }
    }

    /**
     *
     * @param style
     * @return
     */
    private String fontStyle(CellStyle style) {

        StringBuilder sb = new StringBuilder();
        Font font = _wb.getFontAt(style.getFontIndex());

        if (font.getBold()) {
            sb.append(String.format("  font-weight: bold;", LINE_SEPARATOR.toString()));
        }

        if (font.getItalic()) {
            sb.append(String.format("  font-style: italic;", LINE_SEPARATOR.toString()));
        }

        if (font.getFontHeightInPoints() == 9) {
            sb.append(String.format("  font-size: %dpt;", 10));
        } else {
            sb.append(String.format("  font-size: %dpt;", font.getFontHeightInPoints()));
        }

        return sb.toString();
    }

    /**
     *
     * @param attr
     * @param index
     * @return
     */
    private String styleColor(String attr, short index) {
        HSSFColor color = _colors.getColor(index);
        if (index == HSSF_AUTO.getIndex() || color == null) {
            return "";
        } else {
            short[] rgb = color.getTriplet();
            return String.format("  %s: #%02x%02x%02x;", attr, rgb[0], rgb[1], rgb[2]);
        }
    }

    /**
     * computes the column widths, defined by the sheet.
     *
     * @param sheet The sheet for which to compute widths
     * @return Map with key: column index; value: column width in pixels
     * <br>special keys:
     * <br>{@link #IDX_HEADER_COL_WIDTH} - width of the header column
     * <br>{@link #IDX_TABLE_WIDTH} - width of the entire table
     */
    private Map<Integer, Integer> computeWidths(Sheet sheet) {
        Map<Integer, Integer> ret = new TreeMap<>();
        int tableWidth = 0;

        ensureColumnBounds(sheet);

        // compute width of the header column
        int lastRowNum = sheet.getLastRowNum();
        int headerCharCount = String.valueOf(lastRowNum).length();
        int headerColWidth = widthToPixels((headerCharCount + 1) * 256.0);
        ret.put(IDX_HEADER_COL_WIDTH, headerColWidth);
        tableWidth += headerColWidth;

        for (int i = firstColumn; i < endColumn; i++) {
            int colWidth = widthToPixels(sheet.getColumnWidth(i));
            ret.put(i, colWidth);
            tableWidth += colWidth;
        }

        ret.put(IDX_TABLE_WIDTH, tableWidth);
        return ret;
    }

    /**
     * Probably platform-specific, but appears to be a close approximation on
     * some systems
     *
     * @param widthUnits POI's native width unit (twips)
     * @return the approximate number of pixels for a typical display
     */
    protected int widthToPixels(final double widthUnits) {
        return Math.toIntExact(Math.round(widthUnits * 9 / 256));
    }

    /**
     *
     * @param sheet
     */
    private void ensureColumnBounds(Sheet sheet) {
        if (gotBounds) {
            return;
        }

        Iterator<Row> iter = sheet.rowIterator();
        firstColumn = (iter.hasNext() ? Integer.MAX_VALUE : 0);
        endColumn = 0;
        while (iter.hasNext()) {
            Row row = iter.next();
            short firstCell = row.getFirstCellNum();
            if (firstCell >= 0) {
                firstColumn = Math.min(firstColumn, firstCell);
                endColumn = Math.max(endColumn, row.getLastCellNum());
            }
        }
        gotBounds = true;
    }
}
