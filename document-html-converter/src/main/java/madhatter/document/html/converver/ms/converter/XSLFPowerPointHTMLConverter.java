/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.converter;

import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.ms.model.SlideAutoShape;
import madhatter.document.html.converver.ms.model.SlideHTMLExtractor;
import madhatter.document.html.converver.ms.model.SlideTextShape;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.poi.sl.draw.DrawFactory;
import org.apache.poi.sl.draw.DrawShape;
import org.apache.poi.sl.draw.Drawable;
import org.apache.poi.sl.usermodel.AutoNumberingScheme;
import org.apache.poi.sl.usermodel.GroupShape;
import org.apache.poi.sl.usermodel.MasterSheet;
import org.apache.poi.sl.usermodel.PictureData;
import org.apache.poi.sl.usermodel.PictureShape;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.sl.usermodel.Shape;
import org.apache.poi.sl.usermodel.SimpleShape;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.sl.usermodel.TextRun;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFAutoShape;
import org.apache.poi.xslf.usermodel.XSLFChart;
import org.apache.poi.xslf.usermodel.XSLFGraphicFrame;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableCell;
import org.apache.poi.xslf.usermodel.XSLFTableRow;
import org.apache.poi.xslf.usermodel.XSLFTextBox;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
public class XSLFPowerPointHTMLConverter implements HTMLConverter {

    private final XMLSlideShow _ss;
    private List<String> slidesHTML;


    protected Document doc;
    protected Element curSlide;

    private int imageSeq = 0;
    private int textSeq = 0;
    private int tableSeq = 0;
    
    private static final String IMAGE_FORMAT = "png";
    private static final String[] autoShapes = {"RECT", "ELLIPSE", "ROUND_RECT"};
    private List<String> permitedAutoShapes = new ArrayList<>(Arrays.asList(autoShapes));

    /**
     *
     * @param is
     * @throws Exception
     */
    public XSLFPowerPointHTMLConverter(InputStream is) throws Exception {
        _ss = new XMLSlideShow(is);

        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = builderFactory.newDocumentBuilder();
        DocumentType doctype = builder.getDOMImplementation().createDocumentType("html", "-//W3C//DTD XHTML 1.1//EN", "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd");
        this.doc = builder.getDOMImplementation().createDocument("http://www.w3.org/1999/xhtml", "html", doctype);

        this.slidesHTML = new ArrayList<String>();
    }

    /**
     *
     * @return @throws Exception
     */
    @Override
    public List<String> convertHTML() throws Exception {

        convert();
        return this.slidesHTML;
    }

    /**
     *
     * @return
     */
    @Override
    public XMLSlideShow getFilesystem() {
        return _ss;
    }

