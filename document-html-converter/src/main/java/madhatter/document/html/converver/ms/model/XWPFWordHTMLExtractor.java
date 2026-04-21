/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import madhatter.document.html.converver.constant.CommonConstant;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.Borders;
import static org.apache.poi.xwpf.usermodel.Borders.DASHED;
import static org.apache.poi.xwpf.usermodel.Borders.DASH_DOT_STROKED;
import static org.apache.poi.xwpf.usermodel.Borders.DASH_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.DOTTED;
import static org.apache.poi.xwpf.usermodel.Borders.DOT_DASH;
import static org.apache.poi.xwpf.usermodel.Borders.DOT_DOT_DASH;
import static org.apache.poi.xwpf.usermodel.Borders.DOUBLE;
import static org.apache.poi.xwpf.usermodel.Borders.DOUBLE_WAVE;
import static org.apache.poi.xwpf.usermodel.Borders.SINGLE;
import static org.apache.poi.xwpf.usermodel.Borders.THICK;
import static org.apache.poi.xwpf.usermodel.Borders.THICK_THIN_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THICK_THIN_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THICK_THIN_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_THIN_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_THIN_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THIN_THICK_THIN_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.Borders.THREE_D_EMBOSS;
import static org.apache.poi.xwpf.usermodel.Borders.THREE_D_ENGRAVE;
import static org.apache.poi.xwpf.usermodel.Borders.TRIPLE;
import static org.apache.poi.xwpf.usermodel.Borders.WAVE;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASH;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASHED_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASH_DOT_DOT_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASH_DOT_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASH_LONG;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DASH_LONG_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DOTTED;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DOTTED_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DOT_DASH;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DOT_DOT_DASH;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.DOUBLE;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.NONE;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.SINGLE;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.THICK;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.WAVE;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.WAVY_DOUBLE;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.WAVY_HEAVY;
import static org.apache.poi.xwpf.usermodel.UnderlinePatterns.WORDS;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DASHED;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DASH_DOT_STROKED;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DASH_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DOTTED;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DOT_DASH;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DOT_DOT_DASH;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DOUBLE;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.DOUBLE_WAVE;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.SINGLE;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THICK;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THICK_THIN_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THICK_THIN_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THICK_THIN_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_THIN_LARGE_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_THIN_MEDIUM_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THIN_THICK_THIN_SMALL_GAP;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THREE_D_EMBOSS;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.THREE_D_ENGRAVE;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.TRIPLE;
import static org.apache.poi.xwpf.usermodel.XWPFTable.XWPFBorderType.WAVE;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.SimpleValue;
import org.openxmlformats.schemas.drawingml.x2006.main.CTShapeProperties;
import org.openxmlformats.schemas.drawingml.x2006.spreadsheetDrawing.CTDrawing;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author madhatter
 */
public class XWPFWordHTMLExtractor {

    public static final float TWIPS_PER_INCH = CommonConstant.TWIPS_PER_INCH.toFloat();
    public static final int TWIPS_PER_PT = CommonConstant.TWIPS_PER_PT.toInt();
    public static final int BORDER_SIZE_PER_PT = CommonConstant.BORDER_SIZE_PER_PT.toInt();
    public static final String UNIT = "pt";

    /**
     *
     * @param ctSectPr
     * @return
     */
    public static String extractPageStyle(CTSectPr ctSectPr) {
        StringBuilder style = new StringBuilder();

        if (ctSectPr.isSetPgSz()) {
            style.append(String.format("width:%s%s;", (((SimpleValue) ctSectPr.getPgSz().xgetW()).getIntValue() / TWIPS_PER_PT), UNIT));
            style.append(String.format("min-height:%s%s;", (((SimpleValue) ctSectPr.getPgSz().xgetH()).getIntValue() / TWIPS_PER_PT), UNIT));
        }

        if (ctSectPr.isSetPgMar()) {
            style.append(String.format("padding-left:%s%s;", (((SimpleValue) ctSectPr.getPgMar().xgetLeft()).getIntValue() / TWIPS_PER_PT), UNIT));
            style.append(String.format("padding-right:%s%s;", (((SimpleValue) ctSectPr.getPgMar().xgetRight()).getIntValue() / TWIPS_PER_PT), UNIT));
            style.append(String.format("padding-top:%s%s;", (((SimpleValue) ctSectPr.getPgMar().xgetTop()).getIntValue() / TWIPS_PER_PT), UNIT));
            style.append(String.format("padding-bottom:%s%s;", (((SimpleValue) ctSectPr.getPgMar().xgetBottom()).getIntValue() / TWIPS_PER_PT), UNIT));
            //margin값이 있긴 하지만 공간이 벌어지므로 padding만 사용
        }
        return style.toString();
    }

