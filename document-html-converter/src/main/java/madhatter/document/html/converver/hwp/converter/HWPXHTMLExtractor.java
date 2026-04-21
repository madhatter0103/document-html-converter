/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.converter;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.constant.HWPXConstant;
import madhatter.document.html.converver.hwp.model.HWPPageConfig;
import madhatter.document.html.converver.log.Log;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author madhatter
 */
public class HWPXHTMLExtractor {

    private static final String UNIT = "pt";
    private static final int SIZE_PER_PT = CommonConstant.SIZE_PER_PT.toInt();
    private static final int BORDER_SIZE_PER_PT = CommonConstant.BORDER_SIZE_PER_PT.toInt();
    private static final double MM_POINT = CommonConstant.MM_POINT.toDouble();
    private static final String SVGNS = CommonConstant.SVGNS.toString();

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

                style.append("line-height:").append(String.format("%.2f%s;", (double) (lineHeight) / SIZE_PER_PT, UNIT));

                if (isGSOSubList) {  //그리기 객체 하위 텍스트
                    style.append("top:").append(String.format("%.2f%s;", (double) (lineTop) / SIZE_PER_PT, UNIT));
                    style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft) / SIZE_PER_PT, UNIT));
                    style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                    style.append("height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
                } else {
                    if (isCellSubList) {
                       //2025.09.05 셀의 하위 문단인 경우 width가 셀에 있으므로 굳이 필요없어서 주석 처리함.(ex. 사업계획서_자율제안형1)
                        //style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                        style.append("min-height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
                    } else {
                        style.append("top:").append(String.format("%.2f%s;", (double) (lineTop + marginTop) / SIZE_PER_PT, UNIT));
                        style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft + pageConfig.getMarginLeft()) / SIZE_PER_PT, UNIT));
                        style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                        style.append("height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));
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
     * @param paragraphElement
     * @param paragraph
     * @param pageConfig
     */
    public static void extractDividedParagraphStyle(Element paragraphElement, Element paragraph, HWPPageConfig pageConfig) {

        StringBuilder style = new StringBuilder();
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

                style.append("position:absolute;");
                style.append("line-height:").append(String.format("%.2f%s;", (double) (lineHeight) / SIZE_PER_PT, UNIT));
                style.append("top:").append(String.format("%.2f%s;", (double) (marginTop) / SIZE_PER_PT, UNIT));
                style.append("left:").append(String.format("%.2f%s;", (double) (lineLeft + pageConfig.getMarginLeft()) / SIZE_PER_PT, UNIT));
                style.append("width:").append(String.format("%.2f%s;", (double) (lineWidth) / SIZE_PER_PT, UNIT));
                style.append("height:").append(String.format("%.2f%s;", (double) height / SIZE_PER_PT, UNIT));

                paragraphElement.setAttribute("top", String.format("%.2f", (double) (marginTop) / SIZE_PER_PT));
                paragraphElement.setAttribute("height", String.format("%.2f", (double) height / SIZE_PER_PT));
                paragraphElement.setAttribute("style", style.toString());

                break; //<hp:linesegarray>가 미주/각주때문에 여러개 오는 경우가 있음 
            }
        }
    }

    /**
     *
     * @param tableElement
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
     * @param tableNode
     * @param sizeType
     * @return
     */
    public static int extractTableCellPaddingSize(Element tableNode, String sizeType) {
        for (int i = 0; i < tableNode.getChildNodes().getLength(); i++) {
            Element tableProperty = (Element) tableNode.getChildNodes().item(i);
            if (tableProperty.getTagName().equalsIgnoreCase(HWPXConstant.IN_MARGIN.getValue())) {
                if (sizeType.equalsIgnoreCase("WIDTH")) {
                    return (int) (Double.parseDouble(tableProperty.getAttribute("left")) / SIZE_PER_PT)
                            + (int) (Double.parseDouble(tableProperty.getAttribute("right")) / SIZE_PER_PT);
                } else {
                    return (int) (Double.parseDouble(tableProperty.getAttribute("top")) / SIZE_PER_PT)
                            + (int) (Double.parseDouble(tableProperty.getAttribute("bottom")) / SIZE_PER_PT);
                }
            }

        }

        return 0;
    }

    /**
     *
     * @param tableProperty
     * @return
     */
    public static String extractTableCellPaddingStyle(Element tableProperty) {

        StringBuilder style = new StringBuilder();
        style.append(String.format("padding-top: %s%s;", (int) (Double.parseDouble(tableProperty.getAttribute("top")) / SIZE_PER_PT), UNIT));
        style.append(String.format("padding-bottom: %s%s;", (int) (Double.parseDouble(tableProperty.getAttribute("bottom")) / SIZE_PER_PT), UNIT));
        style.append(String.format("padding-left: %s%s;", (int) (Double.parseDouble(tableProperty.getAttribute("left")) / SIZE_PER_PT), UNIT));
        style.append(String.format("padding-right: %s%s;", (int) (Double.parseDouble(tableProperty.getAttribute("right")) / SIZE_PER_PT), UNIT));
        return style.toString();
    }

    /**
     *
     * @param lineNode
     * @return
     */
    public static String extractLineStyle(Element lineNode) {
        StringBuilder style = new StringBuilder();
        for (int i = 0; i < lineNode.getChildNodes().getLength(); i++) {
            Element line = (Element) lineNode.getChildNodes().item(i);

            if (line.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                style.append("background-color:").append(((Element) line).getAttribute("color")).append(";");
                style.append("opacity : 1;");
                style.append("border-style:").append(((Element) line).getAttribute("style")).append(";");

            } else if (line.getNodeName().equalsIgnoreCase(HWPXConstant.CURRENT_SIZE.getValue())) {
                style.append("width:").append(Double.parseDouble(line.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
                style.append("height:").append(HWPXHTMLExtractor.millimeterToPoint(line.getAttribute("height"))).append(UNIT).append(";");
            } else if (line.getNodeName().equalsIgnoreCase(HWPXConstant.SHADOW.getValue())) {
                style.append(HWPXHTMLExtractor.extractShadowStyle((Element) line, "box-shadow"));
            }
        }
        style.append("display: inline-block;");
        return style.toString();
    }

    /**
     *
     * @param borderProperty
     * @return
     */
    public static String extractBorderStyle(Element borderProperty) {
        StringBuilder style = new StringBuilder();

        for (int i = 0; i < borderProperty.getChildNodes().getLength(); i++) {
            Element detailStyle = (Element) borderProperty.getChildNodes().item(i);
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_SLASH.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    //대각선 상향 
                    NodeList diagonals = borderProperty.getElementsByTagName(HWPXConstant.HEADER_BORDER_DIAGONAL.getValue());
                    if (diagonals.getLength() == 1) {
                        String color = ((Element) diagonals.item(0)).getAttribute("color");
                        style.append(String.format("background: linear-gradient(to right bottom, white, white 48%%, %s 49%%, %s 51%%, white 52%%, white) !important;", color, color));
                    } else {
                        style.append("background: linear-gradient(to right bottom, white, white 48%, black 49%, black 51%, white 52%, white) !important;");
                    }
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_BACKSLASH.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    //대각선 하향
                    NodeList diagonals = borderProperty.getElementsByTagName(HWPXConstant.HEADER_BORDER_DIAGONAL.getValue());
                    if (diagonals.getLength() == 1) {
                        String color = ((Element) diagonals.item(0)).getAttribute("color");
                        style.append(String.format("background: linear-gradient(to right top, white, white 48%%, %s 49%%, %s 51%%, white 52%%, white) !important;", color, color));
                    } else {
                        style.append("background: linear-gradient(to right top, white, white 48%, black 49%, black 51%, white 52%, white) !important;");
                    }
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_LEFT.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    style.append(String.format("border-left: %s%s %s %s;", millimeterToPoint(detailStyle.getAttribute("width")), UNIT,
                            HWPXHTMLExtractor.getBorderType(detailStyle.getAttribute("type").toLowerCase()), detailStyle.getAttribute("color")));
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_RIGHT.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    style.append(String.format("border-right: %s%s %s %s;", millimeterToPoint(detailStyle.getAttribute("width")), UNIT,
                            HWPXHTMLExtractor.getBorderType(detailStyle.getAttribute("type").toLowerCase()), detailStyle.getAttribute("color")));
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_TOP.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    style.append(String.format("border-top: %s%s %s %s;", millimeterToPoint(detailStyle.getAttribute("width")), UNIT,
                            HWPXHTMLExtractor.getBorderType(detailStyle.getAttribute("type").toLowerCase()), detailStyle.getAttribute("color")));
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_BOTTOM.getValue())) {
                if (!detailStyle.getAttribute("type").equalsIgnoreCase("NONE")) {
                    style.append(String.format("border-bottom: %s%s %s %s;", millimeterToPoint(detailStyle.getAttribute("width")), UNIT,
                            HWPXHTMLExtractor.getBorderType(detailStyle.getAttribute("type").toLowerCase()), detailStyle.getAttribute("color")));
                }
            }
            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL.getValue())) {

                for (int j = 0; j < detailStyle.getChildNodes().getLength(); j++) {
                    if (detailStyle.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_GRADATION.getValue())) {

                        Element gradation = (Element) detailStyle.getChildNodes().item(j);
                        style.append(String.format("background-image: %s-gradient(%sdeg, ", gradation.getAttribute("type").toLowerCase(), gradation.getAttribute("angle")));
                        for (int k = 0; k < gradation.getChildNodes().getLength(); k++) {
                            if (gradation.getChildNodes().item(k).getNodeName().equalsIgnoreCase(HWPXConstant.COLOR.getValue())) {
                                if (k < gradation.getChildNodes().getLength() - 1) {
                                    style.append(String.format("%s, ", ((Element) gradation.getChildNodes().item(k)).getAttribute("value")));
                                } else {
                                    style.append(String.format("%s", ((Element) gradation.getChildNodes().item(k)).getAttribute("value")));
                                }
                            }
                        }
                        style.append(");");
                    }
                    if (detailStyle.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_WIN.getValue())) {
                        Element borderFill = (Element) detailStyle.getChildNodes().item(j);
                        style.append("background-color :").append(borderFill.getAttribute("faceColor")).append(";");
                    }
                }
            }
        }
        return style.toString();
    }

    /**
     *
     * @param paragraphHeading
     * @param bullets
     * @return
     */
    public static String extractParagraphBulletStyle(Element paragraphHeading, NodeList bullets) {
        StringBuilder style = new StringBuilder();

        int id = Integer.parseInt(paragraphHeading.getAttribute("idRef"));
        style.append("display: block;");
        for (int i = 0; i < bullets.getLength(); i++) {
            Element bullet = (Element) bullets.item(i);
            if (bullet.getAttribute("id") != null && Integer.parseInt(bullet.getAttribute("id")) == id) {
                StringBuilder bulletText = new StringBuilder();

                for (char c : bullet.getAttribute("char").toCharArray()) {
                    bulletText.append(String.format("\\%04X", (int) c));
                }
                style.append("content:").append(String.format("\"%s\"", bulletText.toString())).append(";");
                for (int j = 0; j < bullet.getChildNodes().getLength(); j++) {
                    Element paraHead = (Element) bullet.getChildNodes().item(j);
                    if (paraHead.getNodeName().equalsIgnoreCase(HWPXConstant.HAEDER_PARA_HEAD.getValue())) {
                        if (paraHead.getAttribute("align") != null) {
                            style.append("float:").append(paraHead.getAttribute("align")).append(";");
                        }
                    }
                }
            }

        }
        return style.toString();
    }

    /**
     *
     * @param paraPropertyElement
     * @return
     */
    public static String extractParaPropertyStyle(Element paraPropertyElement) {

        StringBuilder style = new StringBuilder();
        if (paraPropertyElement.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_PARA_ALIGN.getValue())) {
            style.append("vertical-align:");
            if (paraPropertyElement.getAttribute("vertical").equalsIgnoreCase("CENTER")) {
                style.append("middle;");
            } else if (paraPropertyElement.getAttribute("vertical").equalsIgnoreCase("BASELINE")) {
                style.append("baseline;");
            } else {
                style.append("baseline;");
            }
            style.append("text-align:").append(paraPropertyElement.getAttribute("horizontal").toLowerCase()).append(";");
        }
        if (paraPropertyElement.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER.getValue())) {

            style.append("margin-left:").append(Integer.parseInt(paraPropertyElement.getAttribute("offsetLeft")) / SIZE_PER_PT).append(UNIT).append(";");
            style.append("margin-right:").append(Integer.parseInt(paraPropertyElement.getAttribute("offsetRight")) / SIZE_PER_PT).append(UNIT).append(";");
            style.append("margin-top:").append(Integer.parseInt(paraPropertyElement.getAttribute("offsetTop")) / SIZE_PER_PT).append(UNIT).append(";");
            style.append("margin-bottom:").append(Integer.parseInt(paraPropertyElement.getAttribute("offsetBottom")) / SIZE_PER_PT).append(UNIT).append(";");
        }
        return style.toString();
    }

    /**
     *
     * @param charPropertyElement
     * @return
     */
    public static String extractCharPropertyStyle(Element charPropertyElement) {

        StringBuilder style = new StringBuilder();
        style.append("color:").append(charPropertyElement.getAttribute("textColor")).append(";");
        style.append("font-size:").append(Integer.parseInt(charPropertyElement.getAttribute("height")) / SIZE_PER_PT).append(UNIT).append(";");

        for (int i = 0; i < charPropertyElement.getChildNodes().getLength(); i++) {
            Element charProperty = (Element) charPropertyElement.getChildNodes().item(i);

            if (charProperty.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_BOLD.getValue())) {
                style.append("font-weight: bold;");
            }
//            if (detailStyle.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_SIZE.getValue())) {
//                style.append("font-size:").append(Integer.parseInt(detailStyle.getAttribute("hangul")) / BORDER_SIZE_PER_PT).append(UNIT).append(";");
//            }
            if (charProperty.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_UNDERLINE.getValue())
                    && !charProperty.getAttribute("type").equalsIgnoreCase("NONE")) {
                style.append(String.format("text-decoration:underline %s %s;", charProperty.getAttribute("shape"), charProperty.getAttribute("color")));
            }
            if (charProperty.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_STRIKE.getValue()) && !charProperty.getAttribute("shape").equalsIgnoreCase("NONE")) {
                style.append(String.format("text-decoration:line-through %s %s;", charProperty.getAttribute("shape"), charProperty.getAttribute("color")));
            }
            if (charProperty.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_OUTLINE.getValue()) && !charProperty.getAttribute("type").equalsIgnoreCase("NONE")) {
                style.append("outline:solid;");
            }
            if (charProperty.getTagName().equalsIgnoreCase(HWPXConstant.HEADER_CHAR_SHADOW.getValue())) {
                style.append(HWPXHTMLExtractor.extractShadowStyle(charProperty, "text-shadow"));
            }
        }
        return style.toString();
    }

    /**
     *
     * @param rectNode
     * @return
     */
    public static String extractRectStyle(Element rectNode) {

        StringBuilder rectStyle = new StringBuilder();
        for (int i = 0; i < rectNode.getChildNodes().getLength(); i++) {

            Element rectProperty = (Element) rectNode.getChildNodes().item(i);
            if (rectProperty.getNodeName().equalsIgnoreCase(HWPXConstant.CURRENT_SIZE.getValue())) {
                rectStyle.append(extractCurrentSize(rectProperty));
            }
            if (rectProperty.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                rectStyle.append(extractLineShapeStyle(rectProperty));
            }
            if (rectProperty.getNodeName().equalsIgnoreCase(HWPXConstant.SHADOW.getValue())) {
                rectStyle.append(extractShadowStyle(rectProperty, "box-shadow"));
            }
            if (rectProperty.getNodeName().equalsIgnoreCase(HWPXConstant.DRAW_TEXT.getValue())) {
                for (int j = 0; j < rectProperty.getChildNodes().getLength(); j++) {
                    Element drawText = (Element) rectProperty.getChildNodes().item(j);
                    if (drawText.getTagName().equalsIgnoreCase(HWPXConstant.TEXT_MARGIN.getValue())) {
                        rectStyle.append("margin-top:").append(Double.parseDouble(drawText.getAttribute("top")) / SIZE_PER_PT).append(UNIT).append(";");
                        rectStyle.append("margin-left:").append(Double.parseDouble(drawText.getAttribute("left")) / SIZE_PER_PT).append(UNIT).append(";");
                        rectStyle.append("margin-right:").append(Double.parseDouble(drawText.getAttribute("right")) / SIZE_PER_PT).append(UNIT).append(";");
                        rectStyle.append("margin-bottom:").append(Double.parseDouble(drawText.getAttribute("bottom")) / SIZE_PER_PT).append(UNIT).append(";");
                    }
                }
            }
        }
        rectStyle.append("display:inline-block;");
        return rectStyle.toString();
    }

    /**
     *
     * @param pagePrperty
     * @return
     */
    public static String extractPagePropertyStyle(Element pagePrperty) {
        StringBuilder pageStyle = new StringBuilder();
        double paddingTop = 0.0,  paddingBottom = 0.0;
        for (int i = 0; i < pagePrperty.getChildNodes().getLength(); i++) {
            Element margin = (Element) pagePrperty.getChildNodes().item(i);
            
            if (margin.getTagName().equalsIgnoreCase(HWPXConstant.HP_MARGIN.getValue())) {
                paddingTop = Double.parseDouble(margin.getAttribute("top")) + Integer.parseInt(margin.getAttribute("header"));
                paddingBottom = Double.parseDouble(margin.getAttribute("bottom")) + Integer.parseInt(margin.getAttribute("footer"));
                pageStyle.append(String.format("padding-top: %s%s;", (int) (paddingTop / SIZE_PER_PT), UNIT));
                pageStyle.append(String.format("padding-bottom: %s%s;", (int) (paddingBottom / SIZE_PER_PT), UNIT));
//                pageStyle.append(String.format("padding-left: %s%s;", (int) (Integer.parseInt(margin.getAttribute("left")) / SIZE_PER_PT), UNIT));
//                pageStyle.append(String.format("padding-right: %s%s;", (int) (Integer.parseInt(margin.getAttribute("right")) / SIZE_PER_PT), UNIT));
            }
        }
       
        pageStyle.append("width:").append(Double.parseDouble(pagePrperty.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
        //pageStyle.append("min-height:").append(Double.parseDouble(pagePrperty.getAttribute("height")) / SIZE_PER_PT).append(UNIT).append(";");
        pageStyle.append("min-height:").append((Double.parseDouble(pagePrperty.getAttribute("height")) - paddingTop - paddingBottom )/ SIZE_PER_PT).append(UNIT).append(";");

        return pageStyle.toString();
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
            //width, height
            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                style.append("width:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, UNIT));
                style.append("height:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("height")) / SIZE_PER_PT, UNIT));

                //top, left
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                if (!node.getAttribute("horzAlign").isEmpty()) {
                    style.append("text-align:").append(node.getAttribute("horzAlign")).append(";");
                    
                    //원래 short 사이즈가 정상이나 변환시에 가끔 overflow 발생하는듯 
                    if(node.getAttribute("vertOffset").length() > 5)
                        style.append("top:0").append(UNIT).append(";");
                    else
                        style.append("top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("vertOffset")) / SIZE_PER_PT, UNIT));
                        
                    if(node.getAttribute("horzOffset").length() > 5)
                        style.append("left:0").append(UNIT).append(";");
                    else
                        style.append("left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("horzOffset")) / SIZE_PER_PT, UNIT));
                    //margin
                } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.IN_MARGIN.getValue())) {
                    style.append("margin-left:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("left")) / SIZE_PER_PT, UNIT));
                    style.append("margin-right:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("right")) / SIZE_PER_PT, UNIT));
                    style.append("margin-top:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("top")) / SIZE_PER_PT, UNIT));
                    style.append("margin-bottom:").append(String.format("%.2f%s;", Double.parseDouble(node.getAttribute("bottom")) / SIZE_PER_PT, UNIT));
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
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    lineStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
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
                if (node.getAttribute("vertical").equalsIgnoreCase("1")) {
                    line.setAttribute("y1", String.format("%.2f", endPoint.y / SIZE_PER_PT));
                    line.setAttribute("y2", String.format("%.2f", startPoint.y / SIZE_PER_PT));
                } else {
                    line.setAttribute("y1", String.format("%.2f", startPoint.y / SIZE_PER_PT));
                    line.setAttribute("y2", String.format("%.2f", endPoint.y / SIZE_PER_PT));
                }

                if (node.getAttribute("horizontal").equalsIgnoreCase("1")) {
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
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_WIN.getValue())) {
                        rectStyle.append("fill:").append(((Element) node.getChildNodes().item(j)).getAttribute("faceColor")).append(";");
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    rectStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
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
        Point2D.Double ax1 = new Point2D.Double(0.0f, 0.0f), ax2 = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();

        arcStyle.append("fill: transparent;");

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
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    arcStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
                        arcStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }

            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s1", HWPXConstant.AX_POINT.getValue()))) {
                ax1.x = Double.parseDouble(node.getAttribute("x"));
                ax1.y = Double.parseDouble(node.getAttribute("y"));
            } else if (node.getNodeName().equalsIgnoreCase(String.format("%s2", HWPXConstant.AX_POINT.getValue()))) {
                ax2.x = Double.parseDouble(node.getAttribute("x"));
                ax2.y = Double.parseDouble(node.getAttribute("y"));
            }
        }
        //<path d="M10 10 C 20 20, 40 20, 50 10" stroke="black" fill="transparent"/>
        //M 시작점 A 시작점 컨트롤포인트 끝점, 시작점 ax2 끝점 ax1 
        arc.setAttribute("d", String.format("M %.2f %.2f C %.2f %.2f,%.2f %.2f,%.2f %.2f", ax2.x / SIZE_PER_PT, ax2.y / SIZE_PER_PT,
                ax2.x / SIZE_PER_PT, ax2.y / SIZE_PER_PT , ax2.x / SIZE_PER_PT, ax1.y / SIZE_PER_PT, ax1.x / SIZE_PER_PT, ax1.y / SIZE_PER_PT ));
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
        List<Point2D.Double> ax1s = new ArrayList<>(); 
        List<Point2D.Double> ax2s = new ArrayList<>(); 
        
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        StringBuilder transform = new StringBuilder();
        StringBuilder points = new StringBuilder();
        curveStyle.append("fill: transparent;");
        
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
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    curveStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
                        curveStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
                //제어점
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.SEGMENT.getValue())) {
                Point2D.Double ax1 = new Point2D.Double(Double.parseDouble(node.getAttribute("x1")), Double.parseDouble(node.getAttribute("y1")));
                Point2D.Double ax2 = new Point2D.Double(Double.parseDouble(node.getAttribute("x2")), Double.parseDouble(node.getAttribute("y2")));
                ax1s.add(ax1);
                ax2s.add(ax2);
            }
        }
        
        for (int i = 0; i < ax1s.size(); i++) {
            if (i == 0 && points.length() == 0) {
                points.append(String.format("M %.2f %.2f",
                        ax1s.get(i).x / SIZE_PER_PT, ax1s.get(i).y / SIZE_PER_PT));
                points.append(String.format(" C %.2f %.2f,%.2f %.2f,%.2f %.2f",
                        ax1s.get(i).x / SIZE_PER_PT, ax1s.get(i).y / SIZE_PER_PT,
                        ax2s.get(i).x / SIZE_PER_PT, ax2s.get(i).y / SIZE_PER_PT,
                        ax2s.get(i).x / SIZE_PER_PT, ax2s.get(i).y / SIZE_PER_PT));
            } else {
                points.append(String.format(",%.2f %.2f,%.2f %.2f,%.2f %.2f",
                        ax1s.get(i).x / SIZE_PER_PT, ax1s.get(i).y / SIZE_PER_PT,
                        ax2s.get(i).x / SIZE_PER_PT, ax2s.get(i).y / SIZE_PER_PT,
                        ax2s.get(i).x / SIZE_PER_PT, ax2s.get(i).y / SIZE_PER_PT));
            }

        }
        
        curve.setAttribute("d", points.toString());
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
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_WIN.getValue())) {
                        ellipseStyle.append("fill:").append(((Element) node.getChildNodes().item(j)).getAttribute("faceColor")).append(";");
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
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    ellipseStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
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
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    polygonStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
                        polygonStyle.append(String.format("stroke-dasharray:%.3f,%.3f;",
                                Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT, Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    }
                }
            } else if (node.getNodeName().startsWith(HWPXConstant.FILL_BRUSH.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_WIN.getValue())) {
                        polygonStyle.append("fill:").append(((Element) node.getChildNodes().item(j)).getAttribute("faceColor")).append(";");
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
     * @param doc
     * @param shape 
     */
    private static Element makePictureComponent(Document doc, Element shape) {

        Element picture = doc.createElementNS(SVGNS, "image");
        StringBuilder pictureStyle = new StringBuilder();
        Point2D.Double translatePoint = new Point2D.Double(0.0f, 0.0f);
        int rotationAngle = 0;
        double centerx = 0.0f, centery = 0.0f;
        double scalex = 1.0f, scaley = 1.0f;
        String binaryItemIDRef = "";
        StringBuilder transform = new StringBuilder();

        if (shape.getElementsByTagName(HWPXConstant.FILL_BRUSH.getValue()).getLength() == 0) {
            pictureStyle.append("fill-opacity: 0.0;");
        }
        for (int i = 0; i < shape.getChildNodes().getLength(); i++) {
            Element node = (Element) shape.getChildNodes().item(i);

            if (node.getNodeName().equalsIgnoreCase(HWPXConstant.FILL_BRUSH.getValue())) {
                for (int j = 0; j < node.getChildNodes().getLength(); j++) {
                    if (node.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.HEADER_BORDER_FILL_WIN.getValue())) {
                        pictureStyle.append("fill:").append(((Element) node.getChildNodes().item(j)).getAttribute("faceColor")).append(";");
                    }
                }
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.LINE_SHAPE.getValue())) {
                if (!node.getAttribute("style").equalsIgnoreCase("NONE")) { //0이  style=NONE 인듯
                    pictureStyle.append(String.format("stroke: %s; stroke-width:%.3f;",
                            node.getAttribute("color"),
                            Double.parseDouble(node.getAttribute("width")) / SIZE_PER_PT));
                    if (node.getAttribute("style").equalsIgnoreCase("DASH")) {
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
                
            } else if (node.getNodeName().equalsIgnoreCase(HWPXConstant.CONTENT_IMAGE.getValue())) {
                binaryItemIDRef = node.getAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue());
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
        picture.setAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue(), binaryItemIDRef);
        picture.setAttribute("transform", transform.toString());
        picture.setAttribute("style", pictureStyle.toString());
        
        return picture;
    }

    /**
     *
     * @param svg
     * @param groupElement
     * @param group
     */
    public static void makeGroupComponent(Element svg, Element groupElement, Element group) {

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
                groupElement.appendChild(makePictureComponent(svg.getOwnerDocument(), shape));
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makeLineComponent", e.getMessage());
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makeRectComponent", e.getMessage());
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makePolygonComponent", e.getMessage());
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makeEllipseComponent", e.getMessage());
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makeCurveComponent", e.getMessage());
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
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makeArcComponent", e.getMessage());
        }
    }

    /**
     *
     * @param imageNode
     * @return
     */
    public static String extractImageDivStyle(Element imageNode) {
        StringBuilder style = new StringBuilder();
        int translateX = 0, translateY = 0;

        for (int i = 0; i < imageNode.getChildNodes().getLength(); i++) {
            if (imageNode.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.SIZE.getValue())) {
                Element imageProperty = (Element) imageNode.getChildNodes().item(i);

                if (imageProperty.getAttribute("width") != null) {
                    style.append("width:").append(Integer.parseInt(imageProperty.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
                }
                if (imageProperty.getAttribute("height") != null) {
                    style.append("height:").append(Integer.parseInt(imageProperty.getAttribute("height")) / SIZE_PER_PT).append(UNIT).append(";");
                }

            } else if (imageNode.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.POS.getValue())) {
                Element imageProperty = (Element) imageNode.getChildNodes().item(i);

                if (imageProperty.getAttribute("vertRelTo") != null && imageProperty.getAttribute("vertRelTo").equalsIgnoreCase("PAPER")
                        || imageProperty.getAttribute("horzRelTo") != null && imageProperty.getAttribute("horzRelTo").equalsIgnoreCase("PAPER")) {
                    style.append("position:absolute;");
                } else {
                    style.append("position:relative;");
                }

                if (imageProperty.getAttribute("horzOffset") != null) {
                    if (!imageProperty.getAttribute("horzOffset").equalsIgnoreCase("0") && imageProperty.getAttribute("horzOffset").length() <= 5) {
                        style.append("left:").append(Integer.parseInt(imageProperty.getAttribute("horzOffset")) / SIZE_PER_PT).append(UNIT).append(";");
                    } else {
                        if (imageProperty.getAttribute("horzAlign") != null) {
                            style.append(String.format("left:%s%%;", getAlignValue(imageProperty.getAttribute("horzAlign"))));
                            translateX = getAlignValue(imageProperty.getAttribute("horzAlign"));
                        }
                    }
                }

                if (imageProperty.getAttribute("vertOffset") != null) {
                    if (!imageProperty.getAttribute("vertOffset").equalsIgnoreCase("0") && imageProperty.getAttribute("vertOffset").length() <= 5) {
                        style.append("top:").append(Integer.parseInt(imageProperty.getAttribute("vertOffset")) / SIZE_PER_PT).append(UNIT).append(";");
                    } else {
                        if (imageProperty.getAttribute("vertAlign") != null) {
                            style.append(String.format("top:%s%%;", getAlignValue(imageProperty.getAttribute("vertAlign"))));
                            translateY = getAlignValue(imageProperty.getAttribute("vertAlign"));
                        }
                    }
                }
                style.append(String.format("transform: translate(-%s%%, -%s%%);", translateX, translateY));
            }
        }
        return style.toString();
    }

    /**
     *
     * @param svg
     * @param picture
     */
    public static void makePictureComponent(Element svg, Element picture) {

        try {
            StringBuilder style = new StringBuilder();
            style.append("position: absolute;");
            double width = 0.0f, height = 0.0f, offsetx = 0.0f, offsety = 0.0f;

            for (int i = 0; i < picture.getChildNodes().getLength(); i++) {
                Element shape = (Element) picture.getChildNodes().item(i);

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
            Element pictureElement = makePictureComponent(svg.getOwnerDocument(), picture);
            svg.setAttribute("style", style.toString());
            svg.setAttribute("viewbox", String.format("%.2f %.2f %.2f %.2f", offsetx, offsety, width, height));
            svg.appendChild(pictureElement);

        } catch (Exception e) {
            Log.writeLog(Log.WARN, HWPXHTMLExtractor.class.toGenericString(), "makePictureComponent", e.getMessage());
        }
    }

    /**
     *
     * @return
     */
    public static String extractImageStyle() {
        StringBuilder style = new StringBuilder();
        style.append("width:100%;");
        style.append("object-fit:cover;");
        return style.toString();
    }

    /**
     *
     * @param shadow
     * @param type
     * @return
     */
    public static String extractShadowStyle(Element shadow, String type) {
        if (shadow.getAttribute("type").equalsIgnoreCase("NONE")) {
            return "";
        }
        StringBuilder style = new StringBuilder();
        style.append(String.format("%s: %s%s %s%s %s;", type,
                Integer.parseInt(shadow.getAttribute("offsetX")) / BORDER_SIZE_PER_PT, UNIT,
                Integer.parseInt(shadow.getAttribute("offsetY")) / BORDER_SIZE_PER_PT, UNIT,
                shadow.getAttribute("color")));

        return style.toString();
    }

    /**
     *
     * @param tab
     * @return
     */
    public static String extractTabStyle(Element tab) {
        StringBuilder tabStyle = new StringBuilder();
        float width = Integer.parseInt(tab.getAttribute("width")) / SIZE_PER_PT;

        tabStyle.append("display: block;");
        tabStyle.append("width:").append(width).append(UNIT).append(";");
        tabStyle.append("border-top:").append(getTabType(tab.getAttribute("type"))).append(";");
        tabStyle.append("margin-top:").append("2%;");

        return tabStyle.toString();
    }

    /**
     *
     * @param markPen
     * @return
     */
    public static String extractMarkPenStyle(Element markPen) {
        StringBuilder style = new StringBuilder();
        style.append("background-color:").append(markPen.getAttribute("color")).append(";");

        return style.toString();
    }

    /**
     *
     * @param currentSize
     * @return
     */
    public static String extractCurrentSize(Element currentSize) {

        StringBuilder style = new StringBuilder();
        style.append("width:").append(Integer.parseInt(currentSize.getAttribute("width")) / SIZE_PER_PT).append(UNIT).append(";");
        style.append("height:").append(Integer.parseInt(currentSize.getAttribute("height")) / SIZE_PER_PT).append(UNIT).append(";");

        return style.toString();
    }

    /**
     *
     * @param lineShape
     * @return
     */
    public static String extractLineShapeStyle(Element lineShape) {

        StringBuilder style = new StringBuilder();
        if (!lineShape.getAttribute("style").equalsIgnoreCase("NONE")) {
            style.append(String.format("border-style: %s%s %s %s;", millimeterToPoint(lineShape.getAttribute("width")), UNIT,
                    getBorderType(lineShape.getAttribute("type").toLowerCase()), lineShape.getAttribute("color")));
        }
        return style.toString();
    }

    /**
     *
     * @param lineSeg
     * @return
     */
    public static String extractLineSegStyle(Element lineSeg) {

        StringBuilder style = new StringBuilder();
        if (lineSeg.getAttribute("textheight") != null) {
            style.append("height:").append(Integer.parseInt(lineSeg.getAttribute("textheight")) / SIZE_PER_PT).append(UNIT).append(";");
        }
        if (lineSeg.getAttribute("horzsize") != null) {
            style.append("width:").append(Integer.parseInt(lineSeg.getAttribute("horzsize")) / SIZE_PER_PT).append(UNIT).append(";");
        }
        if (lineSeg.getAttribute("spacing") != null) {
            style.append("margin:").append(Integer.parseInt(lineSeg.getAttribute("spacing")) / SIZE_PER_PT).append(UNIT).append(";");
        }

//        if(lineSeg.getAttribute("textheight") == null && lineSeg.getAttribute("horzsize") == null && lineSeg.getAttribute("spacing") == null) {
//            style.append("height:").append(lineSeg.getP)
//        }
        style.append("display:block;");
        return style.toString();
    }

    /**
     *
     * @param row
     * @return
     */
    public static float getRowMaxHeight(Element row) {

        float maxRowHeight = 0.0f;
        for (int i = 0; i < row.getChildNodes().getLength(); i++) {
            if (row.getChildNodes().item(i).getNodeType() == Node.ELEMENT_NODE
                    && row.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL.getValue())) {

                Element cell = (Element) row.getChildNodes().item(i);
                for (int j = 0; j < cell.getChildNodes().getLength(); j++) {
                    if (cell.getChildNodes().item(j).getNodeName().equalsIgnoreCase(HWPXConstant.TABLE_CELL_SZ.getValue())) {
                        Element cellSz = (Element) cell.getChildNodes().item(j);
                        float height = Float.parseFloat(cellSz.getAttribute("height")) / SIZE_PER_PT;
                        if (height > maxRowHeight) {
                            maxRowHeight = height;
                        }
                    }
                }
            }
        }
        return maxRowHeight;
    }
    /**
     *
     * @param millimeter
     * @return
     */
    private static String millimeterToPoint(String millimeter) {

        if (millimeter.isEmpty()) {
            return "";
        }

        double mm = 0.0f;
        if (millimeter.contains("mm")) {
            mm = Double.parseDouble(millimeter.replaceAll(" ", "").replaceAll("mm", ""));
        } else {
            mm = Double.parseDouble(millimeter.replaceAll(" ", ""));
        }
        return String.format("%.2f", mm * MM_POINT * 2);
    }

    /**
     *
     * @param textFlow
     * @return
     */
    private static String getTextAlign(String textFlow) {

        switch (textFlow.toLowerCase()) {
            case "both_sides":
                return "center";

            default:
                return "center";
        }
    }

    /**
     *
     * @param type
     * @return
     */
    private static String getTabType(String type) {
        switch (type.toLowerCase()) {
            case "0":
            case "1":
                return "none";
            case "2":
            case "4":
            case "5":
            case "6":
                return "dashed";
            case "3":
            case "7":
                return "dotted";
            case "8":
                return "double";
            case "9":
                return "groove";
            case "10":
            case "11":
                return "ridge";
            default:
                return "solid";
        }
    }

    /**
     *
     * @param type
     * @return
     */
    private static String getBorderType(String type) {
        switch (type.toLowerCase()) {
            case "solid":
                return "solid";
            case "double_slim":
                return "double";

            default:
                return "solid";
        }
    }

    /**
     *
     * @param align
     * @return
     */
    private static int getAlignValue(String align) {
        switch (align.toUpperCase()) {
            case "CENTER":
                return 50;
            case "LEFT":
            case "TOP":
                return 0;
            case "RIGHT":
            case "BOTTOM":
                return 100;
            default:
                return 50;
        }
    }

}
