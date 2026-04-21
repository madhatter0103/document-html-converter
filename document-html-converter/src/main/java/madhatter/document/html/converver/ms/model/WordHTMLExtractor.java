/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.ms.model;

import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.ClassStyle;
import static org.apache.poi.hwpf.converter.AbstractWordUtils.TWIPS_PER_INCH;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.poi.hpsf.SummaryInformation;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.HWPFDocumentCore;
import org.apache.poi.hwpf.converter.FontReplacer.Triplet;
import org.apache.poi.hwpf.converter.HtmlDocumentFacade;
import org.apache.poi.hwpf.usermodel.Bookmark;
import org.apache.poi.hwpf.usermodel.CharacterRun;
import org.apache.poi.hwpf.usermodel.OfficeDrawing;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Picture;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.hwpf.usermodel.Section;
import org.apache.poi.hwpf.usermodel.Table;
import org.apache.poi.hwpf.usermodel.TableCell;
import org.apache.poi.hwpf.usermodel.TableRow;
import org.apache.poi.util.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

@Data
@EqualsAndHashCode(callSuper=false)
public class WordHTMLExtractor extends AbstractWordHTMLConverter {

    /**
     * 
     */
    private static class BlockProperies {

        final String pFontName;
        final int pFontSize;

        public BlockProperies(String pFontName, int pFontSize) {
            this.pFontName = pFontName;
            this.pFontSize = pFontSize;
        }
    }

    private final Deque<BlockProperies> blocksProperies = new LinkedList<>();
    private final HtmlDocumentFacade htmlDocumentFacade;
    private Element notes;

    private int pageCount;
    private int runCount;
    private List<ClassStyle> classStyles;
    private String classStylePrefix;

    /**
     * 
     * @param document 
     */
    public WordHTMLExtractor(Document document) {
        this.htmlDocumentFacade = new HtmlDocumentFacade(document);
        this.pageCount = 1;
        this.runCount = 1;
        this.classStyles = new ArrayList<ClassStyle>();
    }

    public WordHTMLExtractor(HtmlDocumentFacade htmlDocumentFacade) {
        this.htmlDocumentFacade = htmlDocumentFacade;
        this.pageCount = 1;
        this.runCount = 1;
        this.classStyles = new ArrayList<ClassStyle>();
    }

    /**
     *
     * @param section
     * @return
     */
    private static String getSectionStyle(Section section) {

        float leftMargin = section.getMarginLeft() / TWIPS_PER_INCH;
        float rightMargin = section.getMarginRight() / TWIPS_PER_INCH;
        float topMargin = section.getMarginTop() / TWIPS_PER_INCH;
        float bottomMargin = section.getMarginBottom() / TWIPS_PER_INCH;

        String style = "margin: " + topMargin + "in " + rightMargin + "in "
                + bottomMargin + "in " + leftMargin + "in;";

        if (section.getNumColumns() > 1) {
            style += "column-count: " + (section.getNumColumns()) + ";";
            if (section.isColumnsEvenlySpaced()) {
                float distance = section.getDistanceBetweenColumns()
                        / TWIPS_PER_INCH;
                style += "column-gap: " + distance + "in;";
            } else {
                style += "column-gap: 0.25in;";
            }
        }

        style += " width:90%; padding:20px;";
        return style;
    }

    static Document process(File docFile) throws IOException, ParserConfigurationException {
        final DocumentBuilder docBuild = XMLHelper.newDocumentBuilder();
        try (final HWPFDocumentCore wordDocument = AbstractWordStructureExtractor.loadDoc(docFile)) {
            WordHTMLExtractor wordToHtmlConverter = new WordHTMLExtractor(docBuild.newDocument());
            wordToHtmlConverter.processDocument(wordDocument);
            return wordToHtmlConverter.getDocument();
        }
    }

    @Override
    protected void afterProcess() {
        if (notes != null) {
            htmlDocumentFacade.getBody().appendChild(notes);
        }

        htmlDocumentFacade.updateStylesheet();
    }

    @Override
    public Document getDocument() {
        return htmlDocumentFacade.getDocument();
    }

