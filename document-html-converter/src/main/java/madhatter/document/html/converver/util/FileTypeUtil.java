/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.util;

import madhatter.document.html.converver.constant.SupportFileType;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.log.Log;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.util.Enumeration;
import org.apache.commons.codec.binary.StringUtils;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.io.FilenameUtils;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.HWPFOldDocument;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackagePart;
import org.apache.poi.openxml4j.opc.PackageRelationshipCollection;
import org.apache.poi.openxml4j.opc.PackageRelationshipTypes;
import org.apache.poi.openxml4j.util.ZipArchiveThresholdInputStream;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.poifs.filesystem.DirectoryNode;
import org.apache.poi.poifs.filesystem.DocumentInputStream;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xslf.usermodel.XSLFRelation;
import org.apache.poi.xssf.extractor.XSSFExcelExtractor;
import org.apache.poi.xssf.usermodel.XSSFRelation;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFRelation;

/**
 *
 * @author madhatter
 */
public class FileTypeUtil {

    private static final byte[] RTF_HEADER = {'{', '\\', 'r', 't', 'f'};
    private static final byte[] HWP50_MARKER = {'D', 0, 'o', 0, 'c', 0, 'I', 0, 'n', 0, 'f', 0, 'o', 0};
    private static final byte[] HWPML_MARKER = {'D', 'O', 'C', 'T', 'Y', 'P', 'E', ' ', 'H', 'W', 'P', 'M', 'L'};
    private static final byte[] HWPX_MARKER = {'a', 'p', 'p', 'l', 'i', 'c', 'a', 't', 'i', 'o', 'n', '/', 'h', 'w', 'p', '+', 'z', 'i', 'p'};
    private static final byte[] PDF_MARKER = {'%', 'P', 'D', 'F', '-'};
    private static final byte[] FDF_MARKER = {'%', 'F', 'D', 'F', '-'};

    private static final byte[] DRM_MARKER = {'S', 'C', 'D', 'S', 'A', '0', '0', '2'};
    private static final byte[] MARKANY_MARKER = {'<', 'M', 'A', 'R', 'K', 'A', 'N', 'Y', '_', 'D', 'O', 'C', 'U', 'M', 'E', 'N', 'T', 'S', 'A', 'F', 'E', 'R', '>'};


    public static SupportFileType verifyFileType(File file) throws Exception {

        byte[] content = Files.readAllBytes(file.toPath());
        String extension = FilenameUtils.getExtension(file.getAbsolutePath());
        
        if (isDRMFile(content)) {
            throw new DocumentHtmlConverterException("DRM security document.", 30211);
        } else if (isMarkAnyFile(content)) {
            throw new DocumentHtmlConverterException("MarkAny security document.", 30212);
            /*PDF*/
        } else if (isPDFFile(content)) {
            return SupportFileType.PDF;
            /*한글*/
        } else if (isHWP50File(content) || isHWP50File2(content)) {
            return SupportFileType.HWP50;
        } else if (isHWPMLFile(content)) {
            return SupportFileType.HWPML;
        } else if (isHWPXFile(file) || isOWPMLFile(file)) {
            return SupportFileType.HWPX;
            /*OpenOffice*/
        } else if (isODFFile(content)) {
            return SupportFileType.ODF;
            /*MSOffice*/
        } else if (isHWPFOldDoc(file)) {  //Word 6 / Word 95
            return SupportFileType.WORD;
        } else if (isHWPDoc(file)) {
            return SupportFileType.DOC;
        } else if (isDOCXFile(content)) {
            return SupportFileType.DOCX;
        } else if (isPPTFile(content)) {
            return SupportFileType.PPT;
        } else if (isPPTXFile(content)) {
            return SupportFileType.PPTX;
        } else if (isXLSFile(content)) {
            return SupportFileType.XLS;
        } else if (isXLSXFile(content)) {
            return SupportFileType.XLSX;
            /*기타*/
        } else if (isRTFFile(content)) {
            return SupportFileType.RTF;
        } else {
            return SupportFileType.NONE;
        }
    }

