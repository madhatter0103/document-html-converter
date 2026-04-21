/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.converter;

import madhatter.document.html.converver.pdf.model.PDFTextPosition;
import madhatter.document.html.converver.pdf.model.PDFTextMetrics;
import madhatter.document.html.converver.pdf.model.PDFPathDrawer;
import madhatter.document.html.converver.pdf.model.PDFFontTable;
import madhatter.document.html.converver.pdf.model.PDFFontStyle;
import madhatter.document.html.converver.pdf.model.PDFBoxStyle;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.pdf.model.LineHorizontalComparator;
import madhatter.document.html.converver.pdf.model.PDFFontTable.Entry;
import madhatter.document.html.converver.util.ImageUtil;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.StringWriter;
import java.text.Bidi;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingColor;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingColorN;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingColorSpace;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingDeviceCMYKColor;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingDeviceGrayColor;
import org.apache.pdfbox.contentstream.operator.color.SetNonStrokingDeviceRGBColor;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingColor;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingColorN;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingColorSpace;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingDeviceCMYKColor;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingDeviceGrayColor;
import org.apache.pdfbox.contentstream.operator.color.SetStrokingDeviceRGBColor;
import org.apache.pdfbox.contentstream.operator.state.SetFlatness;
import org.apache.pdfbox.contentstream.operator.state.SetLineCapStyle;
import org.apache.pdfbox.contentstream.operator.state.SetLineDashPattern;
import org.apache.pdfbox.contentstream.operator.state.SetLineJoinStyle;
import org.apache.pdfbox.contentstream.operator.state.SetLineMiterLimit;
import org.apache.pdfbox.contentstream.operator.state.SetLineWidth;
import org.apache.pdfbox.contentstream.operator.state.SetRenderingIntent;
import org.apache.pdfbox.contentstream.operator.text.SetFontAndSize;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSNumber;
import org.apache.pdfbox.cos.COSString;
import org.apache.pdfbox.pdmodel.PDPage;