    @Override
    protected void outputCharacters(Element pElement,
            CharacterRun characterRun, String text) {
        Element span = htmlDocumentFacade.getDocument().createElement("span");
        span.setAttribute("id", "r_" + runCount++);
        pElement.appendChild(span);

        StringBuilder style = new StringBuilder();
        BlockProperies blockProperies = this.blocksProperies.peek();
        Triplet triplet = getCharacterRunTriplet(characterRun);

        if (AbstractWordStructureExtractor.isNotEmpty(triplet.fontName)
                && !Objects.equals(triplet.fontName,
                        blockProperies.pFontName)) {
            style.append("font-family:").append(triplet.fontName).append(";");
        }
        if (characterRun.getFontSize() / 2 != blockProperies.pFontSize) {
            style.append("font-size:").append(characterRun.getFontSize() / 2).append("pt;");
        }
        if (triplet.bold) {
            style.append("font-weight:bold;");
        }
        if (triplet.italic) {
            style.append("font-style:italic;");
        }

        WordHTMLStructureExtractor.addCharactersProperties(characterRun, style);
        if (style.length() != 0) {
            htmlDocumentFacade.addStyleClass(span, classStylePrefix + "_" + "s", style.toString());
            addClassStyle("s", style.toString());
        }

        Text textNode = htmlDocumentFacade.createText(text);
        span.appendChild(textNode);
    }

    @Override
    protected void processBookmarks(HWPFDocumentCore wordDocument,
            Element currentBlock, Range range, int currentTableLevel,
            List<Bookmark> rangeBookmarks) {
        Element parent = currentBlock;
        for (Bookmark bookmark : rangeBookmarks) {
            Element bookmarkElement = htmlDocumentFacade
                    .createBookmark(bookmark.getName());
            parent.appendChild(bookmarkElement);
            parent = bookmarkElement;
        }

        if (range != null) {
            processCharacters(wordDocument, currentTableLevel, range, parent);
        }
    }

    @Override
    protected void processDocumentInformation(SummaryInformation summaryInformation) {
        if (AbstractWordStructureExtractor.isNotEmpty(summaryInformation.getTitle())) {
            htmlDocumentFacade.setTitle(summaryInformation.getTitle());
        }

        if (AbstractWordStructureExtractor.isNotEmpty(summaryInformation.getAuthor())) {
            htmlDocumentFacade.addAuthor(summaryInformation.getAuthor());
        }

        if (AbstractWordStructureExtractor.isNotEmpty(summaryInformation.getKeywords())) {
            htmlDocumentFacade.addKeywords(summaryInformation.getKeywords());
        }

        if (AbstractWordStructureExtractor.isNotEmpty(summaryInformation.getComments())) {
            htmlDocumentFacade.addDescription(summaryInformation.getComments());
        }
    }

    @Override
    public void processDocumentPart(HWPFDocumentCore wordDocument, Range range) {
        super.processDocumentPart(wordDocument, range);
        afterProcess();
    }

    @Override
    protected void processDropDownList(Element block,
            CharacterRun characterRun, String[] values, int defaultIndex) {
        Element select = htmlDocumentFacade.createSelect();
        for (int i = 0; i < values.length; i++) {
            select.appendChild(htmlDocumentFacade.createOption(values[i],
                    defaultIndex == i));
        }
        block.appendChild(select);
    }

    @Override
    protected void processDrawnObject(HWPFDocument doc,
            CharacterRun characterRun, OfficeDrawing officeDrawing,
            String path, Element block) {
        Element img = htmlDocumentFacade.createImage(path);
        block.appendChild(img);
    }

    @Override
    protected void processEndnoteAutonumbered(HWPFDocument wordDocument,
            int noteIndex, Element block, Range endnoteTextRange) {
        processNoteAutonumbered(wordDocument, "end", noteIndex, block,
                endnoteTextRange);
    }

    @Override
    protected void processFootnoteAutonumbered(HWPFDocument wordDocument,
            int noteIndex, Element block, Range footnoteTextRange) {
        processNoteAutonumbered(wordDocument, "foot", noteIndex, block,
                footnoteTextRange);
    }

    @Override
    protected void processHyperlink(HWPFDocumentCore wordDocument,
            Element currentBlock, Range textRange, int currentTableLevel,
            String hyperlink) {
        Element basicLink = htmlDocumentFacade.createHyperlink(hyperlink);
        currentBlock.appendChild(basicLink);

        if (textRange != null) {
            processCharacters(wordDocument, currentTableLevel, textRange,
                    basicLink);
        }
    }