    /**
     *
     * @param paragraph
     * @param isTextBox
     * @return
     */
    public static String extractParagraphStyle(XWPFParagraph paragraph, boolean isTextBox) {

        //http://officeopenxml.com/WPstyleParStyles.php
        StringBuilder style = new StringBuilder();
        if (paragraph.getFirstLineIndent() > 0) {
            style.append(String.format("text-indent:%s%s;", paragraph.getFirstLineIndent() / TWIPS_PER_PT, UNIT));
        }
        if (paragraph.getIndentFromLeft() > 0) {
            style.append(String.format("margin-left:%s%s;", paragraph.getIndentFromLeft() / TWIPS_PER_PT, UNIT));
        }
        if (paragraph.getIndentFromRight() > 0) {
            style.append(String.format("margin-right:%s%s;", paragraph.getIndentFromRight() / TWIPS_PER_PT, UNIT));
        }
        if (paragraph.getSpacingBefore() > 0) {
            style.append(String.format("margin-top:%s%s;", paragraph.getSpacingBefore() / TWIPS_PER_PT, UNIT));
        }
        if (paragraph.getSpacingAfter() > 0) {
            style.append(String.format("margin-bottom:%s%s;", paragraph.getSpacingAfter() / TWIPS_PER_PT, UNIT));
        } else {
            style.append("margin-bottom:0;");
        }

        style.append(String.format("text-align:%s;", getJustification(paragraph.getFontAlignment())));

        //empty paragraph
        if (paragraph.getParagraphText().isEmpty() || paragraph.getRuns().isEmpty()) {
            if (!paragraph.getRuns().isEmpty()) {
                style.append(String.format("height:%s;", paragraph.getRuns().get(0).getFontSizeAsDouble())).append(UNIT).append(";");
            } else {
                if (paragraph.getCTP().getPPr().getRPr() != null && paragraph.getCTP().getPPr().getRPr().getSzArray().length > 0) {
                    style.append(String.format("height:%s%s;", Integer.parseInt(paragraph.getCTP().getPPr().getRPr().getSzArray(0).xgetVal().getStringValue()) / 2, UNIT));
                } else {
                    style.append("height:1.5rem;");
                }
            }
        }
//        if(paragraph.isWordWrap())
//            sb.append("white-space:pre-wrap;");
//        style.append(String.format("border-top:%s;", getBorderStyle(paragraph.getBorderTop())));
//        style.append(String.format("border-left:%s;", getBorderStyle(paragraph.getBorderLeft())));
//        style.append(String.format("border-right:%s;", getBorderStyle(paragraph.getBorderRight())));
//        style.append(String.format("border-bottom:%s;", getBorderStyle(paragraph.getBorderBottom())));
        return style.toString();
    }

