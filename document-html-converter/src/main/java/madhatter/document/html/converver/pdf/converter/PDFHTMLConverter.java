/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.pdf.converter;

import static madhatter.document.html.converver.constant.CommonConstant.LINE_SEPARATOR;
import madhatter.document.html.converver.converter.HTMLConverter;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.pdf.model.PDFFontStyle;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;

/**
 *
 * @author madhatter
 */
public class PDFHTMLConverter implements HTMLConverter {

    private final PDDocument _doc;
    private List<String> pages;
    private List<ClassStyle> classStyles;
    private String classStylePrefix = "sc";
    
    /**
     * 
     * @param is
     * @throws Exception 
     */
    public PDFHTMLConverter(InputStream is) throws Exception {
        _doc = PDDocument.load(is, "", null, null, MemoryUsageSetting.setupMainMemoryOnly());
        this.pages = new ArrayList<String>();
        this.classStyles = new ArrayList<ClassStyle>();
    }
    
    /**
     * 
     * @return 
     */
    @Override
    public PDDocument getFilesystem() {
        return _doc;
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
        this.classStylePrefix = classStylePrefix;
    }
    /**
     * 
     * @return
     * @throws Exception 
     */
    @Override
    public List<String> convertHTML() throws Exception {

        try {
            AccessPermission ap = _doc.getCurrentAccessPermission();
            if (!ap.canExtractContent()) {
                throw new DocumentHtmlConverterException("You do not have permission to extract text.", 30230);
            }

            PDFHTMLExtractor extractor = new PDFHTMLExtractor();

            extractor.setSortByPosition(false);
            extractor.setShouldSeparateByBeads(true);
            extractor.setLineSeparator(LINE_SEPARATOR.toString());
            extractor.setSuppressDuplicateOverlappingText(true);

            for (int i = 0; i < _doc.getNumberOfPages(); i++) {
                int pageNo = i + 1;
                extractor.resetEngine();
                extractor.setStartPage(pageNo);
                extractor.setEndPage(pageNo);
                extractor.getText(_doc);
                this.pages.add(extractor.getPageHTML());
            }
            
            for(PDFFontStyle style : extractor.getFontStyles()) {
                ClassStyle classStyle = new ClassStyle();
                classStyle.setStyleName(style.getFontName());
                classStyle.setResource(style.getResource());
                this.classStyles.add(classStyle);
            }
            
            
        } catch (Exception e) {
            throw e;
        }

        return this.pages;
    }
}