    /**
     *
     * @param currentBlock
     * @param inlined
     * @param picture
     * @param imageSourcePath
     */
    @Override
    protected void processImage(Element currentBlock, boolean inlined, Picture picture, String imageSourcePath) {
        final int aspectRatioX = picture.getHorizontalScalingFactor();
        final int aspectRatioY = picture.getVerticalScalingFactor();

        final float imageWidth;
        final float imageHeight;

        final float cropTop;
        final float cropBottom;
        final float cropLeft;
        final float cropRight;

        if (aspectRatioX > 0) {
            imageWidth = aspectRatioX / 1000.f * picture.getDxaGoal() / TWIPS_PER_INCH;
            cropRight = aspectRatioX / 1000.f * picture.getDxaCropRight() / TWIPS_PER_INCH;
            cropLeft = aspectRatioX / 1000.f * picture.getDxaCropLeft() / TWIPS_PER_INCH;
        } else {
            imageWidth = picture.getDxaGoal() / TWIPS_PER_INCH;
            cropRight = picture.getDxaCropRight() / TWIPS_PER_INCH;
            cropLeft = picture.getDxaCropLeft() / TWIPS_PER_INCH;
        }

        if (aspectRatioY > 0) {
            imageHeight = aspectRatioY / 1000.f * picture.getDyaGoal() / TWIPS_PER_INCH;
            cropTop = aspectRatioY / 1000.f * picture.getDyaCropTop() / TWIPS_PER_INCH;
            cropBottom = aspectRatioY / 1000.f * picture.getDyaCropBottom() / TWIPS_PER_INCH;
        } else {
            imageHeight = picture.getDyaGoal() / TWIPS_PER_INCH;
            cropTop = picture.getDyaCropTop() / TWIPS_PER_INCH;
            cropBottom = picture.getDyaCropBottom() / TWIPS_PER_INCH;
        }

        Element root;
        String className;
        if (Math.abs(cropTop) + Math.abs(cropRight) + Math.abs(cropBottom) + Math.abs(cropLeft) > 0) {
            float visibleWidth = Math
                    .max(0, imageWidth - cropLeft - cropRight);
            float visibleHeight = Math.max(0, imageHeight - cropTop
                    - cropBottom);

            root = htmlDocumentFacade.createBlock();
            htmlDocumentFacade.addStyleClass(root, classStylePrefix + "_" + "d", "vertical-align:text-bottom;width:" + visibleWidth + "in;height:" + visibleHeight + "in;");
            addClassStyle("d", "vertical-align:text-bottom;width:" + visibleWidth + "in;height:" + visibleHeight + "in;");

            // complex
            Element inner = htmlDocumentFacade.createBlock();
            htmlDocumentFacade.addStyleClass(inner, classStylePrefix + "_" +"d", "position:relative;width:" + visibleWidth + "in;height:" + visibleHeight + "in;overflow:hidden;");
            root.appendChild(inner);
            addClassStyle("d", "position:relative;width:" + visibleWidth + "in;height:" + visibleHeight + "in;overflow:hidden;");

            Element image = htmlDocumentFacade.createImage(imageSourcePath);
            htmlDocumentFacade.addStyleClass(image, classStylePrefix + "_" +"i", "position:absolute;left:-" + cropLeft + ";top:-" + cropTop + ";width:" + imageWidth + "in;height:" + imageHeight + "in;");
            inner.appendChild(image);
            addClassStyle("i", "position:absolute;left:-" + cropLeft + ";top:-" + cropTop + ";width:" + imageWidth + "in;height:" + imageHeight + "in;");

        } else {
            root = htmlDocumentFacade.createImage(imageSourcePath);
            root.setAttribute("style", "width:" + imageWidth + "in;height:"
                    + imageHeight + "in;vertical-align:text-bottom;");
        }

        currentBlock.appendChild(root);
    }

    /**
     *
     * @param currentBlock
     * @param inlined
     * @param picture
     */
    @Override
    protected void processImageWithoutPicturesManager(Element currentBlock, boolean inlined, Picture picture) {
        // no default implementation -- skip

        currentBlock.appendChild(htmlDocumentFacade.getDocument().createComment("Image link to '" + picture.suggestFullFileName() + "' can be here"));
    }

