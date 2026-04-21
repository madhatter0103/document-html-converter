/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import madhatter.document.html.converver.constant.CommonConstant;
import java.awt.Color;
import java.awt.geom.Rectangle2D;
import org.apache.poi.hslf.usermodel.HSLFAutoShape;
import org.apache.poi.hslf.usermodel.HSLFSlide;
import org.apache.poi.hslf.usermodel.HSLFTableCell;
import org.apache.poi.sl.usermodel.PaintStyle;
import org.apache.poi.sl.usermodel.PictureShape;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.sl.usermodel.Slide;
import org.apache.poi.sl.usermodel.StrokeStyle;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.DASH;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.DASH_DOT;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.DOT;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.LG_DASH;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.LG_DASH_DOT;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.SOLID;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.SYS_DASH;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.SYS_DASH_DOT;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.SYS_DASH_DOT_DOT;
import static org.apache.poi.sl.usermodel.StrokeStyle.LineDash.SYS_DOT;
import org.apache.poi.sl.usermodel.TableCell;
import org.apache.poi.sl.usermodel.TableShape;
import org.apache.poi.sl.usermodel.TextParagraph;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.CENTER;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.DIST;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.JUSTIFY;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.JUSTIFY_LOW;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.LEFT;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.RIGHT;
import static org.apache.poi.sl.usermodel.TextParagraph.TextAlign.THAI_DIST;
import org.apache.poi.sl.usermodel.TextRun;
import org.apache.poi.xslf.usermodel.XSLFAutoShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTableCell;

/**
 *
 * @author madhatter
 */
public class SlideHTMLExtractor {

    private static final String UNIT = "px";
    private static final int SIZE_PER_PT = CommonConstant.SIZE_PER_PT.toInt();

    /**
     *
     * @param slide
     * @return
     */
    public static String extractPageStyle(Slide slide) {
        StringBuilder style = new StringBuilder();

        style.append("width:").append(slide.getSlideShow().getPageSize().width).append(UNIT).append(";");
        style.append("height:").append(slide.getSlideShow().getPageSize().height).append(UNIT).append(";");
        if (slide instanceof HSLFSlide) {
            style.append("background-color:").append(colorString(((HSLFSlide) slide).getBackground().getFill().getForegroundColor())).append(";");

        } else if (slide instanceof XSLFSlide) {
            style.append("background-color:").append(colorString(((XSLFSlide) slide).getBackground().getFillColor())).append(";");
        }
        //style.append("scale: 0.9;");

        return style.toString();
    }

    /**
     *
     * @param slideTextShape
     * @return
     */
    public static String extractTextBoxStyle(SlideTextShape slideTextShape) {
        StringBuilder style = new StringBuilder();

        style.append("left:").append((int) slideTextShape.getLeft()).append(UNIT).append(';');
        style.append("top:").append((int) slideTextShape.getTop()).append(UNIT).append(';');
        style.append("width:").append((int) slideTextShape.getWidth()).append(UNIT).append(';');
        style.append("height:").append((int) slideTextShape.getHeight()).append(UNIT).append(';');

        if (slideTextShape.getTextBox().getFillColor() != null) {
            style.append("background-color:").append(colorString(slideTextShape.getTextBox().getFillColor())).append(UNIT).append(';');
        }

        style.append("padding-left:").append((int) slideTextShape.getTextBox().getInsets().left).append(UNIT).append(';');
        style.append("padding-right:").append((int) slideTextShape.getTextBox().getInsets().right).append(UNIT).append(';');
        style.append("padding-top:").append((int) slideTextShape.getTextBox().getInsets().top).append(UNIT).append(';');
        style.append("padding-bottom:").append((int) slideTextShape.getTextBox().getInsets().bottom).append(UNIT).append(';');
        style.append("position: absolute;z-index:1;");

        return style.toString();
    }

