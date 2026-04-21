/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import lombok.Data;
import org.apache.poi.hpsf.Property;
import org.apache.poi.hpsf.PropertySet;
import org.apache.poi.poifs.filesystem.DirectoryNode;
import org.apache.poi.poifs.filesystem.DocumentEntry;
import org.apache.poi.poifs.filesystem.DocumentInputStream;
import org.apache.poi.poifs.filesystem.DocumentNode;
import org.apache.poi.poifs.filesystem.POIFSDocument;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

/**
 *
 * @author madhatter
 */
@Data
public class HWPOLEData {
    
    private static final String CONTENTS = "Contents";
    private String fileName;
    private String extenstion;

    /**
     * 
     * @param oleData
     * @throws Exception 
     */
    public HWPOLEData(byte[] oleData) throws Exception{
        
        //https://poi.apache.org/components/slideshow/how-to-shapes.html#OLE
        //https://github.com/apache/poi/blob/trunk/poi-scratchpad/src/main/java/org/apache/poi/hslf/record/ExOleObjStg.java#L157
        //https://www.javatips.net/api/poi-master/poi-trunk/src/scratchpad/testcases/org/apache/poi/hslf/record/TestExOleObjStg.java
        //https://stackoverflow.com/questions/2849102/embedding-hssfexcel-into-hslfppt-using-apache-poi
        
        try {
            final String OLESTREAM_NAME = "\u0001Ole";
            
            byte[] copy = new byte[oleData.length-4];
            System.arraycopy(oleData, 4, copy, 0, oleData.length - 4);
            InputStream is = new ByteArrayInputStream(copy);
            POIFSFileSystem fs = new POIFSFileSystem(is);
            DirectoryNode root = fs.getRoot();

            if(root.hasEntry("Contents")) {      
                DocumentEntry content = (DocumentEntry)root.getEntry("Contents");
 
                
                POIFSDocument sd = new POIFSDocument((DocumentNode)content);

//                System.out.println(sd.getShortDescription());
//                for(Object object : sd.getViewableArray()) {
//                    System.out.println(object);
//                }
//                
//                try (DocumentInputStream dis = new DocumentInputStream(content)) {
//                    int oleContentsSize = dis.available();
//                    byte[] oleContent = new byte[oleContentsSize];
//                    dis.readFully(oleContent);
//                    
//                    try {
//                        oleContent = CommonUtil.uncompress(oleContent);
//                    } catch (Exception ex) {
//                        ;
//                    }
//                    
//                    POIFSDocument sd = new POIFSDocument("content", fs, new ByteArrayInputStream(oleContent) );
//
//                    Iterator<ByteBuffer> it = sd.iterator();
//                    while(it.hasNext()) {
//                        ByteBuffer byteBuffer = it.next();
//                        
//                        byte temp[] = new byte[512];
//                        
//                        byteBuffer.get(temp, 0, byteBuffer.limit() - byteBuffer.position());
//                        System.out.println(Arrays.toString(temp));
//                        
//                    
//                    }
//                   
//                    
//                    
//
////                    for(int i =0; i< 64; i++) {
////                        System.out.print(String.format("%02X, ", oleContent[i]));
////                    }
////                    System.out.print("\n");
////                    
////                    
////                    long longrecordHeader = LittleEndian.getUInt(oleContent, 4);
////                    int recordID = (int) longrecordHeader & 0x3FF;
////                    int recordSize = (int) (longrecordHeader >> 10) & 0x3FF;
////                    int recordLevel = (int) (longrecordHeader >> 20) & 0xFFF;
////                    
////                    System.out.println(recordID + ", " + recordLevel + ", " + recordSize);
////                    
////                    if (recordSize == 0xFFF) { 
////                        System.out.println("AAAAA");
////                    }
//                }
                
            }
//            
            
////            ExOleObjStg oleStg = new ExOleObjStg();
////            oleStg.setData(copy);
////            System.out.println("oleStg : " + RecordTypes.forTypeID(Long.valueOf(oleStg.getRecordType()).intValue()));
//            
//            HSLFSlideShow ss = new HSLFSlideShow();
//            HSLFSlide slide = ss.createSlide();
//            ss.addEmbed(fs);
//            
//
////            for(Record re : ss.getMostRecentCoreRecords()) {
////                ByteArrayOutputStream out = new ByteArrayOutputStream();
////                re.writeOut(out);
////                
////                System.out.println("Record = " + RecordTypes.forTypeID(Long.valueOf(re.getRecordType()).intValue()));
////            }
////            
//            ExObjList exObjList = ss.getDocumentRecord().getExObjList(false);
//            
//            if(exObjList != null) {
//                for (Record record : exObjList.getChildRecords()) {
//                    
//                    if(record instanceof ExObjListAtom) {
//                        ExObjListAtom exObjListAtom = (ExObjListAtom)record;
//                        System.out.println(exObjListAtom.getObjectIDSeed());
//                      
//                    } else if (record instanceof ExEmbed) {
//                        ExEmbed exEmbed = (ExEmbed) record;
//                        ExOleObjAtom exOleObjAtom = exEmbed.getExOleObjAtom();
//                        
//                    }
//                }
//            }
            
        
        }catch(Exception e) {
                    
            e.printStackTrace();
        }
    }
    /**
     * 
     * @param bis 
     */
    private void parseChartContent(byte[] content) throws Exception{

        
        
//        ArrayList<Integer> result = new ArrayList(content.length);
//        ByteArrayInputStream bais = new ByteArrayInputStream(content);
//        BufferedInputStream bis = new BufferedInputStream(bais);
//        
//        
//        while (true) {
//            byte[] ch = new byte[2];
//            int byteNum = bis.read(ch);
//            
//            if (byteNum == -1) {
//                break;
//            }
//            
//            //int chInt = (int) ((ch[0] & 0xffL) | (ch[1] & 0xffL) << 8);
//            
//            int chInt = LittleEndian.getUShort(ch);
//            
//            result.add(chInt);
//            
//        }
//       
//        StringBuilder sb = new StringBuilder(result.size());
//        for (int i = 0; i < result.size(); i++) {
//            int codePoint = result.get(i);
//            sb.append((char) codePoint);
//        }
//        System.out.println(sb.toString());
        
    }
}