    /**
     *
     * @param ctDrawing
     * @return
     */
    public static String extractTextBoxStyle(CTDrawing ctDrawing) {
        StringBuilder style = new StringBuilder();

        String color = null;
        String borderType = null;
        Node node = ctDrawing.getDomNode();
        for (int i = 0; i < node.getChildNodes().getLength(); i++) {
            Element child = (Element) node.getChildNodes().item(i);

            NodeList nodeList = child.getElementsByTagName("a:ln");
            for (int j = 0; j < nodeList.getLength(); j++) {
                Element ln = (Element) nodeList.item(j);
                if (ln.getAttribute("w") != null) {
                    NodeList clr = ln.getElementsByTagName("a:srgbClr");
                    for (int k = 0; k < clr.getLength(); k++) {
                        Element clrElement = (Element) clr.item(k);
                        if (clrElement.getAttribute("val") != null) {
                            color = clrElement.getAttribute("val");
                        }
                    }

                    NodeList dash = ln.getElementsByTagName("a:prstDash");
                    for (int k = 0; k < dash.getLength(); k++) {
                        Element dahsElement = (Element) dash.item(k);
                        if (dahsElement.getAttribute("val") != null) {
                            borderType = dahsElement.getAttribute("val");
                        }
                    }
                    if (color == null) {
                        color = "000000";
                    }
                    style.append(String.format("border: %3f%s #%s %s;", Units.toPoints(Long.parseLong(ln.getAttribute("w"))), UNIT, color, getBorderStyle(borderType)));
                }
            }

            nodeList = child.getElementsByTagName("wps:spPr");
            for (int j = 0; j < nodeList.getLength(); j++) {
                Element spPr = (Element) nodeList.item(j);
                for (int k = 0; k < spPr.getChildNodes().getLength(); k++) {
                    if (spPr.getChildNodes().item(k).getNodeName().equalsIgnoreCase("a:solidFill")) {
                        for (int l = 0; l < spPr.getChildNodes().item(k).getChildNodes().getLength(); l++) {
                            Element clrElement = (Element) spPr.getChildNodes().item(k).getChildNodes().item(l);
                            if (clrElement.getAttribute("val") != null && clrElement.getParentNode().getParentNode() != null
                                    && isChildNodeContained(clrElement.getParentNode().getParentNode().getChildNodes(), "a:prstGeom")) {
                                style.append("background-color:#").append(clrElement.getAttribute("val")).append(";");
                            }
                        }
                    }
                }
            }
        }
        return style.toString();
    }

    /**
     *
     * @param run
     * @return
     */
    public static String extractParagraphRunStyle(XWPFRun run) {
        StringBuilder style = new StringBuilder();

        //http://officeopenxml.com/WPtextFormatting.php
        //https://github.com/opensagres/xdocreport/blob/master/thirdparties-extension/fr.opensagres.poi.xwpf.converter.core/src/main/java/fr/opensagres/poi/xwpf/converter/core/openxmlformats/OpenXMlFormatsVisitor.java#L271
        if (run.getFontName() != null) {
            style.append("font-family:").append(run.getFontName()).append(";");
        }
        if (run.getFontSizeAsDouble() != null) {
            style.append("font-size:").append(run.getFontSizeAsDouble()).append(UNIT).append(";");
        }
        if (run.isBold()) {
            style.append("font-weight:bold;");
        }
        if (run.isItalic()) {
            style.append("font-style:italic;");
        }
        if (run.isCapitalized()) {
            style.append("text-transform: uppercase;");
        }
        if (run.isStrikeThrough()) {
            style.append("text-decoration: line-through;");
        }
        if (run.isDoubleStrikeThrough()) {
            style.append("text-decoration: line-through double;");
        }
        if (run.getColor() != null) {
            if (!run.getColor().equalsIgnoreCase("auto")) {
                style.append("color:#").append(run.getColor()).append(";");
            } else {
                style.append("color:#").append("000000").append(";");
            }
        }
        if (run.getUnderline() != null) {
            style.append("text-decoration-line:").append(getUnderLineStyle(run.getUnderline())).append(";");
            if (run.getUnderlineColor() != null) {
                if (run.getUnderlineColor().equalsIgnoreCase("auto")) {
                    style.append("text-decoration-color:#").append("000000").append(";");
                } else {
                    style.append("text-decoration-color:#").append(run.getUnderlineColor()).append(";");
                }
            }
        }
        if (run.getVerticalAlignment() != null) {
            style.append("vertical-align:").append(getVerticalAlignmentStyle(run.getVerticalAlignment().intValue())).append(";");
        }
        return style.toString();
    }

