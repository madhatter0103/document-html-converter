/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.converter;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.constant.HWPXConstant;
import madhatter.document.html.converver.hwp.model.HWPNoteConfig;
import madhatter.document.html.converver.hwp.model.HWPPageConfig;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.util.CommonUtil;
import java.awt.geom.Point2D;
import org.apache.poi.util.LittleEndian;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author madhatter
 */
public class HWPHTMLExtractor {

    public static final String UNIT = "pt";
    private static final int SIZE_PER_PT = CommonConstant.SIZE_PER_PT.toInt();
    private static final double MM_POINT = CommonConstant.MM_POINT.toDouble();
    private static final String SVGNS = CommonConstant.SVGNS.toString();

    /**
     *
     * @param record
     * @return
     */
    public static String extractPageProperty(byte[] record) {
        StringBuilder pageStyle = new StringBuilder();
        //HWPUINT 1/7200 inch
        pageStyle.append("width:").append(LittleEndian.getUInt(record, 0) / SIZE_PER_PT).append(UNIT).append(";");
        pageStyle.append("min-height:").append(LittleEndian.getUInt(record, 4) / SIZE_PER_PT).append(UNIT).append(";");
        return pageStyle.toString();
    }

    /**
     *
     * @param paragraphElement
     * @param paragraph
     * @param prevLineHeight
     * @param pageConfig
     * @param isGSOSubList
     * @throws Exception
     */
    public static void extractParagraphStyle(Element paragraphElement, Element paragraph, int prevLineHeight, HWPPageConfig pageConfig, boolean isGSOSubList) throws Exception {
        StringBuilder style = new StringBuilder();
        NodeList lineSegArray = paragraph.getElementsByTagName(HWPXConstant.PARAGRAPH_LINE_SEG.getValue());
        Element lineSeg = lineSegArray.getLength() == 0 ? null : (Element) lineSegArray.item(0);

        long lineTop = lineSegArray.getLength() == 0 ? 0l : (lineSeg.getAttribute(HWPXConstant.VERTPOS.getValue()) == null ? 0l : Long.parseLong(lineSeg.getAttribute(HWPXConstant.VERTPOS.getValue())));
        long lineLeft = lineSegArray.getLength() == 0 ? 0l : (lineSeg.getAttribute(HWPXConstant.HORZPOS.getValue()) == null ? 0l : Long.parseLong(lineSeg.getAttribute(HWPXConstant.HORZPOS.getValue())));
        long lineWidth = lineSegArray.getLength() == 0 ? 0l : (lineSeg.getAttribute(HWPXConstant.HORZSIZE.getValue()) == null ? 0l : Long.parseLong(lineSeg.getAttribute(HWPXConstant.HORZSIZE.getValue())));
        long lineHeight = lineSegArray.getLength() == 0 ? 0l : (lineSeg.getAttribute(HWPXConstant.TEXT_HEIGHT.getValue()) == null ? 0l : Long.parseLong(lineSeg.getAttribute(HWPXConstant.TEXT_HEIGHT.getValue())));
        long marginTop = pageConfig.getMarginTop() == 0 ? pageConfig.getMarginHeader() : pageConfig.getMarginTop();
        style.append("position:absolute;");
        style.append("top:").append(String.format("%.2f%s;", (double) (lineTop + prevLineHeight + marginTop) / SIZE_PER_PT, UNIT));
        style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft + pageConfig.getMarginLeft()) / SIZE_PER_PT, UNIT));
        if (isGSOSubList) {
            style.append("min-width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
        } else {
            style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
        }
        style.append("line-height:").append(String.format("%.2f%s;", (double) (lineHeight) / SIZE_PER_PT, UNIT));

        paragraphElement.setAttribute("style", style.toString());

    }

    /**
     *
     * @param paragraphElement
     * @param paragraph
     * @param pageConfig
     * @param isGSOSubList
     * @param isCellSubList
     */
    public static void extractParagraphStyle(Element paragraphElement, Element paragraph, HWPPageConfig pageConfig, boolean isGSOSubList, boolean isCellSubList) {

        StringBuilder style = new StringBuilder();
        style.append("z-index:10;");
        for (int i = 0; i < paragraph.getChildNodes().getLength(); i++) {
            if (paragraph.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.PARAGRAPH_LINE_SEG_ARRAY.getValue())) {
                Element lineSegArray = (Element) paragraph.getChildNodes().item(i);

                long lineTop = 0l, lineLeft = 0l, lineWidth = 0l, lineHeight = 0l, height = 0l;
                long marginTop = pageConfig.getMarginTop() == 0 ? pageConfig.getMarginHeader() : pageConfig.getMarginTop();

                for (int j = 0; j < lineSegArray.getChildNodes().getLength(); j++) {
                    Element lineSeg = (Element) lineSegArray.getChildNodes().item(j);
                    if (j == 0) {
                        lineTop = Long.parseLong(lineSeg.getAttribute(HWPXConstant.VERTPOS.getValue()));
                        lineLeft = Long.parseLong(lineSeg.getAttribute(HWPXConstant.HORZPOS.getValue()));
                        lineWidth = Long.parseLong(lineSeg.getAttribute(HWPXConstant.HORZSIZE.getValue()));
                        lineHeight = Long.parseLong(lineSeg.getAttribute(HWPXConstant.TEXT_HEIGHT.getValue()));
                    }

                    height += Long.parseLong(lineSeg.getAttribute(HWPXConstant.VERTSIZE.getValue()));
                }
                if (isCellSubList) {
                    style.append("position:relative;");
                } else {
                    style.append("position:absolute;");
                }
                if (isGSOSubList) {  //그리기 객체 하위 텍스트
                    style.append("top:").append(String.format("%.2f%s;", (double) (lineTop) / SIZE_PER_PT, UNIT));
                    style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft) / SIZE_PER_PT, UNIT));
                    style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                    style.append("height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
                } else {
                    if (isCellSubList) {
                        style.append("min-height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
                    } else {
                        style.append("height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
                        style.append("top:").append(String.format("%.2f%s;", (double) (lineTop + marginTop) / SIZE_PER_PT, UNIT));
                        style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft + pageConfig.getMarginLeft()) / SIZE_PER_PT, UNIT));
                        style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                    }
                }
                paragraphElement.setAttribute("top", String.format("%.2f", (double) (lineTop + marginTop) / SIZE_PER_PT));
                paragraphElement.setAttribute("height", String.format("%.2f", (double) height / SIZE_PER_PT));

                paragraphElement.setAttribute("style", style.toString());

                break; //<hp:linesegarray>가 미주/각주때문에 여러개 오는 경우가 있음 
            }
        }
    }

    /**
     * 
     * @param element
     * @param noteConfig 
     */
    public static void extractPageFooterStyle(Element element, HWPPageConfig pageConfig, HWPNoteConfig noteConfig) {
        
        StringBuilder style = new StringBuilder();
        style.append("position:absolute;z-index:10;");
        double top = (double)(pageConfig.getHeight()-pageConfig.getMarginTop()-noteConfig.getLineMarginTop() -noteConfig.getLineMarginBottom() - noteConfig.getLineMarginSpace());
        style.append("top:").append(String.format("%.2f%s;", top / SIZE_PER_PT, UNIT));
        style.append("left:").append(String.format("%d%s;", (pageConfig.getMarginLeft()) / SIZE_PER_PT, UNIT));
        
        Element hr = element.getOwnerDocument().createElement("hr");
        element.appendChild(hr);
        StringBuilder hrStyle = new StringBuilder();
        hrStyle.append("border:").append(String.format("%s %s%s %s;", noteConfig.getLineType(), noteConfig.getLineLength() / SIZE_PER_PT, UNIT, noteConfig.getLineColor()));
        hrStyle.append("width:").append(String.format("%.2f%s;", ((double)pageConfig.getWidth() / 4.0) / SIZE_PER_PT, UNIT));
        
        hr.setAttribute("style", hrStyle.toString());
        element.setAttribute("style", style.toString());
    }
    /**
     * 
     * @param paragraphElement
     * @param paragraph
     * @param noteConfig 
     */
    public static void extractNoteParagraphStyle(Element paragraphElement, Element paragraph, HWPNoteConfig noteConfig) {
        StringBuilder style = new StringBuilder();
        style.append("z-index:10;");
        
        paragraphElement.setAttribute("style", style.toString());
    }
    
    /**
     *
     * @param tableElement
     * @param table
     * @return
     */
    public static String extractTableStyle(Element tableElement, Element table) {

        StringBuilder style = new StringBuilder();
        StringBuilder inMarginStyle = new StringBuilder();

        for (int i = 0; i < table.getChildNodes().getLength(); i++) {
            Element node = (Element) table.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));
                style.append("height:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));
                tableElement.setAttribute("height", String.format("%.2f", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT));
            }

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.OUT_MARGIN.getValue())) {
                style.append("margin-left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("left")) / SIZE_PER_PT, UNIT));
                style.append("margin-right:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("right")) / SIZE_PER_PT, UNIT));
                style.append("margin-top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("top")) / SIZE_PER_PT, UNIT));
                style.append("margin-bottom:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("bottom")) / SIZE_PER_PT, UNIT));
            }

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.IN_MARGIN.getValue())) {
                inMarginStyle.append("margin-left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("left")) / SIZE_PER_PT, UNIT));
                inMarginStyle.append("margin-right:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("right")) / SIZE_PER_PT, UNIT));
                inMarginStyle.append("margin-top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("top")) / SIZE_PER_PT, UNIT));
                inMarginStyle.append("margin-bottom:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("bottom")) / SIZE_PER_PT, UNIT));
            }
        }
        tableElement.setAttribute("inMargin", inMarginStyle.toString());
        return style.toString();
    }

    /**
     *
     * @param cellElement
     * @param cell
     * @param classStylePrefix
     * @return
     */
    public static String extractCellStyle(Element cellElement, Element cell, String classStylePrefix) {

        StringBuilder style = new StringBuilder();
        cellElement.setAttribute("class", classStylePrefix + "_" + "border_" + cell.getAttribute("borderFillIDRef"));
        for (int i = 0; i < cell.getChildNodes().getLength(); i++) {
            Element node = (Element) cell.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL_SZ.getValue())) {

                style.append("width:").append(Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
                style.append("min-height:").append(Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT).append(UNIT).append(";");
            }

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL_MARGIN.getValue())) {
                style.append(String.format("margin-top: %s%s;", (Integer.parseInt(node.getAttribute("top")) / SIZE_PER_PT), UNIT));
                style.append(String.format("margin-bottom: %s%s;", (Integer.parseInt(node.getAttribute("bottom")) / SIZE_PER_PT), UNIT));
                style.append(String.format("margin-left: %s%s;", (Integer.parseInt(node.getAttribute("left")) / SIZE_PER_PT), UNIT));
                style.append(String.format("margin-right: %s%s;", (Integer.parseInt(node.getAttribute("right")) / SIZE_PER_PT), UNIT));
            }

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL_SPAN.getValue())) {
                if (node.hasAttribute("colSpan") && Double.parseDouble(node.getAttribute("colSpan")) > 1) {
                    cellElement.setAttribute("colspan", node.getAttribute("colSpan"));
                }

                if (node.hasAttribute("rowSpan") && Double.parseDouble(node.getAttribute("rowSpan")) > 1) {
                    cellElement.setAttribute("rowSpan", node.getAttribute("rowSpan"));
                }
            }
        }
        return style.toString();
    }
    
    /**
     *
     * @param div
     * @param shape
     * @param pageConfig
     * @return
     */
    public static String extractGroupShapesTextDivStyle(Element div, Element shape, HWPPageConfig pageConfig) {

        StringBuilder style = new StringBuilder();
        style.append("z-index:10;");
        style.append("position:absolute;");

        //그룹 하위
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);
            //top, left
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        style.append("left:").append(String.format("%.2f%s;", Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT, UNIT));
                        style.append("top:").append(String.format("%.2f%s;", Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT, UNIT));
                    }
                }
                //size
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));

                if (Double.parseDouble(node.getAttribute("height")) < 100) {
                    style.append("height:").append(String.format("%.2f%s;", Double.valueOf(node.getAttribute("height")), UNIT));
                } else {
                    style.append("height:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));
                }
            }
        }
        return style.toString();
    }
    
    /**
     * 
     * @param shape
     * @return 
     */
    public static String extractCaptionTextDivStyle(Element shape) {

        StringBuilder style = new StringBuilder();
        style.append("z-index:10;");
        style.append("position:absolute;");

        style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));

        if (shape.hasAttribute("side")) {
            switch (shape.getAttribute("side").toUpperCase()) {
                case "BOTTOM":
                    style.append(String.format("bottom:%.2f%s;", -(Double.parseDouble(shape.getAttribute("gap")) / SIZE_PER_PT), UNIT));
                    break;
                case "TOP":
                    style.append(String.format("top:%.2f%s;", -(Double.parseDouble(shape.getAttribute("gap")) / SIZE_PER_PT), UNIT));
                    break;
                case "LEFT":
                    style.append(String.format("left:%.2f%s;", -(Double.parseDouble(shape.getAttribute("gap")) / SIZE_PER_PT), UNIT));
                    break;
                case "RIGHT":
                    style.append(String.format("right:%.2f%s;", -(Double.parseDouble(shape.getAttribute("gap")) / SIZE_PER_PT), UNIT));
                    break;
                default:
                    break;
            }
        }

        return style.toString();
    }

    /**
     *
     * @param div
     * @param shape
     * @param pageConfig
     * @return
     */
    public static String extractSVGDivStyle(Element div, Element shape, HWPPageConfig pageConfig) {

        StringBuilder style = new StringBuilder();
        style.append("position:absolute;");
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                if (!node.getAttribute("horzAlign").isEmpty()) {
                    style.append("text-align:").append(node.getAttribute("horzAlign")).append(";");
                }
                //size
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));

                if (Double.parseDouble(node.getAttribute("height")) < 100) {
                    style.append("height:").append(String.format("%.2f%s;", Double.valueOf(node.getAttribute("height")), UNIT));
                } else {
                    style.append("height:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));
                }
                //margin
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.IN_MARGIN.getValue())) {
                style.append("margin-left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("left")) / SIZE_PER_PT, UNIT));
                style.append("margin-right:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("right")) / SIZE_PER_PT, UNIT));
                style.append("margin-top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("top")) / SIZE_PER_PT, UNIT));
                style.append("margin-bottom:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("bottom")) / SIZE_PER_PT, UNIT));
            }
        }
        return style.toString();
    }

    /**
     *
     * @param div
     * @param shape
     * @param pageConfig
     * @return
     */
    public static String extractOleDivStyle(Element div, Element shape, HWPPageConfig pageConfig) {

        StringBuilder style = new StringBuilder();
        style.append("z-index:10;");
        style.append("border:2px dotted #464242;");

        String vertRelto = "";
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                vertRelto = node.getAttribute("vertRelTo");
            }
        }
        if (vertRelto.equalsIgnoreCase("PARA")) {
            style.append("position:relative;");
        } else {
            style.append("position:absolute;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            //top, left
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                if (node.hasAttribute("vertOffset") && node.hasAttribute("horzOffset")) {
                    style.append("top:").append(String.format("%.2f%s;", Double.valueOf(node.getAttribute("vertOffset")) / SIZE_PER_PT, UNIT));
                    style.append("left:").append(String.format("%.2f%s;", Double.valueOf(node.getAttribute("horzOffset")) / SIZE_PER_PT, UNIT));
                }
                if (!node.getAttribute("horzAlign").isEmpty()) {
                    style.append("text-align:").append(node.getAttribute("horzAlign")).append(";");
                }
                //size
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));

                if (Double.parseDouble(node.getAttribute("height")) < 100) {
                    style.append("height:").append(String.format("%.2f%s;", Double.valueOf(node.getAttribute("height")), UNIT));
                } else {
                    style.append("height:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));
                }
                //margin
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.IN_MARGIN.getValue())) {
                style.append("margin-left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("left")) / SIZE_PER_PT, UNIT));
                style.append("margin-right:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("right")) / SIZE_PER_PT, UNIT));
                style.append("margin-top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("top")) / SIZE_PER_PT, UNIT));
                style.append("margin-bottom:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("bottom")) / SIZE_PER_PT, UNIT));
            }
        }
        return style.toString();
    }
    
    
    /**
     * 
     * @param svg
     * @param groupElement
     * @param group
     * @param binaryItemIDRef 
     */
    public static void makeGroupComponent(Element svg, Element groupElement, Element group, int binaryItemIDRef) {

        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f, width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;
        StringBuilder transform = new StringBuilder();

        for (int i = 0; i < group.getChildNodes().getLength(); i++) {
            Element shape = (Element) group.getChildNodes().item(i);

            if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;
            } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                    if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) shape.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) shape.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                        offsetx = translatePoint.x / SIZE_PER_PT;
                        offsety = translatePoint.y / SIZE_PER_PT;

                    }
                }
            } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(shape.getAttribute("angle"));
                centerx = Double.parseDouble(shape.getAttribute("centerX"));
                centery = Double.parseDouble(shape.getAttribute("centerY"));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())) {
                groupElement.appendChild(makeLineComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())) {
                groupElement.appendChild(makeRectComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())) {
                groupElement.appendChild(makeArcComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())) {
                groupElement.appendChild(makeCurveComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())) {
                groupElement.appendChild(makeEllipseComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())) {
                groupElement.appendChild(makePolygonComponent(svg.getOwnerDocument(), shape));
            } else if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_PICTURE.getValue())) {
                groupElement.appendChild(makePictureComponent(svg.getOwnerDocument(), shape, binaryItemIDRef));
            }
        }

        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        groupElement.setAttribute("transform", transform.toString());
        svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
    }

    /**
     * 
     * @param svg
     * @param picture
     * @param binaryItemIDRef 
     */
    public static void makePictureComponent(Element svg, Element picture, int binaryItemIDRef) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;
            
            for (int i = 0; i < picture.getChildNodes().getLength(); i++) {
                Element shape = (Element) picture.getChildNodes().item(i);
                
                if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;
                    
                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }
            }
            Element pictureElement = makePictureComponent(svg.getOwnerDocument(), picture, binaryItemIDRef);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(pictureElement);

        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makePictureComponent", e.getMessage());
        }
    }

    /**
     * 
     * @param svg
     * @param line 
     */
    public static void makeLineComponent(Element svg, Element line) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;

            for (int i = 0; i < line.getChildNodes().getLength(); i++) {
                Element shape = (Element) line.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }

            }
            Element lineElement = makeLineComponent(svg.getOwnerDocument(), line);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(lineElement);

        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makeLineComponent", e.getMessage());
        }
    }

    /**
     * 
     * @param svg
     * @param rect 
     */
    public static void makeRectComponent(Element svg, Element rect) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;
            for (int i = 0; i < rect.getChildNodes().getLength(); i++) {
                Element shape = (Element) rect.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }

            }
            Element rectElement = makeRectComponent(svg.getOwnerDocument(), rect);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(rectElement);

        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makeRectComponent", e.getMessage());
        }
    }

    /**
     *
     * @param svg
     * @param arc
     */
    public static void makeArcComponent(Element svg, Element arc) {
        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;

            for (int i = 0; i < arc.getChildNodes().getLength(); i++) {
                Element shape = (Element) arc.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }
            }

            Element arcElement = makeArcComponent(svg.getOwnerDocument(), arc);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(arcElement);
        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makeArcComponent", e.getMessage());
        }
    }

    /**
     * 
     * @param svg
     * @param curve 
     */
    public static void makeCurveComponent(Element svg, Element curve) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;

            for (int i = 0; i < curve.getChildNodes().getLength(); i++) {
                Element shape = (Element) curve.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }

            }
            Element curveElement = makeCurveComponent(svg.getOwnerDocument(), curve);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(curveElement);
            
        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makeCurveComponent", e.getMessage());
        }
    }

    /**
     *
     * @param svg
     * @param ellipse
     */
    public static void makeEllipseComponent(Element svg, Element ellipse) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;

            for (int i = 0; i < ellipse.getChildNodes().getLength(); i++) {
                Element shape = (Element) ellipse.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }

            }
            Element ellipseElement = makeEllipseComponent(svg.getOwnerDocument(), ellipse);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(ellipseElement);
            
        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makeEllipseComponent", e.getMessage());
        }
    }

    /**
     * 
     * @param svg
     * @param polygon 
     */
    public static void makePolygonComponent(Element svg, Element polygon) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;
            for (int i = 0; i < polygon.getChildNodes().getLength(); i++) {
                Element shape = (Element) polygon.getChildNodes().item(i);

                if (shape.getNodeType() == Node.ELEMENT_NODE && shape.getNodeName().equalsIgnoreCase(HWPXConstant.ORIGINAL_SIZE.getValue())) {
                    svg.setAttribute("width", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT, UNIT));
                    width = Double.parseDouble(shape.getAttribute("width")) / SIZE_PER_PT;
                    svg.setAttribute("height", String.format("%.2f%s", Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT, UNIT));
                    height = Double.parseDouble(shape.getAttribute("height")) / SIZE_PER_PT;

                } else if (shape.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                    for (int j = 0; j < shape.getChildNodes().getLength(); j++) {
                        if (shape.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                            Element translateMatrix = (Element) shape.getChildNodes().item(j);
                            offsetx = Double.parseDouble(translateMatrix.getAttribute("e3")) / SIZE_PER_PT;
                            offsety = Double.parseDouble(translateMatrix.getAttribute("e6")) / SIZE_PER_PT;
                        }
                    }
                }

            }
            Element polygonElement = makePolygonComponent(svg.getOwnerDocument(), polygon);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(polygonElement);

        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPHTMLExtractor.class.toGenericString(), "makePolygonComponent", e.getMessage());
        }
    }

    /**
     *
     * @param svg
     * @param oleElement
     * @param ole
     */
    public static void makeOleComponent(Element svg, Element oleElement, Element ole) {
        StringBuilder style = new StringBuilder();
        StringBuilder oleStyle = new StringBuilder();

        CommonUtil.printDomNode(ole);
        style.append("position: absolute;");
        if (ole.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            oleStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < ole.getChildNodes().getLength(); i++) {
            Element node = (Element) ole.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                style.append(String.format("transform-origin: %.2f%s %.2f%s;",
                        Double.parseDouble(node.getAttribute("centerX")) / SIZE_PER_PT, UNIT,
                        Double.parseDouble(node.getAttribute("centerY")) / SIZE_PER_PT, UNIT));
                style.append(String.format("transform:rotate(%sdeg);", node.getAttribute("angle")));

            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                oleStyle.append("fill:").append(node.getAttribute("color")).append(";");

            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                oleStyle.append(String.format("stroke: black; stroke-width:2pt;"));
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.CURRENT_SIZE.getValue())) {
                oleElement.setAttribute("x", "0");
                oleElement.setAttribute("y", "0");
                oleElement.setAttribute("width", String.format("%.2f%s", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));
                oleElement.setAttribute("height", String.format("%.2f%s", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));
            }
        }

        svg.setAttribute("style", style.toString());
        oleElement.setAttribute("style", oleStyle.toString());
    }

    /**
     * 
     * @param doc
     * @param shape
     * @param binaryItemIDRef
     * @return 
     */
    private static Element makePictureComponent(Document doc, Element shape, int binaryItemIDRef) {

        Element picture = doc.createElementNS(SVGNS, "image");
        StringBuilder pictureStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();
        
        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            pictureStyle.append("fill-opacity: 0.0;");
        }
        
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                pictureStyle.append("fill:").append(node.getAttribute("color")).append(";");
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    pictureStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) { //DASH의 값은??
                        pictureStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
                //point
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));
            }
 
        }
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        picture.setAttribute("width", "100%");
        picture.setAttribute("height", "100%");
        picture.setAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue(), String.valueOf(binaryItemIDRef));
        picture.setAttribute("transform", transform.toString());
        picture.setAttribute("style", pictureStyle.toString());
        
        return picture;
    }
    
    /**
     * 
     * @param doc
     * @param shape
     * @return 
     */
    private static Element makeLineComponent(Document doc, Element shape) {
        
        Element line = doc.createElementNS(SVGNS, "line");
        StringBuilder lineStyle = new StringBuilder();
        Point2D.Double startPoint = new Point2D.Double(0.0f, 0.0f), endPoint = new Point2D.Double(0.0f, 0.0f);
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();

        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            if (shape.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.START_POINT.getValue())) {
                startPoint = new Point2D.Double(Double.parseDouble(((Element) shape.getChildNodes().item(i)).getAttribute("x")),
                        Double.parseDouble(((Element) shape.getChildNodes().item(i)).getAttribute("y")));
            } else if (shape.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.END_POINT.getValue())) {
                endPoint = new Point2D.Double(Double.parseDouble(((Element) shape.getChildNodes().item(i)).getAttribute("x")),
                        Double.parseDouble(((Element) shape.getChildNodes().item(i)).getAttribute("y")));
            }
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                //라인은 스타일이 0인 경우도 display
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { 
                    lineStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) { //DASH의 값은??
                        lineStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));

            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FLIP.getValue())) {
                if (node.getAttribute("vertical").equalsIgnoreCase("TRUE")) {
                    line.setAttribute("y1", String.format("%.2f", endPoint.y / SIZE_PER_PT));
                    line.setAttribute("y2", String.format("%.2f", startPoint.y / SIZE_PER_PT));
                } else {
                    line.setAttribute("y1", String.format("%.2f", startPoint.y / SIZE_PER_PT));
                    line.setAttribute("y2", String.format("%.2f", endPoint.y / SIZE_PER_PT));
                }

                if (node.getAttribute("horizontal").equalsIgnoreCase("TRUE")) {
                    line.setAttribute("x1", String.format("%.2f", endPoint.x / SIZE_PER_PT));
                    line.setAttribute("x2", String.format("%.2f", startPoint.x / SIZE_PER_PT));
                } else {
                    line.setAttribute("x1", String.format("%.2f", startPoint.x / SIZE_PER_PT));
                    line.setAttribute("x2", String.format("%.2f", endPoint.x / SIZE_PER_PT));
                }
            }
        }
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        line.setAttribute("transform", transform.toString());
        line.setAttribute("style", lineStyle.toString());
        
        return line;
    }
    
    
    /**
     *
     * @param doc
     * @param shape
     * @return
     */
    private static Element makeRectComponent(Document doc, Element shape) {

        Element rect = doc.createElementNS(SVGNS, "rect");
        StringBuilder rectStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();

        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            rectStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                rectStyle.append("fill:").append(node.getAttribute("color")).append(";");
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    rectStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) {
                        rectStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
                //point
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));
            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s0", HWPXConstant.POINT.getValue()))) {
                rect.setAttribute("x", String.format("%.2f", Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT));
                rect.setAttribute("y", String.format("%.2f", Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT));
            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s2", HWPXConstant.POINT.getValue()))) {
                rect.setAttribute("width", String.format("%.2f", Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT));
                rect.setAttribute("height", String.format("%.2f", Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT));
            }
        }
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        rect.setAttribute("transform", transform.toString());
        rect.setAttribute("style", rectStyle.toString());
        return rect;
    }
    
    /**
     * 
     * @param doc
     * @param shape
     * @return 
     */
    private static Element makeArcComponent(Document doc, Element shape) {
        Element arc = doc.createElementNS(SVGNS, "path");
        StringBuilder arcStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();
        String pathRotation = "", pathCenter = "", ax1y = "", ax2x = "";

        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            arcStyle.append("fill-opacity: 0.0;");
        }

        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) arc.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                pathRotation = String.format("A %.2f %.2f %s 1 %s ",
                        Double.parseDouble(node.getAttribute("centerX")) / SIZE_PER_PT,
                        Double.parseDouble(node.getAttribute("centerY")) / SIZE_PER_PT,
                        node.getAttribute("angle"),
                        Integer.parseInt(node.getAttribute("angle")) == 0 ? 1 : 0);
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));

            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                arcStyle.append("fill:").append(node.getAttribute("color")).append(";");
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    arcStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) {
                        arcStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.CENTER_POINT.getValue())) {
                pathCenter = String.format("M %.2f %.2f ",
                        Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT,
                        Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT);

            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s1", HWPXConstant.AX_POINT.getValue()))) {
                ax1y = node.getAttribute("y");
            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s2", HWPXConstant.AX_POINT.getValue()))) {
                ax2x = node.getAttribute("x");
            }
        }
        arc.setAttribute("d", String.format("%s%s%s %s", pathCenter, pathRotation,
                Double.parseDouble(ax2x) / SIZE_PER_PT, Double.parseDouble(ax1y) / SIZE_PER_PT));
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        arc.setAttribute("transform", transform.toString());
        arc.setAttribute("style", arcStyle.toString());
        return arc;
    }
    
    /**
     *
     * @param doc
     * @param shape
     * @return
     */
    private static Element makeCurveComponent(Document doc, Element shape) {
        Element curve = doc.createElementNS(SVGNS, "path");
        StringBuilder curveStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();
        StringBuilder points = new StringBuilder();
        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            curveStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                curveStyle.append("fill:").append(node.getAttribute("color")).append(";");
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    curveStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) {
                        curveStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
                //제어점
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SEGMENT.getValue())) {
                points.append(String.format("C %.2f %.2f %.2f %.2f ", Double.parseDouble(node.getAttribute("x1")) / SIZE_PER_PT,
                        Double.parseDouble(node.getAttribute("y1")) / SIZE_PER_PT,
                        Double.parseDouble(node.getAttribute("x2")) / SIZE_PER_PT,
                        Double.parseDouble(node.getAttribute("y2")) / SIZE_PER_PT));
            }
        }

        curve.setAttribute("d", String.format("M %.2f %.2f %s", 0.0, 0.0, points.toString()));
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        curve.setAttribute("transform", transform.toString());
        curve.setAttribute("style", curveStyle.toString());
        return curve;
    }
    
    /**
     *
     * @param doc
     * @param shape
     * @return
     */
    private static Element makeEllipseComponent(Document doc, Element shape) {

        //CommonUtil.printDomNode(shape);
        Element ellipse = doc.createElementNS(SVGNS, "ellipse");
        StringBuilder ellipseStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();

        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            ellipseStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                ellipseStyle.append("fill:").append(node.getAttribute("color")).append(";");
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    ellipseStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) {
                        ellipseStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.CENTER_POINT.getValue())) {
                ellipse.setAttribute("cx", String.format("%.2f", Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT));
                ellipse.setAttribute("cy", String.format("%.2f", Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT));

            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s1", HWPXConstant.AX_POINT.getValue()))) {
                ellipse.setAttribute("rx", String.format("%.2f", Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT));

            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s2", HWPXConstant.AX_POINT.getValue()))) {
                ellipse.setAttribute("ry", String.format("%.2f", Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT));
            }
        }
        //Scaling -> Rotation -> Translation  
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        ellipse.setAttribute("transform", transform.toString());
        ellipse.setAttribute("style", ellipseStyle.toString());

        return ellipse;
    }
    
    /**
     *
     * @param doc
     * @param shape
     * @return
     */
    private static Element makePolygonComponent(Document doc, Element shape) {

        Element polygon = doc.createElementNS(SVGNS, "polygon");
        StringBuilder points = new StringBuilder();
        StringBuilder polygonStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();

        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            polygonStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("color").equalsIgnoreCase("#FFFFFF")) { //0이  style=NONE 인듯
                    polygonStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("1")) {
                        polygonStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
            } else if (node.getNodeName().startsWith(HWPXConstant.FILL_BRUSH.getValue())) {
                polygonStyle.append("fill:").append(node.getAttribute("color")).append(";");
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.RENDERING_INFO.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.SCALE_MATRIX.getValue())) {
                        Element scaleMatrix = (Element) node.getChildNodes().item(j);
                        scalex = scalex * Double.parseDouble(scaleMatrix.getAttribute("e1"));
                        scaley = scaley * Double.parseDouble(scaleMatrix.getAttribute("e5"));
                    } else if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TRANSLATE_MATRIX.getValue())) {
                        Element translateMatrix = (Element) node.getChildNodes().item(j);
                        translatePoint = new Point2D.Double(Double.parseDouble(translateMatrix.getAttribute("e3")),
                                Double.parseDouble(translateMatrix.getAttribute("e6")));
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.ROTATION_INFO.getValue())) {
                rotationAngle = Integer.parseInt(node.getAttribute("angle"));
                centerx = Double.parseDouble(node.getAttribute("centerX"));
                centery = Double.parseDouble(node.getAttribute("centerY"));
            } else if (node.getNodeName().startsWith(HWPXConstant.POINT.getValue())) {
                points.append(String.format("%.2f,%.2f ",
                        Double.parseDouble(node.getAttribute("x")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("y")) / SIZE_PER_PT));
            }
        }
        polygon.setAttribute("points", points.deleteCharAt(points.length() - 1).toString());
        polygon.setAttribute("style", polygonStyle.toString());
        //translate depends on angle
        if (rotationAngle > 180) { //240??? 
            transform.append(String.format("translate(%.2f,%.2f) ", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        if (rotationAngle != 0) {
            transform.append(String.format("translate(%.2f,%.2f) rotate(%d) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, rotationAngle, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("rotate(%d) ", rotationAngle));
        }
        if (scalex != 0.0f || scaley != 0.0f) {
            transform.append(String.format("translate(%.2f,%.2f) scale(%s, %s) translate(%.2f,%.2f) ",
                    centerx / SIZE_PER_PT, centery / SIZE_PER_PT, scalex, scaley, -(centerx / SIZE_PER_PT), -(centery / SIZE_PER_PT)));
        } else {
            transform.append(String.format("scale(%s, %s) ", scalex, scaley));
        }
        if (rotationAngle < 180) {
            transform.append(String.format("translate(%.2f,%.2f)", translatePoint.x / SIZE_PER_PT, translatePoint.y / SIZE_PER_PT));
        }
        polygon.setAttribute("transform", transform.toString());
        return polygon;
    }
    /**
     *
     * @param tab
     * @return
     */
    public static String extractTab(Element tab) {

        StringBuilder tabStyle = new StringBuilder();
        tabStyle.append("display: block;");
        tabStyle.append("width:").append(Double.parseDouble(tab.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
        tabStyle.append("border-top:").append(getTabType(Integer.parseInt(tab.getAttribute("type")))).append(";");
        tabStyle.append("margin-top:").append("2%;");

        return tabStyle.toString();
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getRGBColor(int value) {

        int b = ((value >> 16) & 0xff);
        int g = ((value >> 8) & 0xff);
        int r = ((value) & 0xff);
//        float a = ((value >> 24) & 0xff) / 255;

        return String.format("#%02X%02X%02X", r, g, b);
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getBoderType(byte value) {
        switch (value) {
            case 0:
                return "initial";
            case 1:
                return "inset";
            case 2:
                return "outset";
            default:
                return "initial";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getBoderType(int value) {
        switch (value) {
            case 0:
                return "none";
            case 1:
                return "solid";
            case 2:
                return "dotted";
            case 3:
            case 4:
            case 5:
            case 6:
                return "dashed";
            case 7:
            case 8:
                return "double";
            case 9:
                return "groove";
            case 10:
            case 11:
                return "ridge";
            default:
                return "solid";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getBoderThickness(int value) {

        switch (value) {
            case 0:
                return String.format("%.2f", 0.1 * MM_POINT * 2);
            case 1:
                return String.format("%.2f", 0.12 * MM_POINT * 2);
            case 2:
                return String.format("%.2f", 0.15 * MM_POINT * 2);
            case 3:
                return String.format("%.2f", 0.2 * MM_POINT * 2);
            case 4:
                return String.format("%.2f", 0.25 * MM_POINT * 2);
            case 5:
                return String.format("%.2f", 0.3 * MM_POINT * 2);
            case 6:
                return String.format("%.2f", 0.4 * MM_POINT * 2);
            case 7:
                return String.format("%.2f", 0.5 * MM_POINT * 2);
            case 8:
                return String.format("%.2f", 0.6 * MM_POINT * 2);
            case 9:
                return String.format("%.2f", 0.7 * MM_POINT * 2);
            case 10:
                return String.format("%.2f", 1.0 * MM_POINT * 2);
            case 11:
                return String.format("%.2f", 1.5 * MM_POINT * 2);
            case 12:
                return String.format("%.2f", 2.0 * MM_POINT * 2);
            case 13:
                return String.format("%.2f", 3.0 * MM_POINT * 2);
            case 14:
                return String.format("%.2f", 4.0 * MM_POINT * 2);
            case 15:
                return String.format("%.2f", 5.0 * MM_POINT * 2);
            default:
                return String.format("%.2f", 0.1 * MM_POINT * 2);
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getUnderLineType(int value) {
        switch (value) {
            case 0:
                return "solid";
            case 1:
            case 2:
            case 6:
                return "dotted";
            case 3:
            case 4:
            case 5:
                return "dashed";
            case 7:
            case 8:
            case 9:
            case 10:
                return "double";
            case 11:
            case 12:
                return "wavy";
            default:
                return "solid";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getOutLineType(int value) {
        switch (value) {
            case 0:
                return "none";
            case 1:
                return "solid";
            case 2:
                return "dotted";
            case 3:
                return "thick solid";
            case 4:
            case 5:
            case 6:
                return "dashed";
            default:
                return "none";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getTextAlign(int value) {
        switch (value) {
            case 1:
                return "left";
            case 2:
                return "right";
            case 3:
                return "center";
            case 0:
            case 4:
            case 5:
            default:
                return "justify";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    public static String getVerticalAlign(int value) {
        switch (value) {
            case 0:
                return "baseline";
            case 1:
                return "super";
            case 2:
                return "middle";
            case 3:
            default:
                return "bottom";
        }
    }

    /**
     *
     * @param type
     * @return
     */
    private static String getTabType(int type) {
        switch (type) {
            case 0:
            case 1:
                return "none";
            case 2:
            case 4:
            case 5:
            case 6:
                return "dashed";
            case 3:
            case 7:
                return "dotted";
            case 8:
                return "double";
            case 9:
                return "groove";
            case 10:
            case 11:
                return "ridge";
            default:
                return "solid";
        }
    }
}