    /**
     *
     * @param slideAutoShape
     * @return
     */
    public static String extractTextBoxStyle(SlideAutoShape slideAutoShape) {
        StringBuilder style = new StringBuilder();
        style.append("left:").append((int) slideAutoShape.getLeft()).append(UNIT).append(';');
        style.append("top:").append((int) slideAutoShape.getTop()).append(UNIT).append(';');
        style.append("width:").append((int) slideAutoShape.getWidth()).append(UNIT).append(';');
        style.append("height:").append((int) slideAutoShape.getHeight()).append(UNIT).append(';');

        style.append("padding-left:").append((int) slideAutoShape.getAutoShape().getInsets().left).append(UNIT).append(';');
        style.append("padding-right:").append((int) slideAutoShape.getAutoShape().getInsets().right).append(UNIT).append(';');
        style.append("padding-top:").append((int) slideAutoShape.getAutoShape().getInsets().top).append(UNIT).append(';');
        style.append("padding-bottom:").append((int) slideAutoShape.getAutoShape().getInsets().bottom).append(UNIT).append(';');

        if (slideAutoShape.getAutoShape().getFillColor() != null) {
            style.append("background-color:").append(colorString(slideAutoShape.getAutoShape().getFillColor())).append(';');
        }

        if (slideAutoShape.getAutoShape() instanceof XSLFAutoShape) {
            XSLFAutoShape autoShape = (XSLFAutoShape) slideAutoShape.getAutoShape();
            if (autoShape.getLineWidth() > 0) {
                String colorString = colorString(autoShape.getLineColor());
                if (colorString.equalsIgnoreCase("#FFFFFF")) {
                    colorString = "#000000";
                }
                style.append("border:").append(String.format("%spt %s %s", autoShape.getLineWidth(), colorString, getBorderStyle(autoShape.getLineDash()))).append(";");
            }
            if (autoShape.getShapeType() == ShapeType.ELLIPSE) {
                style.append("border-radius: 50%;");
            } else if (autoShape.getShapeType() == ShapeType.ROUND_RECT) {
                long adj = 80l;
                if (autoShape.getAdjustValue("adj") != null) {
                    adj = Long.parseLong(autoShape.getAdjustValue("adj").getFmla().replaceAll("val ", "")) / SIZE_PER_PT;
                }
                style.append(String.format("border-top-left-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-bottom-left-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-top-right-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-bottom-right-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
            }

        } else if (slideAutoShape.getAutoShape() instanceof HSLFAutoShape) {
            HSLFAutoShape autoShape = (HSLFAutoShape) slideAutoShape.getAutoShape();
            if (autoShape.getLineWidth() > 0 && autoShape.getLineColor() != null) {
                String colorString = colorString(autoShape.getLineColor());
                if (colorString.equalsIgnoreCase("#FFFFFF")) {
                    colorString = "#000000";
                }

                style.append("border:").append(String.format("%spt %s %s", autoShape.getLineWidth(), colorString, getBorderStyle(autoShape.getLineDash()))).append(";");
            }
            if (autoShape.getShapeType() == ShapeType.ELLIPSE) {
                style.append("border-radius: 50%;");
            } else if (autoShape.getShapeType() == ShapeType.ROUND_RECT) {
                float adj = 80.0f;
                if (autoShape.getAdjustValue("adj") != null) {
                    adj = Float.parseFloat(autoShape.getAdjustValue("adj").getFmla().replaceAll("val ", "")) / SIZE_PER_PT;
                }
                style.append(String.format("border-top-left-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-bottom-left-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-top-right-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
                style.append(String.format("border-bottom-right-radius:%s%s %s%s;", adj, UNIT, adj, UNIT));
            }

        }

        style.append("position: absolute;z-index:1;");
        return style.toString();
    }

    /**
     *
     * @param table
     * @param anchor
     * @return
     */
    public static String extractTableStyle(TableShape table, Rectangle2D anchor) {
        StringBuilder style = new StringBuilder();
        style.append("left:").append((int) anchor.getX()).append(UNIT).append(';');
        style.append("top:").append((int) anchor.getY()).append(UNIT).append(';');
        style.append("width:").append((int) anchor.getWidth()).append(UNIT).append(';');
        style.append("height:").append((int) anchor.getHeight()).append(UNIT).append(';');

        style.append("position: absolute;z-index:1;display: table;");
        return style.toString();
    }

    /**
     *
     * @param tableCell
     * @return
     */
    public static String extractTableCellStyle(TableCell tableCell) {
        StringBuilder style = new StringBuilder();

        if (tableCell instanceof XSLFTableCell) {
            XSLFTableCell cell = (XSLFTableCell) tableCell;
            if (cell.getFillColor() != null) {
                style.append("background-color:").append(colorString(tableCell.getFillColor())).append(';');
            }

            if (cell.getBorderWidth(TableCell.BorderEdge.left) != null) {
                style.append("border-left:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.left)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.left)),
                        cell.getBorderWidth(TableCell.BorderEdge.left),
                        UNIT));
            }
            if (cell.getBorderWidth(TableCell.BorderEdge.right) != null) {
                style.append("border-right:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.right)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.right)),
                        cell.getBorderWidth(TableCell.BorderEdge.right),
                        UNIT));
            }

            if (cell.getBorderWidth(TableCell.BorderEdge.top) != null) {
                style.append("border-top:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.top)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.top)),
                        cell.getBorderWidth(TableCell.BorderEdge.top),
                        UNIT));
            }
            if (cell.getBorderWidth(TableCell.BorderEdge.bottom) != null) {
                style.append("border-bottom:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.bottom)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.bottom)),
                        cell.getBorderWidth(TableCell.BorderEdge.bottom),
                        UNIT));
            }
        } else if (tableCell instanceof HSLFTableCell) {
            HSLFTableCell cell = (HSLFTableCell) tableCell;
            if (cell.getFillColor() != null) {
                style.append("background-color:").append(colorString(tableCell.getFillColor())).append(';');
            }

            if (cell.getBorderWidth(TableCell.BorderEdge.left) != null) {
                style.append("border-left:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.left)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.left)),
                        cell.getBorderWidth(TableCell.BorderEdge.left),
                        UNIT));
            }
            if (cell.getBorderWidth(TableCell.BorderEdge.right) != null) {
                style.append("border-right:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.right)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.right)),
                        cell.getBorderWidth(TableCell.BorderEdge.right),
                        UNIT));
            }