    @Override
    protected void processLineBreak(Element block, CharacterRun characterRun) {
        block.appendChild(htmlDocumentFacade.createLineBreak());
    }

    protected void processNoteAutonumbered(HWPFDocument doc, String type,
            int noteIndex, Element block, Range noteTextRange) {
        final String textIndex = String.valueOf(noteIndex + 1);
        final String textIndexClass = htmlDocumentFacade.getOrCreateCssClass(
                "a", "vertical-align:super;font-size:smaller;");
        final String forwardNoteLink = type + "note_" + textIndex;
        final String backwardNoteLink = type + "note_back_" + textIndex;

        Element anchor = htmlDocumentFacade.createHyperlink("#"
                + forwardNoteLink);
        anchor.setAttribute("name", backwardNoteLink);
        anchor.setAttribute("class", textIndexClass + " " + type
                + "noteanchor");
        anchor.setTextContent(textIndex);
        block.appendChild(anchor);

        if (notes == null) {
            notes = htmlDocumentFacade.createBlock();
            notes.setAttribute("class", "notes");
        }

        Element note = htmlDocumentFacade.createBlock();
        note.setAttribute("class", type + "note");
        notes.appendChild(note);

        Element bookmark = htmlDocumentFacade.createBookmark(forwardNoteLink);
        bookmark.setAttribute("href", "#" + backwardNoteLink);
        bookmark.setTextContent(textIndex);
        bookmark.setAttribute("class", textIndexClass + " " + type
                + "noteindex");
        note.appendChild(bookmark);
        note.appendChild(htmlDocumentFacade.createText(" "));

        Element span = htmlDocumentFacade.getDocument().createElement("span");
        span.setAttribute("id", "r_" + runCount++);
        span.setAttribute("class", type + "notetext");
        note.appendChild(span);

        this.blocksProperies.add(new BlockProperies("", -1));
        try {
            processCharacters(doc, Integer.MIN_VALUE, noteTextRange, span);
        } finally {
            this.blocksProperies.pop();
        }
    }

    /**
     * new div create and return
     *
     * @param wordDocument
     * @param section
     * @param sectionCounter
     * @return
     */
    @Override
    protected Element processPageBreak(HWPFDocumentCore wordDocument, Section section, int sectionCounter) {
        //flow.appendChild(htmlDocumentFacade.createLineBreak());
        Element div = htmlDocumentFacade.createBlock();
        div.setAttribute("id", "page_" + pageCount++);
        htmlDocumentFacade.addStyleClass(div, classStylePrefix + "_" +"d", getSectionStyle(section));
        div.setAttribute("class", div.getAttribute("class") + " page");
        htmlDocumentFacade.getBody().appendChild(div);
        addClassStyle("d", getSectionStyle(section));

        return div;

    }

    @Override
    protected void processPageref(HWPFDocumentCore hwpfDocument,
            Element currentBlock, Range textRange, int currentTableLevel,
            String pageref) {
        Element basicLink = htmlDocumentFacade.createHyperlink("#" + pageref);
        currentBlock.appendChild(basicLink);

        if (textRange != null) {
            processCharacters(hwpfDocument, currentTableLevel, textRange,
                    basicLink);
        }
    }

