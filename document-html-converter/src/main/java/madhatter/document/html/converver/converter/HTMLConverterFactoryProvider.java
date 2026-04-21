/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.converter;

import madhatter.document.html.converver.constant.SupportFileType;
import static madhatter.document.html.converver.constant.SupportFileType.PPT;
import static madhatter.document.html.converver.constant.SupportFileType.PPTX;
import madhatter.document.html.converver.hwp.converter.HWPHTMLConverter;
import madhatter.document.html.converver.hwp.converter.HWPXHTMLConverter;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.ms.converter.ExcelHTMLConverter;
import madhatter.document.html.converver.ms.converter.PowerPointHTMLConverter;
import madhatter.document.html.converver.ms.converter.WordHTMLConverter;
import madhatter.document.html.converver.ms.converter.XSLFPowerPointHTMLConverter;
import madhatter.document.html.converver.ms.converter.XSSFExcelHTMLConverter;
import madhatter.document.html.converver.ms.converter.XWPFWordHTMLConveter;
import madhatter.document.html.converver.pdf.converter.PDFHTMLConverter;
import madhatter.document.html.converver.util.FileTypeUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 *
 * @author madhatter
 */
public class HTMLConverterFactoryProvider extends HTMLConverterFactory {

    /**
     *
     * @param file
     * @return
     * @throws Exception
     */
    @Override
    public HTMLConverter createConveter(File file) throws Exception {

        SupportFileType supportFileType = FileTypeUtil.verifyFileType(file);
        InputStream is = new FileInputStream(file);

        switch (supportFileType) {
            case PDF:
                return new PDFHTMLConverter(is);
            case DOC:
                return new WordHTMLConverter(is);
            case DOCX:
                return new XWPFWordHTMLConveter(is);
            case XLS:
                return new ExcelHTMLConverter(is);
            case XLSX:
                return new XSSFExcelHTMLConverter(is);
            case PPT:
                return new PowerPointHTMLConverter(is);
            case PPTX:
                return new XSLFPowerPointHTMLConverter(is);
            case HWP50:
                return new HWPHTMLConverter(is);
            case HWPX:
                return new HWPXHTMLConverter(file);
            case NONE:
                throw new DocumentHtmlConverterException("Unsupported version or file format.", 30200);
            default:
                throw new DocumentHtmlConverterException("Unsupported version or file format.", 30200);
        }
    }
}