    /**
     * ****************암호화파일 체크*****************************
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isDRMFile(byte[] content) {
        int contentLen = content.length;
        int subBytesLen = 0x2000;
        if (contentLen < subBytesLen) {
            return false;
        }

        byte[] firstBytes = ByteUtil.subBytes(content, 0, subBytesLen);
        int pos = ByteUtil.find(firstBytes, DRM_MARKER);
        if (pos < 0) {
            return false;
        }

        return true;
    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isMarkAnyFile(byte[] content) {
        int contentLen = content.length;
        int subBytesLen = 0x2000;
        if (contentLen < subBytesLen) {
            return false;
        }

        byte[] firstBytes = ByteUtil.subBytes(content, 0, subBytesLen);
        int pos = ByteUtil.find(firstBytes, MARKANY_MARKER);
        if (pos < 0) {
            return false;
        }

        return true;
    }

    /**
     * OpenOffice는 ZIP 파일 구조 mimetype 파일을 확인하여 OpenOffice 파일인지 판단
     *
     * @param content
     * @return
     */
    private static boolean isODFFile(byte[] content) {
        try (BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(content)); ZipArchiveInputStream ais = new ZipArchiveInputStream(bis)) {

            ZipArchiveEntry entry;
            while ((entry = ais.getNextZipEntry()) != null) {
                if ("mimetype".equals(entry.getName())) {
                    byte[] body = ByteUtil.getBytes(content, (int) entry.getDataOffset(), (int) entry.getCompressedSize());
                    String mimeType = StringUtils.newStringUtf8(body);
                    return "application/vnd.oasis.opendocument.text".equals(mimeType)
                            || "application/vnd.oasis.opendocument.presentation".equals(mimeType)
                            || "application/vnd.oasis.opendocument.spreadsheet".equals(mimeType);
                }
            }
            return false;
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isODFFile", e.getMessage(), false, 30100);
            return false;
        }
    }

    /**
     * ****************한글군*****************************
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isHWP50File(byte[] content) {
        int contentLen = content.length;
        int subBytesLen = 0x2000;
        if (contentLen < subBytesLen) {
            return false;
        }

        byte[] firstBytes = ByteUtil.subBytes(content, 0, subBytesLen);
        int pos = ByteUtil.find(firstBytes, HWP50_MARKER);
        if (pos < 0) {
            return false;
        }

        return true;
    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isHWP50File2(byte[] content) {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);

        try {

            POIFSFileSystem pfs = new POIFSFileSystem(pis);
            DirectoryNode poifsDir = pfs.getRoot();

            DocumentInputStream dis = poifsDir.createDocumentInputStream("FileHeader");
            dis.skip(36);
            byte[] property = new byte[4];
            dis.read(property); // 레코드 헤더를 읽는다

            if (poifsDir.hasEntry("BodyText")) {
                return true;
            }

        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isHWP50File2", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isHWPMLFile(byte[] content) {
        int contentLen = content.length;
        int subBytesLen = 0x2000;
        if (contentLen < subBytesLen) {
            return false;
        }

        byte[] firstBytes = ByteUtil.subBytes(content, 0, subBytesLen);
        int pos = ByteUtil.find(firstBytes, HWPML_MARKER);
        if (pos < 0) {
            return false;
        }

        return true;
    }

    /**
     * zip bomb 확인 X
     *
     * @param content
     * @return
     */
    private static boolean isHWPXFile(File file) {

        ZipSecureFile doc = null;
        try {
            doc = new ZipSecureFile(file);
            Enumeration<ZipArchiveEntry> entries = doc.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();
                try (ZipArchiveThresholdInputStream zatis = doc.getInputStream(entry)) {
                    if ("mimetype".equals(entry.getName())) {
                        byte[] content = IOUtils.toByteArray(zatis);
                        return ByteUtil.startWith(content, HWPX_MARKER);
                    }
                }
            }
            doc.close();
            return false;
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isHWPXFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                if (doc != null) {
                    doc.close();
                }
            } catch (Exception ex) {
                Log.writeLog(Log.WARN, "FileTypeUtil", "isHWPXFile", ex.getMessage(), false, 30100);
            }
        }
    }

    /**
     * owpml인지 확인 HWPX와 동일한 구조
     *
     * @param content
     * @return
     */
    private static boolean isOWPMLFile(File file) {
        return isHWPXFile(file);
    }

    /**
     * ****************PDF*****************************
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isPDFFile(byte[] content) {
        int contentLen = content.length;
        int subBytesLen = 5;
        if (contentLen < subBytesLen) {
            return false;
        }

        byte[] firstBytes = ByteUtil.subBytes(content, 0, subBytesLen);
        int pos = ByteUtil.find(firstBytes, PDF_MARKER);
        int pos2 = ByteUtil.find(firstBytes, FDF_MARKER);

        if (pos < 0 && pos2 < 0) {
            return false;
        }
        return true;
    }

    /**
     * ****************MS-OFFICE*****************************
     */
    /**
     * support for old (Word 6 / Word 95) files.
     *
     * @param file
     * @return
     */
    private static boolean isHWPFOldDoc(File file) {

        try (HWPFOldDocument doc = new HWPFOldDocument(new POIFSFileSystem(new FileInputStream(file)))) {
            if (doc.getFileInformationBlock().getFibBase().getNFib() >= 106) {
                return true;
            } else {
                return true;
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isHWPFOldDoc", e.getMessage(), false, 30100);
            return false;
        }

    }

    /**
     *
     * @param file
     * @return
     */
    private static boolean isHWPDoc(File file) {

        try (HWPFDocument doc = new HWPFDocument(new FileInputStream(file))) {

            if (doc.getFileInformationBlock().getFibBase().getNFib() < 106) {
                return false;
            } else {
                return true;
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "extraction", "document-catcher", e.getMessage(), false, 30100);
            return false;
        }

    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isDOCFile(byte[] content) {

        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);

        try {
            POIFSFileSystem pfs = new POIFSFileSystem(pis);
            DirectoryNode poifsDir = pfs.getRoot();
            if (poifsDir.hasEntry("WordDocument")) {
                return true;
            }

        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isDOCFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isDOCXFile(byte[] content) {

        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);

        try {
            OPCPackage pkg = OPCPackage.open(pis);

            PackageRelationshipCollection core
                    = pkg.getRelationshipsByType(PackageRelationshipTypes.CORE_DOCUMENT);
            if (core.size() != 1) {
                return false;
            }
            PackagePart corePart = pkg.getPart(core.getRelationship(0));

            for (XWPFRelation rel : XWPFWordExtractor.SUPPORTED_TYPES) {
                if (corePart.getContentType().equals(rel.getContentType())) {
                    return true;
                }
            }

        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isDOCXFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param path
     * @return
     */
    private static boolean isDOCXFile(String path) {

        try {
            File f = new File(path);
            OPCPackage pkg = OPCPackage.open(f.toString(), org.apache.poi.openxml4j.opc.PackageAccess.READ);

            PackageRelationshipCollection core
                    = pkg.getRelationshipsByType(PackageRelationshipTypes.CORE_DOCUMENT);
            if (core.size() != 1) {
                return false;
            }
            PackagePart corePart = pkg.getPart(core.getRelationship(0));

            for (XWPFRelation rel : XWPFWordExtractor.SUPPORTED_TYPES) {
                if (corePart.getContentType().equals(rel.getContentType())) {
                    return true;
                }
            }

        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isDOCXFile", e.getMessage(), false, 30100);
            return false;
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isPPTFile(byte[] content) {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);

        try {
            POIFSFileSystem pfs = new POIFSFileSystem(pis);
            DirectoryNode poifsDir = pfs.getRoot();
            if (poifsDir.hasEntry("PowerPoint Document")) {
                return true;
            }

        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isPPTFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    private static boolean isPPTXFile(byte[] content) {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);
        try {

            OPCPackage pkg = OPCPackage.open(pis);

            PackageRelationshipCollection core
                    = pkg.getRelationshipsByType(PackageRelationshipTypes.CORE_DOCUMENT);
            if (core.size() != 1) {
                return false;
            }

            PackagePart corePart = pkg.getPart(core.getRelationship(0));
            if (XSLFRelation.getInstance(corePart.getContentType()) != null) {
                return true;
            }
            XSLFRelation[] SUPPORTED_TYPES = new XSLFRelation[]{
                XSLFRelation.MAIN, XSLFRelation.MACRO, XSLFRelation.MACRO_TEMPLATE,
                XSLFRelation.PRESENTATIONML, XSLFRelation.PRESENTATIONML_TEMPLATE,
                XSLFRelation.PRESENTATION_MACRO};

            for (XSLFRelation rel : SUPPORTED_TYPES) {
                if (corePart.getContentType().equals(rel.getContentType())) {
                    return true;
                }
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isPPTXFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isXLSFile(byte[] content) {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);

        try {

            POIFSFileSystem pfs = new POIFSFileSystem(pis);
            DirectoryNode poifsDir = pfs.getRoot();
            if (poifsDir.hasEntry("Workbook")) {
                return true;
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isXLSFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     *
     * @param content
     * @return
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isXLSXFile(byte[] content) {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        PushbackInputStream pis = new PushbackInputStream(bais, 8);
        try {
            OPCPackage pkg = OPCPackage.open(pis);

            PackageRelationshipCollection core
                    = pkg.getRelationshipsByType(PackageRelationshipTypes.CORE_DOCUMENT);
            if (core.size() != 1) {
                return false;
            }

            PackagePart corePart = pkg.getPart(core.getRelationship(0));

            // Is it XSSF?
            for (XSSFRelation rel : XSSFExcelExtractor.SUPPORTED_TYPES) {
                if (corePart.getContentType().equals(rel.getContentType())) {
                    return true;
                }
            }
        } catch (Exception e) {
            Log.writeLog(Log.WARN, "FileTypeUtil", "isXLSXFile", e.getMessage(), false, 30100);
            return false;
        } finally {
            try {
                pis.close();
            } catch (Exception e) {
                ;
            }
        }
        return false;
    }

    /**
     * ****************RTF*****************************
     */
    /**
     *
     * @param content
     * @return
     */
    private static boolean isRTFFile(byte[] content) {
        if (ByteUtil.startWith(content, RTF_HEADER) == true) {
            return true;
        }
        return false;
    }

}