import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDCIDFont;
import org.apache.pdfbox.pdmodel.font.PDCIDFontType2;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDTrueTypeFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1CFont;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL_CLIP;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL_STROKE;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL_STROKE_CLIP;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.STROKE;
import static org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.STROKE_CLIP;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.apache.pdfbox.text.TextPositionComparator;
import org.apache.pdfbox.util.IterativeMergeSort;
import org.apache.pdfbox.util.Matrix;
import org.fit.pdfdom.HtmlDivLine;
import org.fit.pdfdom.PDFDomTreeConfig;
import org.fit.pdfdom.PathSegment;
import org.fit.pdfdom.TextMetrics;
import org.fit.pdfdom.resource.IgnoreResourceHandler;
import org.fit.pdfdom.resource.ImageResource;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class PDFHTMLExtractor extends PDFTextStripper {

    public static final String UNIT = "pt";
    protected static String[] cssFontFamily = {"Times New Roman", "Times", "Garamond", "Helvetica", "Arial Narrow", "Arial", "Verdana", "Courier New", "MS Sans Serif"};
    protected static String[] pdFontType = {"normal", "roman", "bold", "italic", "bolditalic"};
    protected static String[] cssFontWeight = {"normal", "normal", "bold", "normal", "bold"};
    protected static String[] cssFontStyle = {"normal", "normal", "normal", "italic", "italic"};

    protected boolean disableGraphics = false;
    protected boolean disableImages = false;
    protected boolean disableImageData = false;

    protected PDFFontTable fontTable;
    protected float cur_x;
    protected float cur_y;
    protected float path_x;

    protected float path_y;
    protected float path_start_x;
    protected float path_start_y;

    protected TextPosition lastText = null;
    protected TextPosition lastDia = null;
    protected StringBuilder textLine;
    protected PDFTextMetrics textMetrics;
    protected Vector<PathSegment> graphicsPath;
    protected PDFBoxStyle style;
    protected PDFBoxStyle curstyle;

    protected PDFDomTreeConfig config;

    protected Document doc;
    protected Element curpage;

    private int textcnt = 1;
    private List<PDFFontStyle> fontStyles;
    private List<PDFTextPosition> pdfTextPositions;

    private String pageHTML = null;

    private static final float END_OF_LAST_TEXT_X_RESET_VALUE = -1;
    private static final float MAX_Y_FOR_LINE_RESET_VALUE = -Float.MAX_VALUE;
    private static final float EXPECTED_START_OF_NEXT_WORD_X_RESET_VALUE = -Float.MAX_VALUE;
    private static final float MAX_HEIGHT_FOR_LINE_RESET_VALUE = -1;
    private static final float MIN_Y_TOP_FOR_LINE_RESET_VALUE = Float.MAX_VALUE;
    private static final float LAST_WORD_SPACING_RESET_VALUE = -1;

    private static final Map<Character, Character> MIRRORING_CHAR_MAP = new HashMap<>();

    /**
     *
     * @throws IOException
     */
    public PDFHTMLExtractor() throws IOException {

        super();
        addOperator(new SetStrokingColorSpace());
        addOperator(new SetNonStrokingColorSpace());
        addOperator(new SetLineDashPattern());
        addOperator(new SetStrokingDeviceGrayColor());
        addOperator(new SetNonStrokingDeviceGrayColor());
        addOperator(new SetFlatness());
        addOperator(new SetLineJoinStyle());
        addOperator(new SetLineCapStyle());
        addOperator(new SetStrokingDeviceCMYKColor());
        addOperator(new SetNonStrokingDeviceCMYKColor());
        addOperator(new SetLineMiterLimit());
        addOperator(new SetStrokingDeviceRGBColor());
        addOperator(new SetNonStrokingDeviceRGBColor());
        addOperator(new SetRenderingIntent());
        addOperator(new SetStrokingColor());
        addOperator(new SetNonStrokingColor());
        addOperator(new SetStrokingColorN());
        addOperator(new SetNonStrokingColorN());
        addOperator(new SetFontAndSize());
        addOperator(new SetLineWidth());

        this.fontStyles = new ArrayList<PDFFontStyle>();
        init();

    }

    /**
     *
     * @throws IOException
     * @throws ParserConfigurationException
     */
    public void resetEngine() throws IOException, ParserConfigurationException {
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);
        this.curpage = null;
        this.pageHTML = null;
        this.pdfTextPositions = new ArrayList<PDFTextPosition>();
    }

    /**
     *
     */
    private void init() {
        this.config = PDFDomTreeConfig.createDefaultConfig();
        this.style = new PDFBoxStyle(UNIT);
        this.textLine = new StringBuilder();
        this.textMetrics = null;
        this.graphicsPath = new Vector<PathSegment>();
        this.fontTable = new PDFFontTable();
    }

    /**
     *
     * @param operator
     * @param operands
     * @throws IOException
     */
    @Override
    protected void processOperator(Operator operator, List<COSBase> operands)
            throws IOException {

        if (this.curpage == null) {
            this.curpage = createPageElement();
        }

        String operation = operator.getName();
        //word spacing
        if (operation.equals("Tw")) {
            style.setWordSpacing(getLength(operands.get(0)));
        } //letter spacing
        else if (operation.equals("Tc")) {
            style.setLetterSpacing(getLength(operands.get(0)));
        } //graphics
        else if (operation.equals("m")) //move
        {
            if (!disableGraphics) {
                if (operands.size() == 2) {
                    float[] pos = transformPosition(getLength(operands.get(0)), getLength(operands.get(1)));
                    path_x = pos[0];
                    path_y = pos[1];
                    path_start_x = pos[0];
                    path_start_y = pos[1];
                }
            }
        } else if (operation.equals("l")) //line
        {
            if (!disableGraphics) {
                if (operands.size() == 2) {
                    float[] pos = transformPosition(getLength(operands.get(0)), getLength(operands.get(1)));
                    graphicsPath.add(new PathSegment(path_x, path_y, pos[0], pos[1]));
                    path_x = pos[0];
                    path_y = pos[1];
                }
            }
        } else if (operation.equals("h")) //end subpath
        {
            if (!disableGraphics) {
                graphicsPath.add(new PathSegment(path_x, path_y, path_start_x, path_start_y));
            }
        } //rectangle
        else if (operation.equals("re")) {
            if (!disableGraphics) {
                if (operands.size() == 4) {
                    float x = getLength(operands.get(0));
                    float y = getLength(operands.get(1));
                    float width = getLength(operands.get(2));
                    float height = getLength(operands.get(3));

                    float[] p1 = transformPosition(x, y);
                    float[] p2 = transformPosition(x + width, y + height);

                    graphicsPath.add(new PathSegment(p1[0], p1[1], p2[0], p1[1]));
                    graphicsPath.add(new PathSegment(p2[0], p1[1], p2[0], p2[1]));
                    graphicsPath.add(new PathSegment(p2[0], p2[1], p1[0], p2[1]));
                    graphicsPath.add(new PathSegment(p1[0], p2[1], p1[0], p1[1]));
                }
            }
        } //fill
        else if (operation.equals("f") || operation.equals("F") || operation.equals("f*")) {
            renderPath(graphicsPath, false, true);
            graphicsPath.removeAllElements();
        } //stroke
        else if (operation.equals("S")) {
            renderPath(graphicsPath, true, false);
            graphicsPath.removeAllElements();
        } else if (operation.equals("s")) {
            graphicsPath.add(new PathSegment(path_x, path_y, path_start_x, path_start_y));
            renderPath(graphicsPath, true, false);
            graphicsPath.removeAllElements();
        } //stroke and fill
        else if (operation.equals("B") || operation.equals("B*")) {
            renderPath(graphicsPath, true, true);
            graphicsPath.removeAllElements();
        } else if (operation.equals("b") || operation.equals("b*")) {
            graphicsPath.add(new PathSegment(path_x, path_y, path_start_x, path_start_y));
            renderPath(graphicsPath, true, true);
            graphicsPath.removeAllElements();
        } //cancel path
        else if (operation.equals("n")) {
            graphicsPath.removeAllElements();
        } //invoke named object - images
        else if (operation.equals("Do")) {
            if (!disableImages) {
                processImageOperation(operands);
            }
        }
        super.processOperator(operator, operands);
    }

    /**
     *
     * @param page
     * @throws IOException
     */
    @Override
    public void processPage(PDPage page) throws IOException {

        updateFontTable(page);
        super.processPage(page);
    }

    /**
     *
     * @param text
     */
    @Override
    protected void processTextPosition(TextPosition text) {

        super.processTextPosition(text);

        PDFTextPosition pdfTextPosition = new PDFTextPosition();
        pdfTextPosition.setTextPosition(text);
        pdfTextPosition.setMode(getGraphicsState().getTextState().getRenderingMode());
        pdfTextPosition.setFillColor(colorString(getGraphicsState().getNonStrokingColor()));
        pdfTextPosition.setStrokeColor(colorString(getGraphicsState().getStrokingColor()));
        this.pdfTextPositions.add(pdfTextPosition);
    }

    /**
     *
     * @throws IOException
     */
    @Override
    protected void writePage() throws IOException {

        try {
            float maxYForLine = MAX_Y_FOR_LINE_RESET_VALUE;
            float minYTopForLine = MIN_Y_TOP_FOR_LINE_RESET_VALUE;
            float endOfLastTextX = END_OF_LAST_TEXT_X_RESET_VALUE;
            float lastWordSpacing = LAST_WORD_SPACING_RESET_VALUE;
            float maxHeightForLine = MAX_HEIGHT_FOR_LINE_RESET_VALUE;
            PositionWrapper lastPosition = null;
            PositionWrapper lastLineStartPosition = null;

            boolean startOfPage = true;
            boolean startOfArticle;
            if (!charactersByArticle.isEmpty()) {
                writePageStart();
            }

            for (List<TextPosition> textList : charactersByArticle) {
                if (getSortByPosition()) {
                    TextPositionComparator comparator = new TextPositionComparator();
                    try {
                        textList.sort(comparator);
                    } catch (IllegalArgumentException e) {
                        IterativeMergeSort.sort(textList, comparator);
                    }
                    //removeContainedSpaces(textList);
                }

                startArticle();
                startOfArticle = true;
                List<LineItem> line = new ArrayList<>();

                Iterator<TextPosition> textIter = textList.iterator();
                float previousAveCharWidth = -1;
                while (textIter.hasNext()) {
                    TextPosition position = textIter.next();
                    PositionWrapper current = new PositionWrapper(position);
                    String characterValue = position.getUnicode();

                    // 공백처리에 관한 옵션이라서 주석처리 
//                    if (" ".equals(characterValue) && getIgnoreContentStreamSpaceGlyphs()) {
//                        continue;
//                    } 
                    if (lastPosition != null
                            && (position.getFont() != lastPosition.getTextPosition().getFont()
                            || Float.compare(position.getFontSize(), lastPosition.getTextPosition().getFontSize()) != 0)) {
                        previousAveCharWidth = -1;
                    }

                    float positionX;
                    float positionY;
                    float positionWidth;
                    float positionHeight;

                    // If we are sorting, then we need to use the text direction
                    // adjusted coordinates, because they were used in the sorting.
                    if (getSortByPosition()) {
                        positionX = position.getXDirAdj();
                        positionY = position.getYDirAdj();
                        positionWidth = position.getWidthDirAdj();
                        positionHeight = position.getHeightDir();
                    } else {
                        positionX = position.getX();
                        positionY = position.getY();
                        positionWidth = position.getWidth();
                        positionHeight = position.getHeight();
                    }

                    // The current amount of characters in a word
                    int wordCharCount = position.getIndividualWidths().length;

                    // Estimate the expected width of the space based on the
                    // space character with some margin.
                    float wordSpacing = position.getWidthOfSpace();
                    float deltaSpace;
                    if (Float.compare(wordSpacing, 0) == 0 || Float.isNaN(wordSpacing)) {
                        deltaSpace = Float.MAX_VALUE;
                    } else {
                        if (lastWordSpacing < 0) {
                            deltaSpace = wordSpacing * getSpacingTolerance();
                        } else {
                            deltaSpace = (wordSpacing + lastWordSpacing) / 2f * getSpacingTolerance();
                        }
                    }

                    // Estimate the expected width of the space based on the average character width
                    // with some margin. This calculation does not make a true average (average of
                    // averages) but we found that it gave the best results after numerous experiments.
                    // Based on experiments we also found that .3 worked well.
                    float averageCharWidth;
                    if (previousAveCharWidth < 0) {
                        averageCharWidth = positionWidth / wordCharCount;
                    } else {
                        averageCharWidth = (previousAveCharWidth + positionWidth / wordCharCount) / 2f;
                    }
                    float deltaCharWidth = averageCharWidth * getAverageCharTolerance();

                    // Compares the values obtained by the average method and the wordSpacing method
                    // and picks the smaller number.
                    float expectedStartOfNextWordX = EXPECTED_START_OF_NEXT_WORD_X_RESET_VALUE;
                    if (Float.compare(endOfLastTextX, END_OF_LAST_TEXT_X_RESET_VALUE) != 0) {
                        expectedStartOfNextWordX = endOfLastTextX + Math.min(deltaSpace, deltaCharWidth);
                    }

                    if (lastPosition != null) {
                        if (startOfArticle) {
                            lastPosition.setArticleStart();
                            startOfArticle = false;
                        }
                        // RDD - Here we determine whether this text object is on the current
                        // line. We use the lastBaselineFontSize to handle the superscript
                        // case, and the size of the current font to handle the subscript case.
                        // Text must overlap with the last rendered baseline text by at least
                        // a small amount in order to be considered as being on the same line.

                        // XXX BC: In theory, this check should really check if the next char is in
                        // full range seen in this line. This is what I tried to do with minYTopForLine,
                        // but this caused a lot of regression test failures. So, I'm leaving it be for
                        // now
                        if (!overlap(positionY, positionHeight, maxYForLine, maxHeightForLine)) {
                            writeLine(normalize(line));
                            line.clear();
                            lastLineStartPosition = handleLineSeparation(current, lastPosition,
                                    lastLineStartPosition, maxHeightForLine);
                            expectedStartOfNextWordX = EXPECTED_START_OF_NEXT_WORD_X_RESET_VALUE;
                            maxYForLine = MAX_Y_FOR_LINE_RESET_VALUE;
                            maxHeightForLine = MAX_HEIGHT_FOR_LINE_RESET_VALUE;
                            minYTopForLine = MIN_Y_TOP_FOR_LINE_RESET_VALUE;
                        }
                        // test if our TextPosition starts after a new word would be expected to start
                        if (Float.compare(expectedStartOfNextWordX, EXPECTED_START_OF_NEXT_WORD_X_RESET_VALUE) != 0
                                && expectedStartOfNextWordX < positionX
                                // only bother adding a word separator if the last character was not a word separator
                                && (getWordSeparator().isEmpty()
                                || //
                                (lastPosition.getTextPosition().getUnicode() != null
                                && !lastPosition.getTextPosition().getUnicode()
                                        .endsWith(getWordSeparator())))) {
                            //handle force space for collectio sort
                            line.add(new LineItem(lastPosition.getTextPosition(), true));
                        }
                        // if there is at least the equivalent of one space
                        // between the last character and the current one,
                        // reset the max line height as the font size may have completely changed.
                        if (Math.abs(position.getX()
                                - lastPosition.getTextPosition().getX()) > (wordSpacing + deltaSpace)) {
                            maxYForLine = MAX_Y_FOR_LINE_RESET_VALUE;
                            maxHeightForLine = MAX_HEIGHT_FOR_LINE_RESET_VALUE;
                            minYTopForLine = MIN_Y_TOP_FOR_LINE_RESET_VALUE;
                        }
                    }
                    if (positionY >= maxYForLine) {
                        maxYForLine = positionY;
                    }
                    // RDD - endX is what PDF considers to be the x coordinate of the
                    // end position of the text. We use it in computing our metrics below.
                    endOfLastTextX = positionX + positionWidth;

                    // add it to the list
                    if (characterValue != null) {
                        if (startOfPage && lastPosition == null) {
                            writeParagraphStart();// not sure this is correct for RTL?
                        }
                        line.add(new LineItem(position));
                    }
                    maxHeightForLine = Math.max(maxHeightForLine, positionHeight);
                    minYTopForLine = Math.min(minYTopForLine, positionY - positionHeight);
                    lastPosition = current;
                    if (startOfPage) {
                        lastPosition.setParagraphStart();
                        lastPosition.setLineStart();
                        lastLineStartPosition = lastPosition;
                        startOfPage = false;
                    }
                    lastWordSpacing = wordSpacing;
                    previousAveCharWidth = averageCharWidth;
                }
                // print the final line
                if (!line.isEmpty()) {
                    writeLine(normalize(line));
                    writeParagraphEnd();
                }
                endArticle();
            }
            writePageEnd();

            StringWriter writer = new StringWriter();
            DOMSource domSource = new DOMSource(curpage);

            StreamResult result = new StreamResult(writer);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
            transformer.transform(domSource, result);
            this.pageHTML = writer.toString();

        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error: cannot initialize the DOM serializer", e);
        }

        //super.writePage();
    }

    /**
     *
     * @param data
     * @param metrics
     */
    protected void renderText(String data, TextMetrics metrics) {
        curpage.appendChild(createTextElement(data, metrics.getWidth()));
    }

    /**
     *
     * @param path
     * @param stroke
     * @param fill
     * @throws IOException
     */
    protected void renderPath(List<PathSegment> path, boolean stroke, boolean fill) throws IOException {
        float[] rect = toRectangle(path);
        if (rect != null) {
            curpage.appendChild(createRectangleElement(rect[0], rect[1], rect[2] - rect[0], rect[3] - rect[1], stroke, fill));
        } else if (stroke) {
            for (PathSegment segm : path) {
                curpage.appendChild(createLineElement(segm.getX1(), segm.getY1(), segm.getX2(), segm.getY2()));
            }
        } else {
            Element pathImage = createPathImage(path);
            if (pathImage != null) {
                curpage.appendChild(pathImage);
            }
        }
    }

    /**
     *
     * @param x
     * @param y
     * @param width
     * @param height
     * @param resource
     * @throws IOException
     */
    protected void renderImage(float x, float y, float width, float height, ImageResource resource) throws IOException {
        curpage.appendChild(createImageElement(x, y, width, height, resource));
    }

    /**
     *
     * @return
     */
    protected Element createPageElement() {
        String pstyle = "";
        PDRectangle layout = getCurrentMediaBox();
        if (layout != null) {
            float w = layout.getWidth();
            float h = layout.getHeight();
            final int rot = getCurrentPage().getRotation();
            if (rot == 90 || rot == 270) {
                float x = w;
                w = h;
                h = x;
            }

            pstyle = "width:" + w + UNIT + ";" + "height:" + h + UNIT + ";";
            pstyle += "overflow:hidden;";
        } else {
            Log.writeLog(Log.WARN, "createPageElement", "document-catcher", "No media box found");
        }

        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (getCurrentPageNo()));
        el.setAttribute("class", "page");
        el.setAttribute("style", pstyle);
        return el;
    }

    /**
     * 
     * @param space
     * @return 
     */
    protected Element createTextElement(float space) {
        Element el = doc.createElement("span");
        el.setAttribute("id", "r_" + (textcnt++));
        //el.setAttribute("class", "p");
        StringBuilder style = new StringBuilder();
        style.append(curstyle.toString());
        style.append("vertical-align: super;");
        
        if(space > 0.0f) {
            style.append("padding-left:").append(space).append(UNIT).append(";");
        }
        //style += "width:" + width + UNIT + ";";
        el.setAttribute("style", style.toString());
        return el;
    }

    /**
     * 
     * @return 
     */
    protected Element createTextElement(PDFTextMetrics textMetric) {
        Element el = doc.createElement("div");
        el.setAttribute("class", "p");
        StringBuilder style = new StringBuilder();
        style.append("top:").append(textMetric.getTop()).append(UNIT).append(";");
        style.append("left:").append(textMetric.getX()).append(UNIT).append(";");
        style.append("position:absolute;");
        style.append("z-index:1;");
        el.setAttribute("style", style.toString());
        
        return el;
    }
    
    /**
     * 
     * @param data
     * @param space
     * @return 
     */
    protected Element createTextElement(String data, float space) {
        Element el = createTextElement(space);
        Text text = doc.createTextNode(data);
        el.appendChild(text);
        return el;
    }

    /**
     *
     * @param line
     * @return
     * @throws IOException
     */
    protected void createTextElement(List<WordWithTextPositions> line) throws IOException {

        Element lineElement = null;
        if(!line.isEmpty() && !line.get(0).getTextPositions().isEmpty()) {
            PDFTextMetrics textMetric = new PDFTextMetrics(line.get(0).getTextPositions().get(0), getCurrentPage());
            lineElement = createTextElement(textMetric);
            curpage.appendChild(lineElement);
        } else {
            return;
        }
        float prevTextMetricsEnd = 0.0f;
        float space = 0.0f;
        //word
        for (int i = 0; i < line.size(); i++) {
            WordWithTextPositions word = line.get(i);
            StringBuilder sb = new StringBuilder();
            textMetrics = null;
            curstyle = null;
            for (int j = 0; j < word.getTextPositions().size(); j++) {
                TextPosition text = word.getTextPositions().get(j);
                
                //영문대소(1, 2), 한글(5), 숫자(9), 괄호등 특수문자(20 uppper), 공백(12),    
                updateStyle(style, text);
                if (curstyle == null) {
                    curstyle = new PDFBoxStyle(style);
                }

                //새로운 스타일
                if (!style.equals(curstyle)) {

                    curstyle.setLeft(textMetrics.getX());
                    curstyle.setTop(textMetrics.getTop());
                    curstyle.setLineHeight(textMetrics.getHeight());
                    
                    if(lineElement.getChildNodes().getLength() > 0) {
                        space = textMetrics.getX() - prevTextMetricsEnd;
                    }
                    Element wordElement = createTextElement(sb.toString(), space);
                    lineElement.appendChild(wordElement);
                    
                    prevTextMetricsEnd = textMetrics.getX() + textMetrics.getWidth();

                    curstyle = new PDFBoxStyle(style);
                    textMetrics = null;
                    sb = new StringBuilder();
                }

                if (textMetrics == null) {
                    textMetrics = new PDFTextMetrics(text, getCurrentPage());
                } else {
                    textMetrics.append(text, getCurrentPage());
                }
                sb.append(text.getUnicode());
            }//for loop
            if (textMetrics != null && sb.length() > 0) {
                curstyle.setLeft(textMetrics.getX());
                curstyle.setTop(textMetrics.getTop());
                curstyle.setLineHeight(textMetrics.getHeight());
                if(lineElement.getChildNodes().getLength() > 0) {
                    space = textMetrics.getX() - prevTextMetricsEnd;
                }
                Element wordElement = createTextElement(sb.toString(), space);
                lineElement.appendChild(wordElement);
                prevTextMetricsEnd = textMetrics.getX() + textMetrics.getWidth();
            }
        }
    }

    private int getStringType(String str) {
        int type = 0;
        for (int i = 0; i < str.length(); i++) {
            type = Character.getType(str.charAt(i));
        }
        return type;
    }
    /**
     *
     * @param x
     * @param y
     * @param width
     * @param height
     * @param stroke
     * @param fill
     * @return
     */
    protected Element createRectangleElement(float x, float y, float width, float height, boolean stroke, boolean fill) {
        float lineWidth = transformWidth(getGraphicsState().getLineWidth());
        float wcor = stroke ? lineWidth : 0.0f;
        float strokeOffset = wcor == 0 ? 0 : wcor / 2;
        width = width - wcor < 0 ? 1 : width - wcor;
        height = height - wcor < 0 ? 1 : height - wcor;

        StringBuilder pstyle = new StringBuilder(50);
        pstyle.append("left:").append(style.formatLength(x - strokeOffset)).append(';');
        pstyle.append("top:").append(style.formatLength(y - strokeOffset)).append(';');
        pstyle.append("width:").append(style.formatLength(width)).append(';');
        pstyle.append("height:").append(style.formatLength(height)).append(';');

        if (stroke) {
            String color = colorString(getGraphicsState().getStrokingColor());
            pstyle.append("border:").append(style.formatLength(lineWidth)).append(" solid ").append(color).append(';');
        }

        if (fill) {
            String fcolor = colorString(getGraphicsState().getNonStrokingColor());
            pstyle.append("background-color:").append(fcolor).append(';');
        }

        Element el = doc.createElement("div");
        el.setAttribute("class", "r");
        el.setAttribute("style", pstyle.toString() + "z-index:1;");
        return el;
    }

    /**
     *
     * @param x1
     * @param y1
     * @param x2
     * @param y2
     * @return
     */
    protected Element createLineElement(float x1, float y1, float x2, float y2) {
        HtmlDivLine line = new HtmlDivLine(x1, y1, x2, y2, transformWidth(getGraphicsState().getLineWidth()));
        String color = colorString(getGraphicsState().getStrokingColor());

        StringBuilder pstyle = new StringBuilder(50);
        pstyle.append("left:").append(style.formatLength(line.getLeft())).append(';');
        pstyle.append("top:").append(style.formatLength(line.getTop())).append(';');
        pstyle.append("width:").append(style.formatLength(line.getWidth())).append(';');
        pstyle.append("height:").append(style.formatLength(line.getHeight())).append(';');
        pstyle.append(line.getBorderSide()).append(':').append(style.formatLength(line.getLineStrokeWidth())).append(" solid ").append(color).append(';');
        if (line.getAngleDegrees() != 0) {
            pstyle.append("transform:").append("rotate(").append(line.getAngleDegrees()).append("deg);");
        }

        Element el = doc.createElement("div");
        el.setAttribute("class", "r");
        el.setAttribute("style", pstyle.toString()+ "z-index:1;");
        return el;
    }

    /**
     *
     * @param path
     * @return
     * @throws IOException
     */
    protected Element createPathImage(List<PathSegment> path) throws IOException {
        PDFPathDrawer drawer = new PDFPathDrawer(getGraphicsState());
        ImageResource renderedPath = drawer.drawPath(path);

        if (renderedPath != null) {
            return createImageElement((float) renderedPath.getX(), (float) renderedPath.getY(), renderedPath.getWidth(), renderedPath.getHeight(), renderedPath);
        } else {
            return null;
        }
    }

    /**
     *
     * @param x
     * @param y
     * @param width
     * @param height
     * @param resource
     * @return
     * @throws IOException
     */
    protected Element createImageElement(float x, float y, float width, float height, ImageResource resource) throws IOException {
        StringBuilder pstyle = new StringBuilder("position:absolute;");
        pstyle.append("left:").append(x).append(UNIT).append(';');
        pstyle.append("top:").append(y).append(UNIT).append(';');
        pstyle.append("width:").append(width).append(UNIT).append(';');
        pstyle.append("height:").append(height).append(UNIT).append(';');
        //pstyle.append("border:1px solid red;");

        Element el = doc.createElement("img");
        el.setAttribute("style", pstyle.toString());

        String imgSrc = config.getImageHandler().handleResource(resource);

        if (!disableImageData && !imgSrc.isEmpty()) {
            el.setAttribute("src", imgSrc);
        } else {
            el.setAttribute("src", "");
        }
        return el;
    }

    /**
     *
     * @return
     */
    protected String createFontFaces() {
        StringBuilder ret = new StringBuilder();
        for (PDFFontTable.Entry font : fontTable.getEntries()) {
            createFontFace(ret, font);
        }

        return ret.toString();
    }

    /**
     *
     * @param ret
     * @param font
     */
    private void createFontFace(StringBuilder ret, PDFFontTable.Entry font) {
        try {
            final String src = config.getFontHandler().handleResource(font);
            if (src != null && !src.trim().isEmpty()) {
                ret.append("@font-face {");
                ret.append("font-family:\"").append(font.usedName).append("\";");
                ret.append("src:url('");
                ret.append(src);
                ret.append("');");
                ret.append("}" + getLineSeparator());
            }
        } catch (IOException e) {
            Log.writeLog(Log.ERROR, "createFontFace", "document-catcher", 
                    String.format("Error writing font face data for font: %s Exception: %s %s", font.getName(), e.getMessage(), e.getClass()), false, 30000);
        }
    }

    /**
     *
     * @param path
     * @return
     */
    protected float[] toRectangle(List<PathSegment> path) {
        if (path.size() == 4) {
            Set<Float> xc = new HashSet<Float>();
            Set<Float> yc = new HashSet<Float>();
            //find x/y 1/2
            for (PathSegment line : path) {
                xc.add(line.getX1());
                xc.add(line.getX2());
                yc.add(line.getY1());
                yc.add(line.getY2());
            }
            if (xc.size() == 2 && yc.size() == 2) {
                return new float[]{Collections.min(xc), Collections.min(yc), Collections.max(xc), Collections.max(yc)};
            } else {
                return null; //two different X and Y coordinates required
            }
        } else {
            return null; //four segments required
        }
    }

    /**
     *
     */
    protected void updateFontTable(PDPage page) {
        if (!(config.getFontHandler() instanceof IgnoreResourceHandler)) {
            PDResources resources = page.getResources();
            if (resources != null) {
                try {
                    processFontResources(resources, fontTable);
                } catch (IOException e) {
                    Log.writeLog(Log.ERROR, "updateFontTable", "document-catcher", String.format("Error processing font resources: %s %s", e.getMessage(), e.getClass()), false, 30000);
                }
            }
        }
    }

    /**
     *
     * @param resources
     * @param table
     * @throws IOException
     */
    private void processFontResources(PDResources resources, PDFFontTable table) throws IOException {

        for (COSName key : resources.getFontNames()) {
            PDFont font = resources.getFont(key);
            if (font instanceof PDTrueTypeFont) {
                table.addEntry(font);
                Log.writeLog(Log.DEBUG, "processFontResources", "document-catcher", "Font: " + font.getName() + " TTF");

            } else if (font instanceof PDType0Font) {
                PDCIDFont descendantFont = ((PDType0Font) font).getDescendantFont();
                if (descendantFont instanceof PDCIDFontType2) {
                    table.addEntry(font);
                } else {
                    Log.writeLog(Log.WARN, "processFontResources", "document-catcher", String.format("Font: %s skipped because type '%s' is not supported.", font.getName(), font.getClass().getSimpleName()));
                }
            } else if (font instanceof PDType1CFont) {
                table.addEntry(font);
            } else {
                Log.writeLog(Log.WARN, "processFontResources", "document-catcher", String.format("Font: %s skipped because type '%s' is not supported.", font.getName(), font.getClass().getSimpleName()));
                
            }
        }

        for (COSName name : resources.getXObjectNames()) {
            PDXObject xobject = resources.getXObject(name);
            if (xobject instanceof PDFormXObject) {
                PDFormXObject xObjectForm = (PDFormXObject) xobject;
                PDResources formResources = xObjectForm.getResources();
                if (formResources != null && formResources != resources && formResources.getCOSObject() != resources.getCOSObject()) {
                    processFontResources(formResources, table);
                }
            }
        }

        List<Entry> entries = table.getEntries();
        for (Entry entry : entries) {
            addFontStyle(entry);
        }

    }

    /**
     *
     * @param font
     * @throws IOException
     */
    private void addFontStyle(Entry entry) throws IOException {
        if (!isContainedFontStyle(entry.usedName)) {

            PDFFontStyle newStyle = new PDFFontStyle(entry.usedName, entry.fontName, config.getFontHandler().handleResource(entry));
            this.fontStyles.add(newStyle);
        }
    }

    /**
     *
     * @param fontName
     * @return
     */
    private boolean isContainedFontStyle(String fontName) {

        for (PDFFontStyle fontStyle : this.fontStyles) {
            if (fontStyle.getFontName().equalsIgnoreCase(fontName)) {
                return true;
            }
        }
        return false;
    }

    /**
     *
     * @param operands
     * @throws IOException
     */
    protected void processImageOperation(List<COSBase> operands) throws IOException {
        COSName objectName = (COSName) operands.get(0);
        PDXObject xobject = getResources().getXObject(objectName);
        if (xobject instanceof PDImageXObject) {
            PDImageXObject pdfImage = (PDImageXObject) xobject;
            BufferedImage outputImage = pdfImage.getImage();
            outputImage = rotateImage(outputImage);

            ImageResource imageData = new ImageResource(getTitle(), outputImage);

            Rectangle2D bounds = calculateImagePosition(pdfImage);
            float x = (float) bounds.getX();
            float y = (float) bounds.getY();

            renderImage(x, y, (float) bounds.getWidth(), (float) bounds.getHeight(), imageData);
        }
    }

    /**
     *
     * @param outputImage
     * @return
     */
    private BufferedImage rotateImage(BufferedImage outputImage) {
        // x, y and size are handled by css attributes but still need to rotate the image so pulling
        // only rotation out of the matrix so no giant whitespace offset from translations
        Matrix ctm = getGraphicsState().getCurrentTransformationMatrix();

        AffineTransform tr = ctm.createAffineTransform();
        double rotate = Math.atan2(tr.getShearY(), tr.getScaleY()) - Math.toRadians(getCurrentPage().getRotation());
        outputImage = ImageUtil.rotateImage(outputImage, rotate);

        return outputImage;
    }

    /**
     *
     * @param pdfImage
     * @return
     * @throws IOException
     */
    private Rectangle2D calculateImagePosition(PDImageXObject pdfImage) throws IOException {
        Matrix ctm = getGraphicsState().getCurrentTransformationMatrix();
        Rectangle2D imageBounds = pdfImage.getImage().getRaster().getBounds();

        AffineTransform imageTransform = new AffineTransform(ctm.createAffineTransform());
        imageTransform.scale(1.0 / pdfImage.getWidth(), -1.0 / pdfImage.getHeight());
        imageTransform.translate(0, -pdfImage.getHeight());

        AffineTransform pageTransform = createCurrentPageTransformation();
        pageTransform.concatenate(imageTransform);

        return pageTransform.createTransformedShape(imageBounds).getBounds2D();
    }

    /**
     *
     * @param directionality
     * @return
     */
    protected boolean isReversed(byte directionality) {
        switch (directionality) {
            case Character.DIRECTIONALITY_RIGHT_TO_LEFT:
            case Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC:
            case Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING:
            case Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE:
                return true;

            default:
                return false;
        }
    }

    /**
     *
     * @param bstyle
     * @param text
     */
    protected void updateStyle(PDFBoxStyle bstyle, TextPosition text) {
        String font = text.getFont().getName();
        String family = null;
        String weight = null;
        String fstyle = null;

        //bstyle.setFontSize(getAdjustHeight(text)); //getXScale and getFontSizeInPt() not use use height
        bstyle.setFontSize(text.getXScale());
        bstyle.setLineHeight(getAdjustHeight(text));

        if (font != null) {
            //font style and weight
            for (int i = 0; i < pdFontType.length; i++) {
                if (font.toLowerCase().lastIndexOf(pdFontType[i]) >= 0) {
                    weight = cssFontWeight[i];
                    fstyle = cssFontStyle[i];
                    break;
                }
            }
            if (weight != null) {
                bstyle.setFontWeight(weight);
            } else {
                bstyle.setFontWeight(cssFontWeight[0]);
            }
            if (fstyle != null) {
                bstyle.setFontStyle(fstyle);
            } else {
                bstyle.setFontStyle(cssFontStyle[0]);
            }

            //font family
            //If it's a known common font don't embed in html output to save space
            String knownFontFamily = findKnownFontFamily(font);
            if (!knownFontFamily.equals("")) {
                family = knownFontFamily;
            } else {
                family = fontTable.getUsedName(text.getFont());
                if (family == null) {
                    family = font;
                }
            }

            if (family != null) {
                bstyle.setFontFamily(family);
            }
        }

        updateStyleForRenderingMode(text);
    }

    /**
     *
     * @param font
     * @return
     */
    private String findKnownFontFamily(String font) {
        for (String fontFamilyOn : cssFontFamily) {
            if (font.toLowerCase().lastIndexOf(fontFamilyOn.toLowerCase().replaceAll("\\s+", "")) >= 0) {
                return fontFamilyOn;
            }
        }
        return "";
    }

    /**
     *
     * @param text
     */
    private void updateStyleForRenderingMode(TextPosition text) {
        PDFTextPosition renderText = getRenderTextPosition(text);

        if (renderText != null && (renderText.getMode() == FILL || renderText.getMode() == FILL_CLIP || renderText.getMode() == FILL_STROKE || renderText.getMode() == FILL_STROKE_CLIP)) {
            style.setColor(renderText.getFillColor());
        } else {
            style.setColor(PDFBoxStyle.transparentColor);
        }
        if (renderText != null && (renderText.getMode() == STROKE || renderText.getMode() == STROKE_CLIP || renderText.getMode() == FILL_STROKE || renderText.getMode() == FILL_STROKE_CLIP)) {
            style.setStrokeColor(renderText.getStrokeColor());
        } else {
            style.setStrokeColor(PDFBoxStyle.transparentColor);
        }
    }

    /**
     *
     * @param text
     * @return
     */
    private PDFTextPosition getRenderTextPosition(TextPosition text) {
        for (PDFTextPosition pdfTextPosition : this.getPdfTextPositions()) {
            if (pdfTextPosition.equals(text)) {
                return pdfTextPosition;
            }
        }
        return null;
    }

    /**
     *
     * @return
     */
    protected PDRectangle getCurrentMediaBox() {
        PDRectangle cropbox = getCurrentPage().getCropBox();
        return cropbox;
    }

    /**
     *
     * @param w
     * @return
     */
    protected float transformLength(float w) {
        Matrix ctm = getGraphicsState().getCurrentTransformationMatrix();
        Matrix m = new Matrix();
        m.setValue(2, 0, w);
        return m.multiply(ctm).getTranslateX();
    }

    /**
     *
     * @param x
     * @param y
     * @return
     */
    protected float[] transformPosition(float x, float y) {
        Point2D.Float point = super.transformedPoint(x, y);
        AffineTransform pageTransform = createCurrentPageTransformation();
        Point2D.Float transformedPoint = (Point2D.Float) pageTransform.transform(point, null);

        return new float[]{(float) transformedPoint.getX(), (float) transformedPoint.getY()};
    }

    /**
     *
     * @return
     */
    protected AffineTransform createCurrentPageTransformation() {
        PDRectangle cropBox = getCurrentPage().getCropBox();
        AffineTransform pageTransform = new AffineTransform();

        switch (getCurrentPage().getRotation()) {
            case 90:
                pageTransform.translate(cropBox.getHeight(), 0);
                break;
            case 180:
                pageTransform.translate(cropBox.getWidth(), cropBox.getHeight());
                break;
            case 270:
                pageTransform.translate(0, cropBox.getWidth());
                break;
        }

        pageTransform.rotate(Math.toRadians(getCurrentPage().getRotation()));
        pageTransform.translate(0, cropBox.getHeight());
        pageTransform.scale(1, -1);
        pageTransform.translate(-cropBox.getLowerLeftX(), -cropBox.getLowerLeftY());

        return pageTransform;
    }

    /**
     *
     * @param value
     * @return
     */
    protected int intValue(COSBase value) {
        if (value instanceof COSNumber) {
            return ((COSNumber) value).intValue();
        } else {
            return 0;
        }
    }

    /**
     *
     * @param value
     * @return
     */
    protected float floatValue(COSBase value) {
        if (value instanceof COSNumber) {
            return ((COSNumber) value).floatValue();
        } else {
            return 0;
        }
    }

    /**
     *
     * @param value
     * @return
     */
    protected float getLength(COSBase value) {
        return floatValue(value); //no conversion is done right now, we count in PDF units
    }

    /**
     *
     * @param value
     * @return
     */
    protected String stringValue(COSBase value) {
        if (value instanceof COSString) {
            return ((COSString) value).getString();
        } else if (value instanceof COSNumber) {
            return String.valueOf(((COSNumber) value).floatValue());
        } else {
            return "";
        }
    }

    /**
     *
     * @param ir
     * @param ig
     * @param ib
     * @return
     */
    protected String colorString(int ir, int ig, int ib) {
        return String.format("#%02x%02x%02x", ir, ig, ib);
    }

    /**
     *
     * @param r
     * @param g
     * @param b
     * @return
     */
    protected String colorString(float r, float g, float b) {
        return colorString((int) (r * 255), (int) (g * 255), (int) (b * 255));
    }

    /**
     *
     * @param pdcolor
     * @return
     */
    protected String colorString(PDColor pdcolor) {
        String color = null;
        try {
            if (pdcolor.getComponents().length > 0) {
                float[] rgb = pdcolor.getColorSpace().toRGB(pdcolor.getComponents());
                color = colorString(rgb[0], rgb[1], rgb[2]);
            } else {
                color = colorString(255, 255, 255); //white
            }
        } catch (IOException e) {
            Log.writeLog(Log.ERROR, "colorString", "document-catcher", String.format("colorString: IOException: %s", e.getMessage()), false, 30000);
        } catch (UnsupportedOperationException e) {
            Log.writeLog(Log.ERROR, "colorString", "document-catcher", String.format("colorString: UnsupportedOperationException: %s", e.getMessage()), false, 30000);
        }
        return color;
    }

    /**
     *
     * @return
     */
    protected String getTitle() {
        String title = document.getDocumentInformation().getTitle();
        if (title == null || title.isEmpty()) {
            title = "PDF Document";
        }

        return title;
    }

    /**
     *
     * @param text
     * @return
     */
    protected byte getTextDirectionality(TextPosition text) {
        return getTextDirectionality(text.getUnicode());
    }

    /**
     *
     * @param s
     * @return
     */
    protected byte getTextDirectionality(String s) {
        if (s.length() > 0) {
            return Character.getDirectionality(s.charAt(0));
        } else {
            return Character.DIRECTIONALITY_UNDEFINED;
        }
    }

    /**
     *
     * @param y1
     * @param height1
     * @param y2
     * @param height2
     * @return
     */
    private boolean overlap(float y1, float height1, float y2, float height2) {
        return within(y1, y2, .1f) || y2 <= y1 && y2 >= y1 - height1
                || y1 <= y2 && y1 >= y2 - height2;
    }

    /**
     *
     * @param first
     * @param second
     * @param variance
     * @return
     */
    private boolean within(float first, float second, float variance) {
        return second < first + variance && second > first - variance;
    }

    /**
     *
     * @param line
     * @return
     */
    private List<WordWithTextPositions> normalize(List<LineItem> line) {
        List<WordWithTextPositions> normalized = new LinkedList<>();
        StringBuilder lineBuilder = new StringBuilder();
        List<TextPosition> wordPositions = new ArrayList<>();
      
        LineHorizontalComparator lineComparator = new LineHorizontalComparator();
        
        if(getCurrentPage().getRotation() == 90 || getCurrentPage().getRotation() == 270) {
            lineComparator.setLowerLeftX(super.getCurrentPage().getCropBox().getLowerLeftY());
            lineComparator.setLowerLeftY(super.getCurrentPage().getCropBox().getLowerLeftX());
        } else {
            lineComparator.setLowerLeftX(super.getCurrentPage().getCropBox().getLowerLeftX());
            lineComparator.setLowerLeftY(super.getCurrentPage().getCropBox().getLowerLeftY());
        }
        lineComparator.setAdjustPageWidth(getAdjustPageWidth());
        line.sort(lineComparator);

        for (LineItem item : line) {
            lineBuilder = normalizeAdd(normalized, lineBuilder, wordPositions, item);
        }       
        if (lineBuilder.length() > 0) {
            normalized.add(createWord(lineBuilder.toString(), wordPositions));
        }
        return normalized;
    }

    /**
     *
     * @param normalized
     * @param lineBuilder
     * @param wordPositions
     * @param item
     * @return
     */
    private StringBuilder normalizeAdd(List<WordWithTextPositions> normalized, StringBuilder lineBuilder, List<TextPosition> wordPositions, LineItem item) {
        if (item.isWordSeparator()) {
            normalized.add(createWord(lineBuilder.toString(), new ArrayList<>(wordPositions)));
            lineBuilder = new StringBuilder();
            wordPositions.clear();
        } else {
            TextPosition text = item.getTextPosition();
            lineBuilder.append(text.getVisuallyOrderedUnicode());
            wordPositions.add(text);
        }
        return lineBuilder;
    }

    /**
     *
     * @param word
     * @return
     */
    private String normalizeWord(String word) {
        StringBuilder builder = null;
        int p = 0;
        int q = 0;
        int strLength = word.length();
        for (; q < strLength; q++) {
            char c = word.charAt(q);
            if (0xFB00 <= c && c <= 0xFDFF || 0xFE70 <= c && c <= 0xFEFF) {
                if (builder == null) {
                    builder = new StringBuilder(strLength * 2);
                }
                builder.append(word, p, q);
                // Some fonts map U+FDF2 differently than the Unicode spec.
                // They add an extra U+0627 character to compensate.
                // This removes the extra character for those fonts.
                if (c == 0xFDF2 && q > 0
                        && (word.charAt(q - 1) == 0x0627 || word.charAt(q - 1) == 0xFE8D)) {
                    builder.append("\u0644\u0644\u0647");
                } else {
                    // Trim because some decompositions have an extra space, such as U+FC5E
                    String normalized = Normalizer.normalize(
                            word.substring(q, q + 1), Normalizer.Form.NFKC).trim();

                    // Hebrew in Alphabetic Presentation Forms from FB1D to FB4F and
                    // Arabic Presentation Forms-A from FB50 to FDFF and
                    // Arabic Presentation Forms-B from FE70 to FEFF
                    if (0xFB1D <= c && normalized.length() > 1) {
                        // Reverse the order of decomposed Hebrew and Arabic letters
                        normalized = new StringBuilder(normalized).reverse().toString();
                    }
                    builder.append(normalized);
                }
                p = q + 1;
            }
        }
        if (builder == null) {
            return handleDirection(word);
        } else {
            builder.append(word, p, q);
            return handleDirection(builder.toString());
        }
    }

    /**
     *
     * @param word
     * @return
     */
    private String handleDirection(String word) {
        Bidi bidi = new Bidi(word, Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT);

        // if there is pure LTR text no need to process further
        if (!bidi.isMixed() && bidi.getBaseLevel() == Bidi.DIRECTION_LEFT_TO_RIGHT) {
            return word;
        }

        // collect individual bidi information
        int runCount = bidi.getRunCount();
        byte[] levels = new byte[runCount];
        Integer[] runs = new Integer[runCount];

        for (int i = 0; i < runCount; i++) {
            levels[i] = (byte) bidi.getRunLevel(i);
            runs[i] = i;
        }
        // reorder individual parts based on their levels
        Bidi.reorderVisually(levels, 0, runs, 0, runCount);

        // collect the parts based on the direction within the run
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < runCount; i++) {
            int index = runs[i];
            int start = bidi.getRunStart(index);
            int end = bidi.getRunLimit(index);

            int level = levels[index];

            if ((level & 1) != 0) {
                while (--end >= start) {
                    char character = word.charAt(end);
                    if (Character.isMirrored(word.codePointAt(end))) {
                        if (MIRRORING_CHAR_MAP.containsKey(character)) {
                            result.append(MIRRORING_CHAR_MAP.get(character));
                        } else {
                            result.append(character);
                        }
                    } else {
                        result.append(character);
                    }
                }
            } else {
                result.append(word, start, end);
            }

        }

        return result.toString();
    }

    /**
     *
     * @param current
     * @param lastPosition
     * @param lastLineStartPosition
     * @param maxHeightForLine
     * @return
     * @throws IOException
     */
    private PositionWrapper handleLineSeparation(PositionWrapper current, PositionWrapper lastPosition, PositionWrapper lastLineStartPosition, float maxHeightForLine) throws IOException {

        current.setLineStart();
        isParagraphSeparation(current, lastPosition, lastLineStartPosition, maxHeightForLine);
        lastLineStartPosition = current;
        if (current.isParagraphStart()) {
            if (lastPosition.isArticleStart()) {
                if (lastPosition.isLineStart()) {
                    writeLineSeparator();
                }
                writeParagraphStart();
            } else {
                writeLineSeparator();
                writeParagraphSeparator();
            }
        } else {
            writeLineSeparator();
        }

        return lastLineStartPosition;
    }

    /**
     *
     * @param position
     * @param lastPosition
     * @param lastLineStartPosition
     * @param maxHeightForLine
     */
    private void isParagraphSeparation(PositionWrapper position, PositionWrapper lastPosition, PositionWrapper lastLineStartPosition, float maxHeightForLine) {
        boolean result = false;
        if (lastLineStartPosition == null) {
            result = true;
        } else {
            float yGap = Math.abs(position.getTextPosition().getYDirAdj()
                    - lastPosition.getTextPosition().getYDirAdj());
            float newYVal = multiplyFloat(getDropThreshold(), maxHeightForLine);
            // do we need to flip this for rtl?
            float xGap = position.getTextPosition().getXDirAdj()
                    - lastLineStartPosition.getTextPosition().getXDirAdj();
            float newXVal = multiplyFloat(getIndentThreshold(),
                    position.getTextPosition().getWidthOfSpace());
            float positionWidth = multiplyFloat(0.25f, position.getTextPosition().getWidth());

            if (yGap > newYVal) {
                result = true;
            } else if (xGap > newXVal) {
                // text is indented, but try to screen for hanging indent
                if (!lastLineStartPosition.isParagraphStart()) {
                    result = true;
                } else {
                    position.setHangingIndent();
                }
            } else if (xGap < -position.getTextPosition().getWidthOfSpace()) {
                // text is left of previous line. Was it a hanging indent?
                if (!lastLineStartPosition.isParagraphStart()) {
                    result = true;
                }

            } else if (Math.abs(xGap) < positionWidth) {
                // current horizontal position is within 1/4 a char of the last
                // linestart. We'll treat them as lined up.
                if (lastLineStartPosition.isHangingIndent()) {
                    position.setHangingIndent();
                } else if (lastLineStartPosition.isParagraphStart()) {
                    // check to see if the previous line looks like
                    // any of a number of standard list item formats
                    Pattern liPattern = matchListItemPattern(lastLineStartPosition);
                    if (liPattern != null) {
                        Pattern currentPattern = matchListItemPattern(position);
                        if (liPattern == currentPattern) {
                            result = true;
                        }
                    }
                }
            }
        }
        if (result) {
            position.setParagraphStart();
        }
    }

    /**
     *
     * @param word
     * @param wordPositions
     * @return
     */
    private WordWithTextPositions createWord(String word, List<TextPosition> wordPositions) {
        return new WordWithTextPositions(normalizeWord(word), wordPositions);
    }

    /**
     *
     * @param line
     * @throws IOException
     */
    private void writeLine(List<WordWithTextPositions> line) throws IOException {
        createTextElement(line);
    }

    /**
     *
     * @param value1
     * @param value2
     * @return
     */
    private float multiplyFloat(float value1, float value2) {
        // multiply 2 floats and truncate the resulting value to 3 decimal places
        // to avoid wrong results when comparing with another float
        return Math.round(value1 * value2 * 1000) / 1000f;
    }

    /**
     *
     * @param pw
     * @return
     */
    private Pattern matchListItemPattern(PositionWrapper pw) {
        TextPosition tp = pw.getTextPosition();
        String txt = tp.getUnicode();
        return matchPattern(txt, getListItemPatterns());
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustX(TextPosition textPosition) {

        PDRectangle cropBox = getCurrentPage().getCropBox();
        Matrix textMatrix = textPosition.getTextMatrix();
        float ltx = 0.0f;

        switch (textPosition.getRotation()) {
            case 0:
                ltx = textMatrix.getValue(2, 0) - cropBox.getLowerLeftX();
                break;
            case 90:
                ltx = textMatrix.getValue(2, 1) - cropBox.getLowerLeftY();
                break;
            case 180:
                ltx = getAdjustPageWidth() - textMatrix.getValue(2, 0);
                break;
            case 270:
                ltx = getAdjustPageWidth() - textMatrix.getValue(2, 1) - getAdjustWidth(textPosition);
                break;
            default:
                break;
        }
        return ltx;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustY(TextPosition textPosition) {

        PDRectangle cropBox = getCurrentPage().getCropBox();
        Matrix textMatrix = textPosition.getTextMatrix();
        float lty = 0.0f;

        switch (textPosition.getRotation()) {
            case 0:
                lty = getAdjustPageHeight() - textMatrix.getValue(2, 1) - cropBox.getLowerLeftY();
                break;
            case 90:
                lty = textMatrix.getValue(2, 0) - cropBox.getLowerLeftX() - getAdjustWidth(textPosition);
                break;
            case 180:
                lty = textMatrix.getValue(2, 1) - cropBox.getLowerLeftY() - getAdjustHeight(textPosition);
                break;
            case 270:
                lty = getAdjustPageHeight() - textMatrix.getValue(2, 0) - getAdjustHeight(textPosition);
                break;
            default:
                break;
        }
        return lty;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustWidth(TextPosition textPosition) {

        float scale = 0.0f;

        // 방향에 따른 width scale 선정
        // org.apache.pdfbox.text.TextPosition.getDir 참고
        switch ((int) textPosition.getDir()) {
            // 0   : 좌에서 우
            // 180 : 우에서 좌
            case 0:
            case 180:
                scale = textPosition.getTextMatrix().getValue(0, 0);
                break;
            // 90  : 아래에서 위
            // 270 : 위에서 아래
            case 90:
            case 270:
                scale = textPosition.getTextMatrix().getValue(0, 1);
                break;
            default:
                break;
        }

        float distance = 0.0f;

        // 회전에 따른 width 정의
        switch (textPosition.getRotation()) {

            // X 축으로 계산
            case 0:
            case 180:
                // 다음 텍스트의 TranslateX - 현재 텍스트의 TranslateX
                distance = textPosition.getEndX() - textPosition.getTextMatrix().getValue(2, 0);
                break;
            // Y축으로 계산
            case 90:
            case 270:
                // 다음 텍스트의 TranslateY - 현재 텍스트의 TranslateY
                distance = textPosition.getEndY() - textPosition.getTextMatrix().getValue(2, 1);
                break;
            default:
                break;
        }

        if (distance == 0 || (Math.abs(distance) > Math.abs(scale)) || (Math.abs(distance) < Math.abs(scale) / 4)) {
            distance = scale;
        }

        return distance;
    }

    /**
     *
     * @param textPosition
     * @return
     */
    private float getAdjustHeight(TextPosition textPosition) {

        float scale = 0.0f;

        // 방향에 따른 height scale 선정
        // org.apache.pdfbox.text.TextPosition.getDir 참고
        switch ((int) textPosition.getDir()) {
            // 0   : 좌에서 우
            // 180 : 우에서 좌
            case 0:
            case 180:
                scale = textPosition.getTextMatrix().getValue(1, 1);
                break;
            // 90  : 아래에서 위
            // 270 : 위에서 아래
            case 90:
            case 270:
                scale = textPosition.getTextMatrix().getValue(1, 0);
                break;
            default:
                break;
        }

        float distance = 0.0f;
        switch (textPosition.getRotation()) {

            // Y 축으로 계산
            case 0:
            case 180:
                distance = textPosition.getEndY() - textPosition.getTextMatrix().getValue(2, 1);
                break;

            // X 축으로 계산
            case 90:
            case 270:
                distance = textPosition.getEndX() - textPosition.getTextMatrix().getValue(2, 0);
                break;
            default:
                break;
        }
        if (distance == 0 || (Math.abs(distance) > Math.abs(scale)) || (Math.abs(distance) < Math.abs(scale) / 4)) {
            distance = scale;
        }

        return distance;
    }

    /**
     *
     * @return
     */
    private float getAdjustPageWidth() {

        float width = 0.0f;
        PDRectangle cropBox = getCurrentPage().getCropBox();

        switch (getCurrentPage().getRotation()) {
            case 0:
            case 180:
                width = cropBox.getUpperRightX() - cropBox.getLowerLeftX();
                break;
            case 90:
            case 270:
                width = cropBox.getUpperRightY() - cropBox.getLowerLeftY();
                break;
            default:
                break;
        }
        return Math.abs(width);
    }

    /**
     *
     * @return
     */
    private float getAdjustPageHeight() {

        float height = 0.0f;
        PDRectangle cropBox = getCurrentPage().getCropBox();

        switch (getCurrentPage().getRotation()) {
            case 0:
            case 180:
                height = cropBox.getUpperRightY() - cropBox.getLowerLeftY();
                break;
            case 90:
            case 270:
                height = cropBox.getUpperRightX() - cropBox.getLowerLeftX();
                break;
            default:
                break;
        }
        return height;
    }

    /**
     * ################# internal class ###################
     */
    private static final class PositionWrapper {

        private boolean isLineStart = false;
        private boolean isParagraphStart = false;
        private boolean isPageBreak = false;
        private boolean isHangingIndent = false;
        private boolean isArticleStart = false;

        private TextPosition position = null;

        /**
         * Constructs a PositionWrapper around the specified TextPosition
         * object.
         *
         * @param position the text position.
         */
        PositionWrapper(TextPosition position) {
            this.position = position;
        }

        /**
         * Returns the underlying TextPosition object.
         *
         * @return the text position
         */
        public TextPosition getTextPosition() {
            return position;
        }

        public boolean isLineStart() {
            return isLineStart;
        }

        /**
         * Sets the isLineStart() flag to true.
         */
        public void setLineStart() {
            this.isLineStart = true;
        }

        public boolean isParagraphStart() {
            return isParagraphStart;
        }

        /**
         * sets the isParagraphStart() flag to true.
         */
        public void setParagraphStart() {
            this.isParagraphStart = true;
        }

        public boolean isArticleStart() {
            return isArticleStart;
        }

        /**
         * Sets the isArticleStart() flag to true.
         */
        public void setArticleStart() {
            this.isArticleStart = true;
        }

        public boolean isPageBreak() {
            return isPageBreak;
        }

        /**
         * Sets the isPageBreak() flag to true.
         */
        public void setPageBreak() {
            this.isPageBreak = true;
        }

        public boolean isHangingIndent() {
            return isHangingIndent;
        }

        /**
         * Sets the isHangingIndent() flag to true.
         */
        public void setHangingIndent() {
            this.isHangingIndent = true;
        }
    }

    /**
     *
     */
    public static final class LineItem {

        public static final LineItem WORD_SEPARATOR = new LineItem();

        public static LineItem getWordSeparator() {
            return WORD_SEPARATOR;
        }

        private final TextPosition textPosition;
        private final TextPosition lastTextPosition;

        private LineItem() {
            textPosition = null;
            lastTextPosition = null;
        }

        LineItem(TextPosition lastTextPosition, boolean wordSeparator) {
            this.textPosition = null;
            this.lastTextPosition = lastTextPosition;
        }
        
        LineItem(TextPosition textPosition) {
            this.textPosition = textPosition;
            this.lastTextPosition = null;
        }

        public TextPosition getLastTextPosition() {
            return lastTextPosition;
        }
        public TextPosition getTextPosition() {
            return textPosition;
        }
        
        public boolean isWordSeparator() {
            return textPosition == null;
        }
    }

    /**
     *
     */
    private static final class WordWithTextPositions {

        final String text;
        final List<TextPosition> textPositions;

        WordWithTextPositions(String word, List<TextPosition> positions) {
            text = word;
            textPositions = positions;
        }

        public String getText() {
            return text;
        }

        public List<TextPosition> getTextPositions() {
            return textPositions;
        }
    }
}