    @Override
    protected void processParagraph(HWPFDocumentCore hwpfDocument,
            Element parentElement, int currentTableLevel, Paragraph paragraph,
            String bulletText) {
        final Element pElement = htmlDocumentFacade.createParagraph();
        parentElement.appendChild(pElement);

        StringBuilder style = new StringBuilder();
        WordHTMLStructureExtractor.addParagraphProperties(paragraph, style);

        final int charRuns = paragraph.numCharacterRuns();

        if (charRuns == 0) {
            return;
        }

        {
            final String pFontName;
            final int pFontSize;
            final CharacterRun characterRun = paragraph.getCharacterRun(0);
            if (characterRun != null) {
                Triplet triplet = getCharacterRunTriplet(characterRun);
                if(characterRun.getFontSize() > 8) {
                    pFontSize = characterRun.getFontSize() / 2;
                } else {
                    pFontSize  = -1;
                }
                pFontName = triplet.fontName;
                WordHTMLStructureExtractor.addFontFamily(pFontName, style);
                WordHTMLStructureExtractor.addFontSize(pFontSize, style);
            } else {
                pFontSize = -1;
                pFontName = AbstractWordStructureExtractor.EMPTY;
            }
            blocksProperies.push(new BlockProperies(pFontName, pFontSize));
        }
        try {
            if (AbstractWordStructureExtractor.isNotEmpty(bulletText)) {
                if (bulletText.endsWith("\t")) {
                    /*
                     * We don't know how to handle all cases in HTML, but at
                     * least simplest case shall be handled
                     */
                    final float defaultTab = TWIPS_PER_INCH / 2;
                    // char have some space
                    float firstLinePosition = paragraph.getIndentFromLeft()
                            + paragraph.getFirstLineIndent() + 20f;

                    float nextStop = (float) (Math.ceil(firstLinePosition
                            / defaultTab) * defaultTab);

                    final float spanMinWidth = nextStop - firstLinePosition;

                    Element span = htmlDocumentFacade.getDocument().createElement("span");
                    span.setAttribute("id", "r_" + runCount++);
                    htmlDocumentFacade.addStyleClass(span, classStylePrefix + "_" +"s", "display: inline-block; text-indent: 0; min-width: " + (spanMinWidth / TWIPS_PER_INCH) + "in;");
                    addClassStyle("s", "display: inline-block; text-indent: 0; min-width: " + (spanMinWidth / TWIPS_PER_INCH) + "in;");
                    pElement.appendChild(span);
                    
                    Text textNode = htmlDocumentFacade.createText(bulletText
                            .substring(0, bulletText.length() - 1)
                            + UNICODECHAR_ZERO_WIDTH_SPACE
                            + UNICODECHAR_NO_BREAK_SPACE);
                    span.appendChild(textNode);
                } else {
                    Text textNode = htmlDocumentFacade.createText(bulletText
                            .substring(0, bulletText.length() - 1));
                    pElement.appendChild(textNode);
                }
            }

            processCharacters(hwpfDocument, currentTableLevel, paragraph,
                    pElement);
        } finally {
            blocksProperies.pop();
        }

        if (style.length() > 0) {
            htmlDocumentFacade.addStyleClass(pElement, classStylePrefix + "_" +"p", style.toString());
            addClassStyle("p", style.toString());
        }

        WordHTMLStructureExtractor.compactSpans(pElement);
    }

    /**
     *
     * @param wordDocument
     * @param section
     * @param sectionCounter
     */
    @Override
    protected void processSection(HWPFDocumentCore wordDocument, Section section, int sectionCounter) {

        Element div = htmlDocumentFacade.createBlock();
        div.setAttribute("id", "page_" + pageCount++);
        String sectionStyle = getSectionStyle(section);
        htmlDocumentFacade.addStyleClass(div, classStylePrefix + "_" +"d", sectionStyle);
        div.setAttribute("class", div.getAttribute("class") + " page");
        htmlDocumentFacade.getBody().appendChild(div);
        addClassStyle("d", sectionStyle);
        processParagraphes(wordDocument, div, section, Integer.MIN_VALUE);
    }

    /**
     *
     * @param wordDocument
     * @param section
     */
    @Override
    protected void processSingleSection(HWPFDocumentCore wordDocument, Section section) {

        htmlDocumentFacade.addStyleClass(htmlDocumentFacade.getBody(), classStylePrefix + "_" +"b",
                getSectionStyle(section));
        addClassStyle("b", getSectionStyle(section));
        processParagraphes(wordDocument, htmlDocumentFacade.getBody(), section,
                Integer.MIN_VALUE);
    }