    /**
     *
     * @return
     */
    @Override
    public List<ClassStyle> getClassStyles() {
        return new ArrayList<ClassStyle>();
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
    private void convert() throws Exception {

        for (XSLFSlide slide : _ss.getSlides()) {
            curSlide = createPageElement(slide);

            BufferedImage img = new BufferedImage(_ss.getPageSize().width, _ss.getPageSize().height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = img.createGraphics();

            graphics.scale(1, 1);

            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_DEFAULT);

            graphics.setPaint(slide.getBackground().getFillColor());
            graphics.clearRect(0, 0, img.getWidth(), img.getHeight());
            graphics.fillRect(0, 0, (int) _ss.getPageSize().getWidth(), (int) _ss.getPageSize().getHeight());

            convert(slide, graphics);

            StringWriter writer = new StringWriter();
            DOMSource domSource = new DOMSource(curSlide);

            StreamResult result = new StreamResult(writer);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // indent to show results in 
            transformer.transform(domSource, result);

            this.slidesHTML.add(writer.toString());
            graphics.dispose();
        }

    }

    /**
     * 
     * @param slide
     * @param graphics 
     */
    private void convert(XSLFSlide slide, Graphics2D graphics) {
        //master
        MasterSheet<?, ?> master = slide.getMasterSheet();
        if (master != null) {
            List<Shape<?, ?>> masterShapes = new ArrayList<>();
            for (Shape<?, ?> shape : master.getShapes()) {
                if(canDisply(shape, slide)) {
                    masterShapes.add(shape);
                }
            }
            convertShapes(slide, masterShapes, graphics);
        }
        //slide
        List<Shape<?, ?>> sildeShapes = new ArrayList<>();
        for (Shape<?, ?> shape : slide.getShapes()) {
            sildeShapes.add(shape);
        }
        convertShapes(slide, sildeShapes, graphics);
    }

    /**
     * 
     * @param shape
     * @param slide
     * @return 
     */
    private boolean canDisply(Shape<?, ?> shape, XSLFSlide slide) {
        if (shape instanceof SimpleShape) {
            // in XSLF, slidenumber and date shapes aren't marked as placeholders opposed to HSLF
            Placeholder ph = ((SimpleShape<?,?>)shape).getPlaceholder();
            if (ph != null) {
                return slide.getDisplayPlaceholder((SimpleShape<?, ?>)shape);
            }
        }
        return slide.getFollowMasterGraphics();
    }
    /**
     * 
     * @param slide
     * @param shapes
     * @param graphics 
     */
    private void convertShapes(XSLFSlide slide, List<Shape<?, ?>> shapes, Graphics2D graphics) {

        graphics.setRenderingHint(Drawable.GROUP_TRANSFORM, new AffineTransform());
        graphics.setRenderingHint(Drawable.CURRENT_SLIDE, slide);

        for (Shape<?, ?> shape : shapes) {
            if (shape instanceof GroupShape) {
                convertGroupShapes(null, (GroupShape<?, ?>) shape, graphics, slide.getSlideNumber());
            } else if (shape instanceof XSLFTextBox) {
                XSLFTextBox textBox = (XSLFTextBox) shape;
                if (!textBox.getText().isEmpty()) {
                    SlideTextShape anchorTextShape = new SlideTextShape();
                    anchorTextShape.setTextBox(textBox);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, (XSLFTextBox) shape);
                    anchorTextShape.setLeft(anchor.getX());
                    anchorTextShape.setTop(anchor.getY());
                    anchorTextShape.setWidth(anchor.getWidth());
                    anchorTextShape.setHeight(anchor.getHeight());
                    //box div
                    Element textElement = XSLFPowerPointHTMLConverter.this.createTextBoxElement(anchorTextShape);
                    curSlide.appendChild(textElement);
                    processParagraphs(textElement, anchorTextShape, slide.getSlideNumber());
                }

            } else if (shape instanceof XSLFTable) {
                XSLFTable table = (XSLFTable) shape;
                Rectangle2D anchor = DrawShape.getAnchor(graphics, table);
                Element tableElement = createTableElement(table, anchor);

                for (int i = 0; i < table.getRows().size(); i++) {
                    XSLFTableRow row = table.getRows().get(i);
                    processRow(tableElement, row, slide.getSlideNumber());
                }
                curSlide.appendChild(tableElement);

            } else if (shape instanceof XSLFAutoShape) {
                XSLFAutoShape autoShape = (XSLFAutoShape) shape;
                if (autoShape.getShapeType() != null) {

                    SlideAutoShape slideAutoShape = new SlideAutoShape();
                    slideAutoShape.setAutoShape(autoShape);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, autoShape);
                    slideAutoShape.setLeft(anchor.getX());
                    slideAutoShape.setTop(anchor.getY());
                    slideAutoShape.setWidth(anchor.getWidth());
                    slideAutoShape.setHeight(anchor.getHeight());

                    if (permitedAutoShapes.contains(autoShape.getShapeType().name())) {
                        Element autoElement = createTextBoxElement(slideAutoShape);
                        curSlide.appendChild(autoElement);
                        processParagraphs(autoElement, slideAutoShape, slide.getSlideNumber());
                    } else {
                        //drawAutoShape(shape, slideAutoShape);
                    }
                } else if (!autoShape.getSheet().toString().contains("Layout")) {
                    SlideAutoShape slideAutoShape = new SlideAutoShape();
                    slideAutoShape.setAutoShape(autoShape);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, autoShape);
                    slideAutoShape.setLeft(anchor.getX());
                    slideAutoShape.setTop(anchor.getY());
                    slideAutoShape.setWidth(anchor.getWidth());
                    slideAutoShape.setHeight(anchor.getHeight());

                    Element autoElement = createTextBoxElement(slideAutoShape);
                    curSlide.appendChild(autoElement);
                    processParagraphs(autoElement, slideAutoShape, slide.getSlideNumber());
                }
            } else if (shape instanceof XSLFPictureShape) {
                XSLFPictureShape pictureShape = (XSLFPictureShape) shape;
                Rectangle2D anchor = DrawShape.getAnchor(graphics, pictureShape);
                curSlide.appendChild(createImageDivElement(pictureShape, anchor));
                
            } else if (shape instanceof XSLFGraphicFrame) { //chart
                for(XSLFChart chart : _ss.getCharts()) {
                    //
                }
            } else {
                ;
            }
        }
        graphics.setRenderingHint(Drawable.CURRENT_SLIDE, null);
    }

    /**
     *
     * @param tableElement
     * @param row
     * @param slideNo
     */
    private void processRow(Element tableElement, XSLFTableRow row, int slideNo) {
        Element trElement = doc.createElement("tr");

        for (int i = 0; i < row.getCells().size(); i++) {
            XSLFTableCell cell = row.getCells().get(i);
            if (!cell.isMerged()) {
                processCell(trElement, cell, slideNo);
            }
        }
        tableElement.appendChild(trElement);
    }

    /**
     *
     * @param trElement
     * @param cell
     * @param slideNo
     */
    private void processCell(Element trElement, XSLFTableCell cell, int slideNo) {
        Element el = doc.createElement("td");
        if (cell.getGridSpan() > 1) {
            el.setAttribute("colspan", "" + cell.getGridSpan());
        }
        if (cell.getRowSpan() > 1) {
            el.setAttribute("rowspan", "" + cell.getRowSpan());
        }
        Iterator<? extends TextParagraph<?, ?, ? extends TextRun>> paragraphs = cell.getTextParagraphs().iterator();
        double height = cell.getAnchor().getHeight() - cell.getInsets().bottom - cell.getInsets().top;
        for (int i = 0; paragraphs.hasNext(); i++) {
            TextParagraph<?, ?, ? extends TextRun> paragraph = paragraphs.next();
            Element paragraphElement = doc.createElement("p");
            paragraphElement.setAttribute("style", SlideHTMLExtractor.extractTableCellLineStyle(cell.getTextParagraphs().size(), height));
            el.appendChild(paragraphElement);
            String bulletText = getBulletText(paragraph, i + 1);
            if (bulletText != null && isParagraphHasText(paragraph)) {
                paragraphElement.appendChild(createBulletTextElement(paragraph, bulletText));
            }
            for (int j = 0; j < paragraph.getTextRuns().size(); j++) {
                TextRun textRun = paragraph.getTextRuns().get(j);
                if (!textRun.getRawText().isEmpty()) {
                    paragraphElement.appendChild(createTextElement(textRun, slideNo));
                }
            }
        }
        el.setAttribute("style", SlideHTMLExtractor.extractTableCellStyle(cell));
        trElement.appendChild(el);
    }

    /**
     *
     * @param autoElement
     * @param slideAutoShape
     * @param slideNo
     */
    private void processParagraphs(Element autoElement, SlideAutoShape slideAutoShape, int slideNo) {

        if (!slideAutoShape.getAutoShape().getText().isEmpty()) {
            double height = slideAutoShape.getHeight() - slideAutoShape.getAutoShape().getInsets().bottom - slideAutoShape.getAutoShape().getInsets().top;
            Iterator<? extends TextParagraph<?, ?, ? extends TextRun>> paragraphs = slideAutoShape.getAutoShape().getTextParagraphs().iterator();
            for (int i = 0; paragraphs.hasNext(); i++) {
                TextParagraph<?, ?, ? extends TextRun> paragraph = paragraphs.next();
                Element paragraphElement = createTextLineElement(paragraph, height, true);
                autoElement.appendChild(paragraphElement);
                String bulletText = getBulletText(paragraph, i + 1);
                if (bulletText != null && isParagraphHasText(paragraph)) {
                    paragraphElement.appendChild(createBulletTextElement(paragraph, bulletText));
                }
                for (int j = 0; j < paragraph.getTextRuns().size(); j++) {
                    TextRun textRun = paragraph.getTextRuns().get(j);
                    if (!textRun.getRawText().isEmpty()) {
                        paragraphElement.appendChild(createTextElement(textRun, slideNo));
                    }
                }
            }
        }
    }

    /**
     *
     * @param textElement
     * @param anchorTextShape
     * @param slideNo
     */
    private void processParagraphs(Element textElement, SlideTextShape anchorTextShape, int slideNo) {
        Iterator<? extends TextParagraph<?, ?, ? extends TextRun>> paragraphs = anchorTextShape.getTextBox().getTextParagraphs().iterator();
        double height = anchorTextShape.getHeight() - anchorTextShape.getTextBox().getInsets().bottom - anchorTextShape.getTextBox().getInsets().top;

        for (int i = 0; paragraphs.hasNext(); i++) {
            TextParagraph<?, ?, ? extends TextRun> paragraph = paragraphs.next();
            Element paragraphElement = createTextLineElement(paragraph, height, true);
            textElement.appendChild(paragraphElement);
            String bulletText = getBulletText(paragraph, i + 1);
            if (bulletText != null && isParagraphHasText(paragraph)) {
                paragraphElement.appendChild(createBulletTextElement(paragraph, bulletText));
            }
            for (int j = 0; j < paragraph.getTextRuns().size(); j++) {
                TextRun textRun = paragraph.getTextRuns().get(j);
                if (!textRun.getRawText().isEmpty()) {
                    paragraphElement.appendChild(createTextElement(textRun, slideNo));
                }
            }
        }
    }
    
    /**
     * 
     * @param paragraph
     * @return 
     */
    private boolean isParagraphHasText(TextParagraph<?, ?, ? extends TextRun> paragraph) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < paragraph.getTextRuns().size(); i++) {
            TextRun textRun = paragraph.getTextRuns().get(i);
            if (!textRun.getRawText().isEmpty()) {
                sb.append(textRun.getRawText());
            }
        }
        return sb.length() > 0;
    }
    /**
     *
     * @param shape
     * @param anchorAutoShape
     */
    private void drawAutoShape(Shape<?, ?> shape, SlideAutoShape anchorAutoShape) {

        BufferedImage img = new BufferedImage((int) shape.getAnchor().getWidth(), (int) shape.getAnchor().getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = img.createGraphics();
        //graphics.scale(1, 1);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_DEFAULT);

        graphics.clearRect(0, 0, img.getWidth(), img.getHeight());
        graphics.fillRect(0, 0, img.getWidth(), img.getHeight());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        DrawFactory drawFact = DrawFactory.getInstance(graphics);
        Drawable drawer = drawFact.getDrawable(shape);
        drawer.draw(graphics);

        try {
            ImageIO.write(img, IMAGE_FORMAT, baos);
        } catch (Exception e) {
            e.printStackTrace();
            //continue; //에러가 발생하는 경우 빈 이미지로 처리 
        }
        curSlide.appendChild(createImageDivElement(anchorAutoShape, baos));

    }

    /**
     * 
     * @param parent
     * @param groupShape
     * @param graphics
     * @param slideNo 
     */
    private void convertGroupShapes(Shape<?, ?> parent, GroupShape<?, ?> groupShape, Graphics2D graphics, int slideNo) {

        Rectangle2D interior = groupShape.getInteriorAnchor();
        Rectangle2D exterior = groupShape.getAnchor();

        AffineTransform tx = (AffineTransform) graphics.getRenderingHint(Drawable.GROUP_TRANSFORM);
        AffineTransform tx0 = new AffineTransform(tx);

        double scaleX = interior.getWidth() == 0. ? 1.0 : exterior.getWidth() / interior.getWidth();
        double scaleY = interior.getHeight() == 0. ? 1.0 : exterior.getHeight() / interior.getHeight();

        tx.translate(exterior.getX(), exterior.getY());
        tx.scale(scaleX, scaleY);
        tx.translate(-interior.getX(), -interior.getY());
        AffineTransform at2 = graphics.getTransform();

        for (Shape<?, ?> child : groupShape) {
            if (child instanceof GroupShape) {
                convertGroupShapes(child, (GroupShape<?, ?>) child, graphics, slideNo);
            } else if (child instanceof XSLFTextBox) {
                if (!((XSLFTextBox) child).getText().isEmpty()) {
                    SlideTextShape anchorTextShape = new SlideTextShape();
                    anchorTextShape.setTextBox((XSLFTextBox) child);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, (XSLFTextBox) child);
                    anchorTextShape.setLeft(anchor.getX());
                    if (parent != null) {
                        anchorTextShape.setTop(parent.getAnchor().getY());
                        anchorTextShape.setHeight(parent.getAnchor().getY());
                    } else {
                        anchorTextShape.setTop(anchor.getY());
                        anchorTextShape.setHeight(anchor.getHeight());
                    }
                    anchorTextShape.setWidth(anchor.getWidth());

                    //box div
                    Element textElement = createTextBoxElement(anchorTextShape);
                    curSlide.appendChild(textElement);
                    processParagraphs(textElement, anchorTextShape, slideNo);
                }
            } else if (child instanceof XSLFTable) {
                XSLFTable table = (XSLFTable) child;
                Rectangle2D anchor = DrawShape.getAnchor(graphics, table);
                Element tableElement = createTableElement(table, anchor);

                for (int i = 0; i < table.getRows().size(); i++) {
                    XSLFTableRow row = table.getRows().get(i);
                    processRow(tableElement, row, slideNo);
                }
                curSlide.appendChild(tableElement);

            } else if (child instanceof XSLFAutoShape) {
                XSLFAutoShape autoShape = (XSLFAutoShape) child;
                if (autoShape.getShapeType() != null) {
                    SlideAutoShape anchorAutoShape = new SlideAutoShape();
                    anchorAutoShape.setAutoShape(autoShape);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, autoShape);
                    anchorAutoShape.setLeft(anchor.getX());
                    if (parent != null) {
                        anchorAutoShape.setTop(parent.getAnchor().getY());
                        anchorAutoShape.setHeight(parent.getAnchor().getHeight());
                    } else {
                        anchorAutoShape.setTop(anchor.getY());
                        anchorAutoShape.setHeight(anchor.getHeight());
                    }
                    anchorAutoShape.setWidth(anchor.getWidth());
                    
                    if (permitedAutoShapes.contains(autoShape.getShapeType().name())) {

                        Element autoElement = createTextBoxElement(anchorAutoShape);
                        curSlide.appendChild(autoElement);
                        processParagraphs(autoElement, anchorAutoShape, slideNo);

                    } else {
                        //drawAutoShape(child, slideAutoShape);
                    }
                } else if (!autoShape.getSheet().toString().contains("Layout")) {
                    SlideAutoShape anchorAutoShape = new SlideAutoShape();
                    anchorAutoShape.setAutoShape(autoShape);
                    Rectangle2D anchor = DrawShape.getAnchor(graphics, autoShape);
                    anchorAutoShape.setLeft(anchor.getX());
                    anchorAutoShape.setTop(anchor.getY());
                    anchorAutoShape.setWidth(anchor.getWidth());
                    anchorAutoShape.setHeight(anchor.getHeight());

                    Element autoElement = createTextBoxElement(anchorAutoShape);
                    curSlide.appendChild(autoElement);
                    processParagraphs(autoElement, anchorAutoShape, slideNo);

                }
            } else if (child instanceof XSLFPictureShape) {
                XSLFPictureShape pictureShape = (XSLFPictureShape) child;
                Rectangle2D anchor = DrawShape.getAnchor(graphics, pictureShape);
                curSlide.appendChild(createImageDivElement(pictureShape, anchor));
            } else {
                ;
            }
        }
        graphics.setTransform(at2);
        graphics.setRenderingHint(Drawable.GROUP_TRANSFORM, tx0);
    }

    /**
     *
     * @param table
     * @param anchor
     * @return
     */
    private Element createTableElement(XSLFTable table, Rectangle2D anchor) {

        Element el = doc.createElement("table");
        el.setAttribute("id", "table_" + (tableSeq++));
        el.setAttribute("style", SlideHTMLExtractor.extractTableStyle(table, anchor));
        return el;
    }

    /**
     *
     * @param autoShape
     * @return
     */
    private Element createTextBoxElement(SlideAutoShape autoShape) {

        Element el = doc.createElement("div");
        el.setAttribute("style", SlideHTMLExtractor.extractTextBoxStyle(autoShape));
        return el;
    }

    /**
     *
     * @return
     */
    private Element createTextBoxElement(SlideTextShape textBox) {

        Element el = doc.createElement("div");
        el.setAttribute("class", "text");
        el.setAttribute("style", SlideHTMLExtractor.extractTextBoxStyle(textBox));
        return el;
    }

    /**
     *
     * @param paragraph
     * @param index
     * @return
     */
    private String getBulletText(TextParagraph<?, ?, ? extends TextRun> paragraph, int index) {
        String bulletText = null;

        if (paragraph.getBulletStyle() != null) {
            AutoNumberingScheme ans = paragraph.getBulletStyle().getAutoNumberingScheme();
            if (ans != null) {
                bulletText = ans.format(index);
            } else {
                bulletText = paragraph.getBulletStyle().getBulletCharacter();
            }
        }
        return bulletText;
    }
    /**
     *
     * @param paragraph
     * @param index
     * @return
     */
    private Element createBulletTextElement(TextParagraph<?, ?, ? extends TextRun> paragraph, String bulletText) {

        Element el = doc.createElement("span");
        el.setAttribute("style", SlideHTMLExtractor.extractBulletTextStyle(paragraph));
        Text text = doc.createTextNode(bulletText);
        el.appendChild(text);
        return el;
    }

    /**
     *
     * @param textRun
     * @param slideNo
     * @return
     */
    private Element createTextElement(TextRun textRun, int slideNo) {
        Element el = doc.createElement("span");
        el.setAttribute("class", "text");
        el.setAttribute("id", "r_" + (textSeq++));
        el.setAttribute("style", SlideHTMLExtractor.extractTextRunStyle(textRun));

        Text text = doc.createTextNode(textRun.getRawText().replace("‹#›", String.format("‹%s›", slideNo)));
        el.appendChild(text);
        return el;
    }

    /**
     * 
     * @param paragraph
     * @param parentHeight
     * @param isTextBox
     * @return 
     */
    private Element createTextLineElement(TextParagraph<?, ?, ? extends TextRun> paragraph, double parentHeight, boolean isTextBox) {
        Element el = doc.createElement("p");
        el.setAttribute("style", SlideHTMLExtractor.extractTextLineStyle(paragraph, parentHeight, isTextBox));

        return el;
    }

    /**
     *
     * @param pictureShape
     * @param anchor
     * @return
     */
    private Element createImageDivElement(PictureShape pictureShape, Rectangle2D anchor) {

        Element el = doc.createElement("div");
        el.setAttribute("style", SlideHTMLExtractor.extractImageDivStyle(pictureShape, anchor));
        el.appendChild(createImageElement(pictureShape.getPictureData()));

        return el;
    }

    /**
     *
     * @param anchorAutoShape
     * @param baos
     * @return
     */
    private Element createImageDivElement(SlideAutoShape anchorAutoShape, ByteArrayOutputStream baos) {

        Element el = doc.createElement("div");
        el.setAttribute("style", SlideHTMLExtractor.extractImageDivStyle(anchorAutoShape));
        el.appendChild(createImageElement(baos));

        return el;
    }

    /**
     *
     * @param pictureData
     * @return
     */
    private Element createImageElement(PictureData pictureData) {

        Element el = doc.createElement("img");
        el.setAttribute("id", "autoImage_" + (imageSeq++));
        String imgSrc = String.format("data:image/%s;base64,%s", pictureData.getType(), Base64.getEncoder().encodeToString(pictureData.getData()));
        if (!imgSrc.isEmpty()) {
            el.setAttribute("src", imgSrc);
        } else {
            el.setAttribute("src", "");
        }
        el.setAttribute("style", SlideHTMLExtractor.extractImageStyle());
        return el;
    }

    /**
     *
     * @param stream
     * @return
     */
    private Element createImageElement(ByteArrayOutputStream stream) {

        Element el = doc.createElement("img");
        String imgSrc = String.format("data:image/%s;base64,%s", IMAGE_FORMAT, Base64.getEncoder().encodeToString(stream.toByteArray()));
        if (!imgSrc.isEmpty()) {
            el.setAttribute("src", imgSrc);
        } else {
            el.setAttribute("src", "");
        }
        el.setAttribute("style", SlideHTMLExtractor.extractImageStyle());
        return el;
    }

    /**
     *
     * @param slide
     * @return
     */
    private Element createPageElement(XSLFSlide slide) {
        Element el = doc.createElement("div");
        el.setAttribute("id", "page_" + (slide.getSlideNumber()));
        el.setAttribute("class", "page");
        el.setAttribute("style", SlideHTMLExtractor.extractPageStyle(slide));
        return el;
    }

}