    /**
     *
     * @param table
     * @return
     */
    public static String extractTableStyle(XWPFTable table) {
        StringBuilder style = new StringBuilder();

        if (table.getWidth() > 0) {
            style.append("margin:auto;");
            style.append("width:").append(table.getWidth() / TWIPS_PER_PT).append(UNIT).append(";");
        } else {
            style.append("margin:auto;width:100%;");
        }
        return style.toString();
    }

    /**
     *
     * @param table
     * @param tableNo
     * @return
     */
    public static String extractTableStyle(XWPFTable table, int tableNo) {
        StringBuilder style = new StringBuilder();

        //top border
        if (table.getTopBorderSize() > 0) {
            style.append("border-top:").append(String.format("%f%s", (float) table.getTopBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getTopBorderColor() != null) {
                if (!table.getTopBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getTopBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getTopBorderType())).append(";");
        } else {
            style.append("border-top:1").append(UNIT).append(" #000000 solid;");
        }

        if (table.getTopBorderSpace() > 0) {
            style.append(String.format("margin-top:%f%s;", (float) table.getTopBorderSpace() / BORDER_SIZE_PER_PT, UNIT));
        }

        //bottom border
        if (table.getBottomBorderSize() > 0) {
            style.append("border-bottom:").append(String.format("%f%s", (float) table.getBottomBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getBottomBorderColor() != null) {
                if (!table.getBottomBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getBottomBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getBottomBorderType())).append(";");
        } else {
            style.append("border-bottom:1").append(UNIT).append(" #000000 solid;");
        }

        if (table.getBottomBorderSpace() > 0) {
            style.append(String.format("margin-bottom:%f%s;", (float) table.getBottomBorderSpace() / BORDER_SIZE_PER_PT, UNIT));
        }

        //left border
        if (table.getLeftBorderSize() > 0) {
            style.append("border-left:").append(String.format("%f%s", (float) table.getLeftBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getLeftBorderColor() != null) {
                if (!table.getLeftBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getLeftBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getLeftBorderType())).append(";");
        } else {
            style.append("border-left:1").append(UNIT).append(" #000000 solid;");
        }
        if (table.getLeftBorderSpace() > 0) {
            style.append(String.format("margin-left:%f%s;", (float) table.getLeftBorderSpace() / BORDER_SIZE_PER_PT, UNIT));
        }

        //right border
        if (table.getRightBorderSize() > 0) {
            style.append("border-right:").append(String.format("%f%s", (float) table.getRightBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getRightBorderColor() != null) {
                if (!table.getRightBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getRightBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getRightBorderType())).append(";");
        } else {
            style.append("border-right:1").append(UNIT).append(" #000000 solid;");
        }

        if (table.getRightBorderSpace() > 0) {
            style.append(String.format("margin-right:%f%s;", (float) table.getRightBorderSpace() / BORDER_SIZE_PER_PT, UNIT));
        }

        style.append("display:table;");
        return style.toString();
    }

    /**
     *
     * @param tableRow
     * @return
     */
    public static String extractTableRowStyle(XWPFTableRow tableRow) {
        StringBuilder style = new StringBuilder();
        if (tableRow.getHeight() > 0) {
            style.append("height:").append(tableRow.getHeight() / TWIPS_PER_PT).append(UNIT).append(";");
        }
        return style.toString();
    }

    /**
     *
     * @param tableCell
     * @return
     */
    public static String extractTableCellStyle(XWPFTableCell tableCell) {
        StringBuilder style = new StringBuilder();
        
        if (tableCell.getWidthDecimal() != 0.0f && tableCell.getWidth() > 0) {
            style.append("width:").append(tableCell.getWidth() / TWIPS_PER_PT).append(UNIT).append(";");
        }
        if (tableCell.getColor() != null && !tableCell.getColor().equalsIgnoreCase("auto")) {
            style.append("color:#").append(tableCell.getColor()).append(";");
        }

        if (tableCell.getCTTc().isSetTcPr() && tableCell.getCTTc().getTcPr().isSetShd()) {
            String fillColor = tableCell.getCTTc().getTcPr().getShd().xgetFill().getStringValue();
            if (!fillColor.equalsIgnoreCase("auto")) {
                style.append("background-color:#").append(fillColor).append(";");
            }
        }

        //borders
        if (tableCell.getCTTc().isSetTcPr() && tableCell.getCTTc().getTcPr().isSetTcBorders()) {
            if (tableCell.getCTTc().getTcPr().getTcBorders().isSetLeft() && tableCell.getCTTc().getTcPr().getTcBorders().getLeft() != null) {
                CTBorder left = tableCell.getCTTc().getTcPr().getTcBorders().getLeft();
                if (!left.xgetVal().isNil() && left.xgetSz() != null && left.xgetColor() != null) {
                    style.append(String.format("border-left:%s%s #%s %s;", (Float.parseFloat(left.xgetSz().getStringValue()) / BORDER_SIZE_PER_PT), UNIT,
                            left.xgetColor().getStringValue().equalsIgnoreCase("auto") ? "000000" : left.xgetColor().getStringValue(),
                            getBorderStyle(left.xgetVal().getStringValue())));
                }
            }
            if (tableCell.getCTTc().getTcPr().getTcBorders().isSetLeft() && tableCell.getCTTc().getTcPr().getTcBorders().getRight() != null) {
                CTBorder right = tableCell.getCTTc().getTcPr().getTcBorders().getRight();
                if (!right.xgetVal().isNil() && right.xgetSz() != null && right.xgetColor() != null) {
                    style.append(String.format("border-right:%s%s #%s %s;", (Float.parseFloat(right.xgetSz().getStringValue()) / BORDER_SIZE_PER_PT), UNIT,
                            right.xgetColor().getStringValue().equalsIgnoreCase("auto") ? "000000" : right.xgetColor().getStringValue(),
                            getBorderStyle(right.xgetVal().getStringValue())));
                }
            }
            if (tableCell.getCTTc().getTcPr().getTcBorders().isSetLeft() && tableCell.getCTTc().getTcPr().getTcBorders().getBottom() != null) {
                CTBorder bottom = tableCell.getCTTc().getTcPr().getTcBorders().getBottom();
                if (!bottom.xgetVal().isNil() && bottom.xgetSz() != null && bottom.xgetColor() != null) {
                    style.append(String.format("border-bottom:%s%s #%s %s;", (Float.parseFloat(bottom.xgetSz().getStringValue()) / BORDER_SIZE_PER_PT), UNIT,
                            bottom.xgetColor().getStringValue().equalsIgnoreCase("auto") ? "000000" : bottom.xgetColor().getStringValue(),
                            getBorderStyle(bottom.xgetVal().getStringValue())));
                }
            }
            if (tableCell.getCTTc().getTcPr().getTcBorders().isSetLeft() && tableCell.getCTTc().getTcPr().getTcBorders().getTop() != null) {
                CTBorder top = tableCell.getCTTc().getTcPr().getTcBorders().getTop();
                if (!top.xgetVal().isNil() && top.xgetSz() != null && top.xgetColor() != null) {
                    style.append(String.format("border-top:%s%s #%s %s;", (Float.parseFloat(top.xgetSz().getStringValue()) / BORDER_SIZE_PER_PT), UNIT,
                            top.xgetColor().getStringValue().equalsIgnoreCase("auto") ? "000000" : top.xgetColor().getStringValue(),
                            getBorderStyle(top.xgetVal().getStringValue())));
                }
            }
        }
        style.append("display:table-cell;");
        return style.toString();
    }

    /**
     *
     * @param table
     * @return
     */
    public static String extractTableCellStyle(XWPFTable table) {
        StringBuilder style = new StringBuilder();

        //h border
        if (table.getInsideHBorderSize() > 0) {
            style.append("border-bottom:").append(String.format("%f%s", (float) table.getInsideHBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getInsideHBorderColor() != null) {
                if (!table.getInsideHBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getInsideHBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getInsideHBorderType())).append(";");
        } else {
            style.append("border-bottom:1").append(UNIT).append(" #000000 solid;");
        }
        //v border
        if (table.getInsideVBorderSize() > 0) {
            style.append("border-left:").append(String.format("%f%s", (float) table.getInsideVBorderSize() / BORDER_SIZE_PER_PT, UNIT));
            if (table.getInsideVBorderColor() != null) {
                if (!table.getInsideVBorderColor().equalsIgnoreCase("auto")) {
                    style.append(" #").append(table.getInsideVBorderColor());
                } else {
                    style.append(" #000000");
                }
            }
            style.append(" ").append(getBorderStyle(table.getInsideVBorderType())).append(";");
        } else {
            style.append("border-left:1").append(UNIT).append(" #000000 solid;");
        }

        //margin
        if (table.getCellMarginTop() > 0) {
            style.append("maring-top:").append((float) table.getCellMarginTop() / BORDER_SIZE_PER_PT).append(UNIT).append(";");
        }
        if (table.getCellMarginBottom() > 0) {
            style.append("maring-bottom:").append((float) table.getCellMarginBottom() / BORDER_SIZE_PER_PT).append(UNIT).append(";");
        }
        if (table.getCellMarginLeft() > 0) {
            style.append("maring-left:").append((float) table.getCellMarginLeft() / BORDER_SIZE_PER_PT).append(UNIT).append(";");
        }
        if (table.getCellMarginRight() > 0) {
            style.append("maring-bottom:").append((float) table.getCellMarginRight() / BORDER_SIZE_PER_PT).append(UNIT).append(";");
        }

        if (table.getCTTbl().getTblPr().getTblW().getW().toString().equalsIgnoreCase("0")) {
            style.append("width:100%;");
        }
        return style.toString();
    }

    /**
     *
     * @param objectStyle
     * @return
     */
    public static String extractImageDivStyle(String objectStyle) {
        StringBuilder style = new StringBuilder();
        style.append(objectStyle);
        style.append("position: absolute;margin: auto;");

        return style.toString();
    }

    /**
     * 
     * @param properties
     * @return 
     */
    public static String extractImageDivStyle(CTShapeProperties properties) {
        StringBuilder style = new StringBuilder();
       if(properties.isSetXfrm() && properties.getXfrm().isSetExt()) {
           style.append("width:").append((int)Units.toPoints(properties.getXfrm().getExt().getCx())).append(UNIT).append(";");
           style.append("height:").append((int)Units.toPoints(properties.getXfrm().getExt().getCy())).append(UNIT).append(";");
       }
        style.append("margin: auto;");

        return style.toString();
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
     * @param style
     * @return
     */
    public static String extractStyle(XWPFStyle style) {

        StringBuilder sb = new StringBuilder();
        if (style.getCTStyle() != null && style.getCTStyle().getPPr() != null && style.getCTStyle().getPPr().getJc() != null) {
            sb.append(String.format("text-align:%s;", getJustification(style.getCTStyle().getPPr().getJc().getVal().intValue())));
        } else {
            sb.append("text-align:left;");
        }

        return style.toString();
    }

    /**
     *
     * @param nodeList
     * @param chileNodeName
     * @return
     */
    private static boolean isChildNodeContained(NodeList nodeList, String chileNodeName) {

        for (int i = 0; i < nodeList.getLength(); i++) {
            if (nodeList.item(i).getNodeName().equalsIgnoreCase(chileNodeName)) {
                return true;
            }
        }

        return false;
    }

    /**
     *
     * @param patterns
     * @return
     */
    private static String getUnderLineStyle(UnderlinePatterns patterns) {
        if (patterns != null) {
            switch (patterns) {

                case SINGLE: //공백 포함, 한줄
                case WORDS:  //공백빼고 단어만, 한줄 
                case DOUBLE: //공백 포함, 두줄
                case THICK: //공백 포함, 두꺼운 한줄
                case DOTTED: //공백포함, 점 모양
                case DOTTED_HEAVY: //공백포함, 두꺼운 점모양
                case DASH: //공백포함, 파선
                case DASHED_HEAVY:
                case DASH_LONG:
                case DASH_LONG_HEAVY:
                case DOT_DASH:
                case DASH_DOT_HEAVY:
                case DOT_DOT_DASH:
                case DASH_DOT_DOT_HEAVY:
                case WAVE:
                case WAVY_HEAVY:
                case WAVY_DOUBLE:
                    return "underline";
                case NONE:
                default:
                    return "none";
            }
        } else {
            return "none";
        }
    }

    /**
     *
     * @param value
     * @return
     */
    private static String getJustification(int value) {
        switch (value) {
            case 1:
                return "start";
            case 2:
                return "center";
            case 3:
                return "end";
            case 4:
                return "justify";
            case 11:
                return "left";
            case 12:
                return "right";
            default:
                return "left";
        }
    }

    /**
     *
     * @param verticalAlign
     * @return
     */
    private static String getVerticalAlignmentStyle(int verticalAlign) {
        switch (verticalAlign) {
            case 1:
                return "baseline";
            case 2:
                return "super";
            case 3:
                return "sub";
            default:
                return "baseline";
        }

    }

    /**
     *
     * @param val
     * @return
     */
    private static String getBorderStyle(String val) {

        if (val == null) {
            return "solid";
        }

        switch (val) {
            case "sysDot":
            case "dotted":
                return "dotted";

            case "double":
                return "double";

            case "single":
            default:
                return "solid";
        }
    }

    /**
     *
     * @param borders
     * @return
     */
    private static String getBorderStyle(Borders borders) {

        if (borders != null) {
            switch (borders) {
                case DOUBLE:
                case TRIPLE:
                case THIN_THICK_SMALL_GAP:
                case THICK_THIN_SMALL_GAP:
                case THIN_THICK_THIN_SMALL_GAP:
                case THIN_THICK_MEDIUM_GAP:
                case THICK_THIN_MEDIUM_GAP:
                case THIN_THICK_THIN_MEDIUM_GAP:
                case THIN_THICK_LARGE_GAP:
                case THICK_THIN_LARGE_GAP:
                case THIN_THICK_THIN_LARGE_GAP:
                case DOUBLE_WAVE:
                    return "double";
                case DOTTED:
                case DOT_DOT_DASH:
                    return "dotted";
                case DASHED:
                case DOT_DASH:
                case DASH_SMALL_GAP:
                case DASH_DOT_STROKED:
                    return "dashed";
                case THREE_D_EMBOSS:
                    return "ridge";
                case THREE_D_ENGRAVE:
                    return "grooved";
                //case DOUBLE: //hailine
                case SINGLE:
                case THICK:
                case WAVE:
                default:
                    return "solid";
            }

        } else {
            return "solid";
        }

    }

    /**
     *
     * @param borders
     * @return
     */
    private static String getBorderStyle(XWPFTable.XWPFBorderType borderType) {

        if (borderType != null) {
            switch (borderType) {
                case DOUBLE:
                case TRIPLE:
                case THIN_THICK_SMALL_GAP:
                case THICK_THIN_SMALL_GAP:
                case THIN_THICK_THIN_SMALL_GAP:
                case THIN_THICK_MEDIUM_GAP:
                case THICK_THIN_MEDIUM_GAP:
                case THIN_THICK_THIN_MEDIUM_GAP:
                case THIN_THICK_LARGE_GAP:
                case THICK_THIN_LARGE_GAP:
                case THIN_THICK_THIN_LARGE_GAP:
                case DOUBLE_WAVE:
                    return "double";
                case DOTTED:
                case DOT_DOT_DASH:
                    return "dotted";
                case DASHED:
                case DOT_DASH:
                case DASH_SMALL_GAP:
                case DASH_DOT_STROKED:
                    return "dashed";
                case THREE_D_EMBOSS:
                    return "ridge";
                case THREE_D_ENGRAVE:
                    return "grooved";
                //case DOUBLE: //hailine
                case SINGLE:
                case THICK:
                case WAVE:
                default:
                    return "solid";
            }

        } else {
            return "solid";
        }

    }
}