    @Override
    protected void processTable(HWPFDocumentCore hwpfDocument, Element flow,
            Table table) {
        Element tableHeader = htmlDocumentFacade.createTableHeader();
        Element tableBody = htmlDocumentFacade.createTableBody();

        final int[] tableCellEdges = AbstractWordStructureExtractor
                .buildTableCellEdgesArray(table);
        final int tableRows = table.numRows();

        int maxColumns = Integer.MIN_VALUE;
        for (int r = 0; r < tableRows; r++) {
            maxColumns = Math.max(maxColumns, table.getRow(r).numCells());
        }

        for (int r = 0; r < tableRows; r++) {
            TableRow tableRow = table.getRow(r);

            Element tableRowElement = htmlDocumentFacade.createTableRow();
            StringBuilder tableRowStyle = new StringBuilder();
            WordHTMLStructureExtractor.addTableRowProperties(tableRow, tableRowStyle);

            // index of current element in tableCellEdges[]
            int currentEdgeIndex = 0;
            final int rowCells = tableRow.numCells();
            for (int c = 0; c < rowCells; c++) {
                TableCell tableCell = tableRow.getCell(c);

                if (tableCell.isVerticallyMerged()
                        && !tableCell.isFirstVerticallyMerged()) {
                    currentEdgeIndex += getNumberColumnsSpanned(
                            tableCellEdges, currentEdgeIndex, tableCell);
                    continue;
                }

                Element tableCellElement;
                if (tableRow.isTableHeader()) {
                    tableCellElement = htmlDocumentFacade
                            .createTableHeaderCell();
                } else {
                    tableCellElement = htmlDocumentFacade.createTableCell();
                }
                StringBuilder tableCellStyle = new StringBuilder();
                WordHTMLStructureExtractor.addTableCellProperties(tableRow, tableCell,
                        r == 0, r == tableRows - 1, c == 0, c == rowCells - 1,
                        tableCellStyle);

                int colSpan = getNumberColumnsSpanned(tableCellEdges,
                        currentEdgeIndex, tableCell);
                currentEdgeIndex += colSpan;

                if (colSpan == 0) {
                    continue;
                }

                if (colSpan != 1) {
                    tableCellElement.setAttribute("colspan",
                            String.valueOf(colSpan));
                }

                final int rowSpan = getNumberRowsSpanned(table,
                        tableCellEdges, r, c, tableCell);
                if (rowSpan > 1) {
                    tableCellElement.setAttribute("rowspan",
                            String.valueOf(rowSpan));
                }

                processParagraphes(hwpfDocument, tableCellElement, tableCell,
                        table.getTableLevel());

                if (!tableCellElement.hasChildNodes()) {
                    tableCellElement.appendChild(htmlDocumentFacade
                            .createParagraph());
                }
                if (tableCellStyle.length() > 0) {
                    htmlDocumentFacade.addStyleClass(tableCellElement, classStylePrefix + "_" + tableCellElement.getTagName(), tableCellStyle.toString());
                    addClassStyle(tableCellElement.getTagName(), tableCellStyle.toString());

                }
                tableRowElement.appendChild(tableCellElement);
            }

            if (tableRowStyle.length() > 0) {
                tableRowElement.setAttribute("class", htmlDocumentFacade
                        .getOrCreateCssClass("r", tableRowStyle.toString()));
            }

            if (tableRow.isTableHeader()) {
                tableHeader.appendChild(tableRowElement);
            } else {
                tableBody.appendChild(tableRowElement);
            }
        }

        final Element tableElement = htmlDocumentFacade.createTable();
        tableElement
                .setAttribute(
                        "class",
                        htmlDocumentFacade
                                .getOrCreateCssClass("t",
                                        "table-layout:fixed;border-collapse:collapse;border-spacing:0;"));
        if (tableHeader.hasChildNodes()) {
            tableElement.appendChild(tableHeader);
        }
        if (tableBody.hasChildNodes()) {
            tableElement.appendChild(tableBody);
            flow.appendChild(tableElement);
        } else {
            Log.writeLog(Log.WARN, WordHTMLExtractor.class.toGenericString(), "processTable",
                    String.format("\"Table without body starting at [%s; %s]", table.getStartOffset(), table.getEndOffset()));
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
     * @param classNamePrefix
     * @param resource
     */
    private void addClassStyle(String classNamePrefix, String resource) {

        String className = classStylePrefix + "_" +htmlDocumentFacade.getOrCreateCssClass(classNamePrefix, resource);
        if (!isContainedClassStyle(className)) {
            ClassStyle classStyle = new ClassStyle();
            classStyle.setStyleName(className);
            classStyle.setResource(resource);
            this.classStyles.add(classStyle);
        }
    }
}