            if (cell.getBorderWidth(TableCell.BorderEdge.top) != null) {
                style.append("border-top:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.top)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.top)),
                        cell.getBorderWidth(TableCell.BorderEdge.top),
                        UNIT));
            }
            if (cell.getBorderWidth(TableCell.BorderEdge.bottom) != null) {
                style.append("border-bottom:").append(String.format("%s %s %s%s;",
                        colorString(cell.getBorderColor(TableCell.BorderEdge.bottom)),
                        getBorderStyle(cell.getBorderDash(TableCell.BorderEdge.bottom)),
                        cell.getBorderWidth(TableCell.BorderEdge.bottom),
                        UNIT));
            }
        }

        style.append("padding-left:").append((int) tableCell.getInsets().left).append(UNIT).append(';');
        style.append("padding-right:").append((int) tableCell.getInsets().right).append(UNIT).append(';');
        style.append("padding-top:").append((int) tableCell.getInsets().top).append(UNIT).append(';');
        style.append("padding-bottom:").append((int) tableCell.getInsets().bottom).append(UNIT).append(';');

        style.append("width:").append(tableCell.getAnchor().getWidth()).append(UNIT).append(";");
        style.append("display: table-cell;z-index:1;");

        return style.toString();
    }

    /**
     *
     * @param cellParagraphCount
     * @param height
     * @return
     */
    public static String extractTableCellLineStyle(int cellParagraphCount, double height) {
        StringBuilder style = new StringBuilder();

        style.append("margin-bottom:0;");
        if (cellParagraphCount > 0) {
            style.append(String.format("height:%s%s;", height / cellParagraphCount, UNIT));
        }
        return style.toString();
    }

    /**
     *
     * @param textRun
     * @return
     */
    public static String extractTextRunStyle(TextRun textRun) {
        StringBuilder style = new StringBuilder();
        if (textRun.getFontSize() == null) {
            style.append("font-size:").append(textRun.getParagraph().getDefaultFontSize().intValue()).append(UNIT).append(';');
        } else {
            style.append("font-size:").append(textRun.getFontSize().intValue()).append(UNIT).append(';');
        }
        if (textRun.getFontFamily() != null && !textRun.getFontFamily().isEmpty()) {
            style.append("font-family:").append(textRun.getFontFamily()).append(";");
        } else {
            style.append("font-family:").append(textRun.getParagraph().getDefaultFontFamily()).append(";");
        }
        if (textRun.isBold()) {
            style.append("font-weight: bold;");
        }
        if (textRun.isItalic()) {
            style.append("font-style: italic;");
        }
        if (textRun.isStrikethrough()) {
            style.append("text-decoration: line-through;");
        }
        if (textRun.isUnderlined()) {
            style.append("text-decoration: underline;");
        }
        if (textRun.isSubscript()) {
            style.append("vertical-align: sub;");
        }
        if (textRun.isSuperscript()) {
            style.append("vertical-align: super;");
        }
        style.append("color:").append(colorString(((PaintStyle.SolidPaint) textRun.getFontColor()).getSolidColor().getColor())).append(";");

        return style.toString();
    }

    /**
     *
     * @param paragraph
     * @return
     */
    public static String extractBulletTextStyle(TextParagraph<?, ?, ? extends TextRun> paragraph) {
        StringBuilder style = new StringBuilder();
        if (paragraph.getBulletStyle().getBulletFontColor() != null) {
            style.append("color:").append(colorString(((PaintStyle.SolidPaint) paragraph.getBulletStyle().getBulletFontColor()).getSolidColor().getColor())).append(";");
        }
        if (paragraph.getBulletStyle().getBulletFontSize()!= null && paragraph.getBulletStyle().getBulletFontSize() > 50) //100인 사이즈는 무엇??
        {
            style.append("font-size:").append(paragraph.getDefaultFontSize()).append(UNIT).append(';');
        } else {
            style.append("font-size:").append(paragraph.getBulletStyle().getBulletFontSize()).append(UNIT).append(';');
        }

        if (paragraph.getBulletStyle().getBulletFont() != null) {
            style.append("font-family:").append(paragraph.getBulletStyle().getBulletFont()).append(";");
        } else {
            style.append("font-family:").append(paragraph.getDefaultFontFamily()).append(";");
        }

        return style.toString();
    }

    /**
     *
     * @param paragraph
     * @param parentHeight
     * @param isTextBox
     * @return
     */
    public static String extractTextLineStyle(TextParagraph<?, ?, ? extends TextRun> paragraph, double parentHeight, boolean isTextBox) {
        StringBuilder style = new StringBuilder();
        style.append("margin-bottom:0;");
        if (isTextBox) {
            if (paragraph.getParentShape().getTextParagraphs().size() == 1) {
                if (paragraph.getTextAlign() == TextParagraph.TextAlign.LEFT) {
                    style.append("display: table-cell;");
                } else if (paragraph.getTextAlign() == TextParagraph.TextAlign.CENTER) {
                    style.append("display: flex;justify-content: center;align-items: center;");
                }
            }
        } else {
            style.append("display: flex;justify-content: center;align-items: center;");
        }
        style.append("height:").append(parentHeight / paragraph.getParentShape().getTextParagraphs().size()).append(UNIT).append(";");
        style.append("text-align:").append(getTextAlign(paragraph.getTextAlign())).append(";");

        return style.toString();
    }

    /**
     *
     * @param pictureShape
     * @param anchor
     * @return
     */
    public static String extractImageDivStyle(PictureShape pictureShape, Rectangle2D anchor) {
        StringBuilder style = new StringBuilder();
        style.append("margin:auto;");

        style.append("left:").append(anchor.getX()).append(UNIT).append(";");
        style.append("top:").append(anchor.getY()).append(UNIT).append(";");
        style.append("width:").append(anchor.getWidth()).append(UNIT).append(";");
        style.append("height:").append(anchor.getHeight()).append(UNIT).append(";");

//        if (pictureShape.getClipping() != null) {
//            style.append("padding-left:").append((int) pictureShape.getClipping().left).append(UNIT).append(';');
//            style.append("padding-right:").append((int) pictureShape.getClipping().right).append(UNIT).append(';');
//            style.append("padding-top:").append((int) pictureShape.getClipping().top).append(UNIT).append(';');
//            style.append("padding-bottom:").append((int) pictureShape.getClipping().bottom).append(UNIT).append(';');
//        }

        style.append("position:absolute;z-index:1");
        return style.toString();
    }

    /**
     *
     * @param anchorAutoShape
     * @return
     */
    public static String extractImageDivStyle(SlideAutoShape anchorAutoShape) {
        StringBuilder style = new StringBuilder();
        style.append("margin:auto;");

        style.append("left:").append(anchorAutoShape.getLeft()).append(UNIT).append(";");
        style.append("top:").append(anchorAutoShape.getTop()).append(UNIT).append(";");
        style.append("width:").append(anchorAutoShape.getWidth()).append(UNIT).append(";");
        style.append("height:").append(anchorAutoShape.getHeight()).append(UNIT).append(";");

        System.out.println(anchorAutoShape.getAutoShape().getInsets());
        style.append("padding-left:").append(anchorAutoShape.getAutoShape().getInsets().left).append(UNIT).append(';');
        style.append("padding-right:").append(anchorAutoShape.getAutoShape().getInsets().right).append(UNIT).append(';');
        style.append("padding-top:").append(anchorAutoShape.getAutoShape().getInsets().top).append(UNIT).append(';');
        style.append("padding-bottom:").append(anchorAutoShape.getAutoShape().getInsets().bottom).append(UNIT).append(';');

        style.append("position:absolute;z-index:1");
        return style.toString();
    }

    /**
     *
     * @return
     */
    public static String extractImageStyle() {
        StringBuilder style = new StringBuilder();
        style.append("width:100%;height:100%;");
        style.append("object-fit:cover;");
        return style.toString();
    }

    /**
     *
     * @param color
     * @return
     */
    private static String colorString(Color color) {
        if (color == null) {
            return "#000000";
        } else {
            return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
        }
    }

    /**
     *
     * @param value
     * @return
     */
    private static String getRGBColor(int value) {
        int b = ((value >> 16) & 0xff);
        int g = ((value >> 8) & 0xff);
        int r = ((value) & 0xff);

        return String.format("#%02X%02X%02X", r, g, b);
    }

    /**
     *
     * @param lineDash
     * @return
     */
    public static String getBorderStyle(StrokeStyle.LineDash lineDash) {

        if (lineDash != null) {
            switch (lineDash) {
                case SOLID:
                    return "solid";
                case DOT:
                case SYS_DOT:
                    return "dotted";
                case DASH:
                case DASH_DOT:
                case LG_DASH:
                case LG_DASH_DOT:
                case SYS_DASH:
                case SYS_DASH_DOT:
                case SYS_DASH_DOT_DOT:
                    return "dashed";
                default:
                    return "none";
            }

        } else {
            return "none";
        }

    }

    /**
     *
     * @param textAlign
     * @return
     */
    public static String getTextAlign(TextParagraph.TextAlign textAlign) {

        if (textAlign == null) {
            return "left";
        }
        //LEFT, CENTER, RIGHT, JUSTIFY, JUSTIFY_LOW, DIST, THAI_DIST;
        switch (textAlign) {
            case LEFT:
                return "left";
            case CENTER:
                return "center";
            case RIGHT:
                return "right";
            case JUSTIFY:
                return "justify";
            case JUSTIFY_LOW:
                return "match-parent";
            case DIST:
            case THAI_DIST:
            default:
                return "left";
        }
    }
}
