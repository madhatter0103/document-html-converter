/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.converter;

import madhatter.document.html.converver.constant.CommonConstant;
import madhatter.document.html.converver.constant.HWPCTRLConstant;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.CTRL_SECD;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_ARC;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_CUR;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_ELL;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_EQED;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_GSO;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_LINE;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_OLE;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_PICTURE;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_POL;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_RECT;
import static madhatter.document.html.converver.constant.HWPCTRLConstant.ENTITY_CTRL_TABLE;
import madhatter.document.html.converver.constant.HWPFieldCTRLConstant;
import madhatter.document.html.converver.constant.HWPXConstant;
import static madhatter.document.html.converver.constant.HWPXConstant.TABLE;
import madhatter.document.html.converver.hwp.model.HWPPageConfig;
import madhatter.document.html.converver.hwp.model.HWPTagInfo;
import madhatter.document.html.converver.log.DocumentHtmlConverterException;
import madhatter.document.html.converver.log.Log;
import madhatter.document.html.converver.model.ClassStyle;
import madhatter.document.html.converver.util.BitFlag;
import madhatter.document.html.converver.util.ByteUtil;
import madhatter.document.html.converver.util.CommonUtil;
import madhatter.document.html.converver.util.HWPUtil;
import java.awt.Point;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import lombok.Data;
import org.apache.poi.util.LittleEndian;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/**
 *
 * @author madhatter
 */
@Data
public class HWPSectionParser {

    private static final int HWPTAG_BEGIN = 0x010;
    private static final String PAGE_DEFAULT_CLASS = CommonConstant.PAGE_DEFAULT_CLASS.toString();

    private List<Document> sectionDocs;
    private Document sectionDoc;

    private List<ClassStyle> classStyles;
    private List<HWPPageConfig> pageConfigs;
    //internal use
    private String ctrlType;

    /**
     *
     * @param classStyles
     * @param pageConfigs
     * @throws Exception
     */
    public HWPSectionParser(List<ClassStyle> classStyles, List<HWPPageConfig> pageConfigs) throws Exception {
        //section 바이너리 저장용
        this.sectionDocs = new ArrayList<>();
        this.classStyles = classStyles;
        this.pageConfigs = pageConfigs;

    }

    /**
     *
     * @param section
     * @throws Exception
     */
    public void parseSection(BufferedInputStream section) throws Exception {

        HWPTagInfo tagInfo = new HWPTagInfo();
        BufferedInputStream bis = null;
        Element lastParagraph = null;
        Element upperRun = null;
        Element run = null;
        Element commonProperty = null;
        Element entityProperty = null;
        Element subList = null;
        int offset = 0;
        
        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
            this.sectionDoc = docBuilder.newDocument();
            Element sectionRoot = sectionDoc.createElement(HWPXConstant.SECTION.getValue());
            sectionDoc.appendChild(sectionRoot);

            while (true) {
                if (!tagInfo.readTagInfo(section)) {
                    break;
                }
                byte[] record = new byte[tagInfo.getRecordSize()];
                section.read(record);
                //System.out.println(tagInfo.getRecordLevel() + " : " + tagInfo.getRecordName());

                switch (tagInfo.getRecordID()) {
                    case HWPTAG_BEGIN + 50: //문단 헤더
                        Element paragraph = sectionDoc.createElement(HWPXConstant.PARAGRAPH.getValue());
                        paragraph.setAttribute("id", String.valueOf(LittleEndian.getUInt(record, 18)));
                        paragraph.setAttribute(HWPXConstant.PARAGRAPH_PROPERTY_ID_REF.getValue(), String.valueOf(LittleEndian.getShort(record, 8)));
                        paragraph.setAttribute("styleRefId", String.valueOf(LittleEndian.getUByte(record, 10)));
                        paragraph.setAttribute("lineInfoCount", String.valueOf(LittleEndian.getUShort(record, 16)));

                        run = sectionDoc.createElement(HWPXConstant.PARAGRAPH_RUN.getValue());
                        paragraph.appendChild(run);

                        if (tagInfo.getRecordLevel() == 0) {
                            lastParagraph = paragraph;
                            sectionRoot.appendChild(lastParagraph);
                            upperRun = run;
                            subList = null;
                        } else { //subList
                            if (subList != null) {
                                lastParagraph = paragraph;
                                subList.appendChild(lastParagraph);
                            }
                        }
                        break;
                    case HWPTAG_BEGIN + 51: //문단 텍스트
                        processTextRun(record, run);
                        break;
                    case HWPTAG_BEGIN + 52: //문단 글자 모양
                        offset = 0;
                        List<Integer> charShapeChangePosition = new ArrayList<>();
                        List<Integer> charShapeRefId = new ArrayList<>();

                        while (offset < record.length) {
                            charShapeChangePosition.add((int) LittleEndian.getUInt(record, offset));
                            offset += 4;
                            charShapeRefId.add((int) LittleEndian.getUInt(record, offset));
                            offset += 4;
                        }
                        run.setAttribute("charShapeChangePositions", charShapeChangePosition.stream().map(String::valueOf).collect(Collectors.joining(",")));
                        run.setAttribute("charShapeRefId", charShapeRefId.stream().map(String::valueOf).collect(Collectors.joining(",")));

                        break;
                    case HWPTAG_BEGIN + 53: //문단 레이아웃 (line seg)
                        int lines = record.length / 36;
                        if (lines > 0) {
                            Element lineSegArray = sectionDoc.createElement(HWPXConstant.PARAGRAPH_LINE_SEG_ARRAY.getValue());
                            for (int i = 0; i < lines; i++) {
                                Element lineSeg = sectionDoc.createElement(HWPXConstant.PARAGRAPH_LINE_SEG.getValue());
                                lineSeg.setAttribute(HWPXConstant.VERTPOS.getValue(), String.valueOf(LittleEndian.getUInt(record, 4 + (i * 36))));
                                lineSeg.setAttribute(HWPXConstant.VERTSIZE.getValue(), String.valueOf(LittleEndian.getUInt(record, 8 + (i * 36))));
                                lineSeg.setAttribute(HWPXConstant.TEXT_HEIGHT.getValue(), String.valueOf(LittleEndian.getUInt(record, 12 + (i * 36))));
                                lineSeg.setAttribute(HWPXConstant.SPACIING.getValue(), String.valueOf(LittleEndian.getUInt(record, 20 + (i * 36))));
                                lineSeg.setAttribute(HWPXConstant.HORZPOS.getValue(), String.valueOf(LittleEndian.getUInt(record, 24 + (i * 36))));
                                lineSeg.setAttribute(HWPXConstant.HORZSIZE.getValue(), String.valueOf(LittleEndian.getUInt(record, 28 + (i * 36))));

                                int mask = Long.valueOf(LittleEndian.getUInt(record, 32 + (i * 36))).intValue();
                                lineSeg.setAttribute(HWPXConstant.FIRST_LINE_OF_PAGE.getValue(), BitFlag.isOn(mask, 0) ? "TRUE" : "FALSE");
                                lineSeg.setAttribute(HWPXConstant.FIRST_LINE_OF_COLUMN.getValue(), BitFlag.isOn(mask, 1) ? "TRUE" : "FALSE");
                                lineSeg.setAttribute(HWPXConstant.INDENT.getValue(), BitFlag.isOn(mask, 20) ? "TRUE" : "FALSE");

                                lineSegArray.appendChild(lineSeg);
                            }
                            lastParagraph.appendChild(lineSegArray);
                        }
                        break;
                    case HWPTAG_BEGIN + 54: //문단 영역 태그 (형광펜, 교정부호)
                        break;
                    case HWPTAG_BEGIN + 55: //개체 공통 속성, 컨트롤헤더 (개체 및 개체 이외) ////CTRL_ATNO, CTRL_FN,
                        if (tagInfo.getRecordLevel() == 1) {
                            run = upperRun;
                        }
                        Element property = parseCommonProperties(record, tagInfo.getRecordLevel(), run);
                        if (property != null) {
                            commonProperty = property;
                        }
                        
                        break;
                    case HWPTAG_BEGIN + 56: //문단 리스트 헤더 
                        Element parent = null;
                        if(commonProperty != null && commonProperty.getTagName().equalsIgnoreCase(HWPXConstant.TABLE.getValue())) {    
                            if(!commonProperty.getAttribute("tagLevel").isEmpty() && tagInfo.getRecordLevel() != Integer.parseInt(commonProperty.getAttribute("tagLevel"))) {
                                parent = CommonUtil.findClosestParent(commonProperty, HWPXConstant.TABLE.getValue(), tagInfo.getRecordLevel());
                            }
                        }                       
                        if(parent != null) {
                            commonProperty = parent;
                        }
                        subList = parseParagraphListHeader(record, tagInfo.getRecordLevel(), commonProperty);
                        break;
                    case HWPTAG_BEGIN + 57: //용지 설정
                        HWPPageConfig pageConfig = new HWPPageConfig();
                        ClassStyle cs = new ClassStyle();
                        cs.setStyleName(PAGE_DEFAULT_CLASS);
                        pageConfig.setWidth(LittleEndian.getUInt(record, 0));
                        pageConfig.setHeight(LittleEndian.getUInt(record, 4));
                        pageConfig.setMarginLeft(LittleEndian.getUInt(record, 8));
                        pageConfig.setMarginRight(LittleEndian.getUInt(record, 12));
                        pageConfig.setMarginTop(LittleEndian.getUInt(record, 16));
                        pageConfig.setMarginBottom(LittleEndian.getUInt(record, 20));
                        pageConfig.setMarginHeader(LittleEndian.getUInt(record, 24));
                        pageConfig.setMarginFooter(LittleEndian.getUInt(record, 28));

                        pageConfig.setPaperHorizontal(BitFlag.isOn(Long.valueOf(LittleEndian.getUInt(record, 28)).intValue(), 0));
                        pageConfig.setEditMethod(BitFlag.getBitValueFromBinaryStringFormat(Long.valueOf(LittleEndian.getUInt(record, 28)).intValue(), 1, 2));

                        this.pageConfigs.add(pageConfig);

                        cs.setResource(HWPHTMLExtractor.extractPageProperty(record));
                        if (!isContainedClassStyle(cs.getStyleName())) {
                            this.classStyles.add(cs);
                        }
                        break;
                    case HWPTAG_BEGIN + 58: //각주/미주 모양
                        break;
                    case HWPTAG_BEGIN + 59: //쪽 테두리 배경
                        break;
                    case HWPTAG_BEGIN + 60: //요소속성 그리기 개체(표, 선, 사각형, 타원, 호, 다각형, 곡선)/OLE/그림/컨테이너  
                        if (commonProperty != null) {
                            entityProperty = parseEntityProperties(record, tagInfo.getRecordLevel(), commonProperty);
                            commonProperty = entityProperty;
                        }
                        break;
                    case HWPTAG_BEGIN + 61: //테이블
                        if (commonProperty != null && commonProperty.getNodeName().equalsIgnoreCase(HWPXConstant.TABLE.getValue())) {
                            Element table = commonProperty;
                            Element inMargin = sectionDoc.createElement(HWPXConstant.IN_MARGIN.getValue());
                            table.appendChild(inMargin);
                            table.setAttribute("tagLevel", String.valueOf(tagInfo.getRecordLevel()));
                            offset = 0;
                            offset += 4;
                            table.setAttribute("rowCnt", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            table.setAttribute("colCnt", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 4;
                            inMargin.setAttribute("left", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            inMargin.setAttribute("right", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            inMargin.setAttribute("top", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            inMargin.setAttribute("bottom", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            offset += 2 * Integer.valueOf(table.getAttribute("rowCnt"));
                            table.setAttribute("borderFillIDRef", String.valueOf(LittleEndian.getUShort(record, offset)));
                            offset += 2;
                            
                        }
                        break;
                    case HWPTAG_BEGIN + 62: //line shape
                        setLineShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 63: //rect shape
                        setRectShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 64: //타원
                        setEllipseShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 65: //호
                        setArcShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 66: //다각형
                        setPolygonShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 67: //곡선
                        setCurveShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 68: //OLE (차트)
                        setOLEShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 69: //picture
                        setPictureShapeComponent(entityProperty, record);
                        break;
                    case HWPTAG_BEGIN + 70: //묶음개체= > 개체 요소 속성 뒤에 있고 여기에 있지 않음
                        break;
                    case HWPTAG_BEGIN + 71: //컨트롤 임의의 데이터 (컨트롤 필드 이름 또는 하이퍼 링크 정보)
                        break;
                    case HWPTAG_BEGIN + 72: //수식
                        setEQEDShapeComponent(commonProperty, record);
                        break;
                    default:
                        break;
                }
            } //while 

            this.sectionDocs.add(sectionDoc);
        } catch (Exception e) {
            e.printStackTrace();
            Log.writeLog(Log.WARN, HWPSectionParser.class.toGenericString(), "parseSection", e.getMessage());
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Log.writeLog(Log.WARN, HWPSectionParser.class.toGenericString(), "parseSection", ex.getMessage());
            }
        }
    }

    /**
     *
     * @param run
     * @throws Exception
     */
    public boolean resetRunText(Element run) throws Exception {

        try {
            if (!run.hasAttribute("charShapeChangePositions") || !run.hasAttribute("charShapeRefId")) {
                return false;
            }

            Element paragraph = (Element) run.getParentNode();
            //NodeList runTexts = run.getElementsByTagName(HWPXConstant.RUN_TEXT.getValue());
            int runTextCount = 0;
            Element firstRunText = null;
            for (int i = 0; i < run.getChildNodes().getLength(); i++) {
                if (run.getChildNodes().item(i).getNodeName().equalsIgnoreCase(HWPXConstant.RUN_TEXT.getValue())) {
                    runTextCount++;
                    if (firstRunText == null) {
                        firstRunText = (Element) run.getChildNodes().item(i);
                    }
                }
            }

            List<Integer> charShapeChangePosition = new ArrayList<>();
            List<Integer> charShapeRefId = new ArrayList<>();

            String[] charShapeChangePositions = run.getAttribute("charShapeChangePositions").split(",");
            String[] charShapeRefIds = run.getAttribute("charShapeRefId").split(",");

            for (String str : charShapeChangePositions) {
                charShapeChangePosition.add(Integer.parseInt(str));
            }
            for (String str : charShapeRefIds) {
                charShapeRefId.add(Integer.parseInt(str));
            }

            if (charShapeChangePosition.isEmpty()) {
                throw new DocumentHtmlConverterException("Invalid char Shape reference size. (0)", 30252);
            } else if (charShapeChangePosition.size() == 1) {
                run.setAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue(), String.valueOf(charShapeRefId.get(0)));
            } else {
                switch (runTextCount) {
                    case 0:
                        Log.writeLog(Log.WARN, HWPSectionParser.class.toGenericString(), "resetRunText",
                                String.format("N:0 relationship >> charShapeRefId size(%s), runText size (0)", charShapeChangePosition.size()));
                        run.setAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue(), String.valueOf(charShapeRefId.get(charShapeRefId.size() - 1)));
                        break;
                    case 1:
                        Element runText = firstRunText;
                        int start = 0,
                         end = 0;
                        for (int i = 0; i < charShapeChangePosition.size(); i++) {
                            Element newRun = run.getOwnerDocument().createElement(HWPXConstant.PARAGRAPH_RUN.getValue());
                            newRun.setAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue(), String.valueOf(charShapeRefId.get(i)));
                            start = charShapeChangePosition.get(i);
                            if (i < charShapeChangePosition.size() - 1) {
                                end = charShapeChangePosition.get(i + 1);
                            } else {
                                end = runText.getTextContent().length();
                            }
                            //[0, 16, 24, 28] 길이 9 /제25-71호 0~16 16 ~24 24~28   16~24에서 문제임
                            try {
                                if (start < runText.getTextContent().length() || end < runText.getTextContent().length()) {
                                    String str = "";
                                    if (start < end) {
                                        if (end > runText.getTextContent().length()) {
                                            str = runText.getTextContent().substring(start);
                                        } else {
                                            str = runText.getTextContent().substring(start, end);
                                        }
                                    } else {
                                        if (start < runText.getTextContent().length()) {
                                            str = runText.getTextContent().substring(start);
                                        }
                                    }

                                    Element newRunText = run.getOwnerDocument().createElement(HWPXConstant.RUN_TEXT.getValue());
                                    Text text = run.getOwnerDocument().createTextNode(str);
                                    newRunText.appendChild(text);
                                    newRun.appendChild(newRunText);
                                    paragraph.appendChild(newRun);
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                Log.writeLog(Log.WARN, HWPSectionParser.class.toGenericString(), "resetRunText", ex.getMessage());
                                throw new Exception(ex);
                            }
                        }
                        //paragraph.removeChild(run);
                        return true;
                    default:
                        Log.writeLog(Log.WARN, HWPSectionParser.class.toGenericString(), "resetRunText",
                                String.format("N:N relationship >> charShapeRefId size(%s), runText size (%s)", charShapeChangePosition.size(), runTextCount));
                        //N:N 조합의 예시는 없음. 가장 마지막 아이디로 디폴트 셋팅
                        run.setAttribute(HWPXConstant.CHAR_PROPERTY_ID_REF.getValue(), String.valueOf(charShapeRefId.get(charShapeRefId.size() - 1)));
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new DocumentHtmlConverterException(e.getMessage(), 30101);
        }
        return false;
    }

    /**
     *
     * @param record
     * @param parent
     * @throws Exception
     */
    private void processTextRun(byte[] record, Element run) throws Exception {

        ArrayList<Integer> result = new ArrayList(record.length);
        ByteArrayInputStream bais = new ByteArrayInputStream(record);
        BufferedInputStream bis = new BufferedInputStream(bais);

        while (true) {
            byte[] ch = new byte[2];
            int byteNum = bis.read(ch);

            if (byteNum == -1) {
                break;
            }
            int chInt = (int) ((ch[0] & 0xffL) | (ch[1] & 0xffL) << 8);
            byte[] temp = new byte[12];
            //특수 문자
            String type = "";
            if (chInt >= 0 && chInt <= 31) {
                switch (chInt) {
                    case 13:	//char, end of paragraph
                        //appendLineSeparator(result);
                        break;
                    case 10:    //char, end of line
                        break;
                    case 24:	//char, 하이픈
                        result.add(0x2d);
                        break;
                    case 30: //char, 묶음 빈칸
                    case 31: //char, 고정폭 빈칸 => 스페이스로 대체
                        result.add(0x20);
                        break;
                    case 5:  //reserved
                    case 6:
                    case 7:
                    case 8:  //title mark
                        break;
                    case 9: //inline 탭문자
                        bis.read(temp);
                        if (!result.isEmpty()) {
                            Element runText = sectionDoc.createElement(HWPXConstant.RUN_TEXT.getValue());
                            run.appendChild(runText);
                            Text text = sectionDoc.createTextNode(intArrayToString(result));
                            runText.appendChild(text);
                            Element runTextTab = sectionDoc.createElement(HWPXConstant.RUN_TEXT_TAB.getValue());
                            runText.appendChild(runTextTab);
                            runTextTab.setAttribute("width", String.valueOf(LittleEndian.getUShort(temp, 0)));
                            runTextTab.setAttribute("type", String.valueOf(LittleEndian.getUByte(temp, 5)));
                            result.clear();

                        }
                        bis.read(new byte[2]);
                        break;
                    case 19: //reserved
                    case 20:
                        break;

                    case 1:  //extended, reserved
                    case 2:  //extended, 구역/단정의
                    case 3:  //extended, 필드 시작
                    case 4:  //inline이라고 되어있지만 extend로 처리, 필드 끝
                    case 11: //extended 그리기 개체, 표
                    case 12: //extended, reserved
                    case 14: //extended, reserved
                    case 15: //extended, 숨은 설명
                    case 16: //extended, 머리/꼬리말
                    case 17: //extended, 각주/미주
                    case 18: //extended, 자동번호(각주,표) 
                    case 21: //extended, 페이지 컨트롤
                    case 22: //extended, 책갈피
                    case 23: //extended, 덧말/글자 겹침
                        bis.read(temp);
                        type = HWPUtil.make_4CHID(ByteUtil.getBytes(temp, 0, 4)).toUpperCase();
                        if (!result.isEmpty()) {
                            Element runText = sectionDoc.createElement(HWPXConstant.RUN_TEXT.getValue());
                            run.appendChild(runText);
                            if (type.equalsIgnoreCase("EQED")) {
                                runText.appendChild(sectionDoc.createTextNode(intArrayToString(result) + "[" + type + "]"));
                            } else {
                                runText.appendChild(sectionDoc.createTextNode(intArrayToString(result)));
                            }
                            result.clear();
                        }
                        bis.read(new byte[2]);
                        break;
                    default: //0, 10, 25~29
                        break;
                }
            } else {
                result.add(chInt);
            }

        }
        if (!result.isEmpty()) {
            Element runText = sectionDoc.createElement(HWPXConstant.RUN_TEXT.getValue());
            run.appendChild(runText);
            runText.appendChild(sectionDoc.createTextNode(intArrayToString(result)));
        }

    }

    /**
     *
     * @param record
     * @param recordLevel
     * @param common
     * @throws Exception
     */
    private Element parseEntityProperties(byte[] record, int recordLevel, Element common) throws Exception {
        int offset = 0;
        ctrlType = HWPUtil.make_4CHID(ByteUtil.getBytes(record, 0, 4)).toUpperCase();
        //System.out.println("parseEntityProperties = " + ctrlType + ", " + common.getNodeName());
        HWPCTRLConstant hwpCtrl = getCTRLConstant(ctrlType);
        if (recordLevel % 2 == 0) {  //GeneralShapeObject(컨테이너 하위 개체가 아닌 일반 개체) 인 경우 id가 2번 반복됨, 추후 그냥 바이트 비교를 하는게 나을 수도
            offset += 8; //4CHID mark
        } else {
            offset += 4;
        }

        Element groupOffset = sectionDoc.createElement(HWPXConstant.OFFSET.getValue());
        groupOffset.setAttribute("x", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        groupOffset.setAttribute("y", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        groupOffset.setAttribute("count", String.valueOf(LittleEndian.getShort(record, offset)));
        offset += 2;
        offset += 2;

        //초기사이즈
        Element originSize = sectionDoc.createElement(HWPXConstant.ORIGINAL_SIZE.getValue());
        originSize.setAttribute("width", String.valueOf(LittleEndian.getUInt(record, offset)));
        offset += 4;
        originSize.setAttribute("height", String.valueOf(LittleEndian.getUInt(record, offset)));
        offset += 4;

        //현재 폭  
        Element currentSize = sectionDoc.createElement(HWPXConstant.CURRENT_SIZE.getValue());
        currentSize.setAttribute("width", String.valueOf(LittleEndian.getUInt(record, offset)));
        offset += 4;
        currentSize.setAttribute("height", String.valueOf(LittleEndian.getUInt(record, offset)));
        offset += 4;

        //FILP
        int property = Long.valueOf(LittleEndian.getUInt(record, offset)).intValue();
        Element filp = sectionDoc.createElement(HWPXConstant.FLIP.getValue());
        filp.setAttribute("horizontal", BitFlag.isOn(property, 0) ? "TRUE" : "FALSE");
        filp.setAttribute("vertical", BitFlag.isOn(property, 1) ? "TRUE" : "FALSE");
        offset += 4;

        //ROTATION INFO
        Element rotaionInfo = sectionDoc.createElement(HWPXConstant.ROTATION_INFO.getValue());
        rotaionInfo.setAttribute("angle", String.valueOf(LittleEndian.getUShort(record, offset)));
        offset += 2;
        rotaionInfo.setAttribute("centerX", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        rotaionInfo.setAttribute("centerY", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;

        //랜더링 정보
        int matrixPairCount = LittleEndian.getUShort(record, offset);
        offset += 2;

        Element renderingInfo = sectionDoc.createElement(HWPXConstant.RENDERING_INFO.getValue());
        Element translateMatrix = sectionDoc.createElement(HWPXConstant.TRANSLATE_MATRIX.getValue());
        renderingInfo.appendChild(translateMatrix);

        for (int i = 0; i < 6; i++) {
            translateMatrix.setAttribute(String.format("e%d", i + 1), String.valueOf(LittleEndian.getDouble(record, offset)));
            offset += 8;
        }
        for (int i = 0; i < matrixPairCount; i++) {
            Element scaleMatrix = sectionDoc.createElement(HWPXConstant.SCALE_MATRIX.getValue());
            Element rotationMatrix = sectionDoc.createElement(HWPXConstant.ROTATION_MATRIX.getValue());
            renderingInfo.appendChild(scaleMatrix);
            renderingInfo.appendChild(rotationMatrix);

            for (int j = 0; j < 6; j++) {
                scaleMatrix.setAttribute(String.format("e%d", j + 1), String.valueOf(LittleEndian.getDouble(record, offset)));
                offset += 8;
            }
            for (int j = 0; j < 6; j++) {
                rotationMatrix.setAttribute(String.format("e%d", j + 1), String.valueOf(LittleEndian.getDouble(record, offset)));
                offset += 8;
            }
        }
        //개체 요소 끝
        //테두리 선 정보 시작 (11)
        Element lineShape = null;
        if (record.length > offset + 11) {
            lineShape = sectionDoc.createElement(HWPXConstant.LINE_SHAPE.getValue());
            lineShape.setAttribute("color", HWPHTMLExtractor.getRGBColor(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue()));
            offset += 4;
            lineShape.setAttribute("width", String.valueOf(LittleEndian.getShort(record, offset)));
            offset += 2;
            //lineShape.setAttribute("style", String.valueOf(LittleEndian.getInt(record, offset)));
            lineShape.setAttribute("style", String.valueOf(
                    BitFlag.getBitValueFromBinaryStringFormat(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue(), 0, 5)));
            offset += 4;
            //외곽선 스타일
            offset += 1;
        }

        //채우기 정보 시작
        Element fillBrush = null;
        if (record.length > offset + 6) {
            offset += 2; //문서에는 없으나 바이트 상 2바이트를 이동해서 체크하는것이 맞을 듯
            int fillType = Long.valueOf(LittleEndian.getUInt(record, offset)).intValue();
            offset += 4;
            //단색 채우기
            switch (fillType) {
                case 1:
                    //(fillType & 0x0000001) != 0
                    fillBrush = sectionDoc.createElement(HWPXConstant.FILL_BRUSH.getValue());
                    fillBrush.setAttribute("type", "MONO");
                    fillBrush.setAttribute("color", HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, offset)));
                    offset += 4;
                    fillBrush.setAttribute("patternColor", HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, offset)));
                    offset += 4;
                    offset += 4;
                    //그라데이션 채우기
                    break;
                case 4:
                    //(fillType & 0x0000004) != 0
                    offset += 10;
                    int colorCount = LittleEndian.getShort(record, offset);
                    offset += 2;
                    if (colorCount > 0 && colorCount > 2) {
                        offset += 4 * colorCount;
                        offset += 4 * colorCount;
                    }
                    //이미지 채우기
                    break;
                case 2:
                    //(fillType & 0x0000002) != 0
                    offset += 11;
                    int additionalFillCount = LittleEndian.getInt(record, offset);
                    offset += 4;
                    offset += additionalFillCount;
                    //채우기 없음    
                    break;
                default:
                    ;
                    break;
            }

        }

        Element elem = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) {
            elem = sectionDoc.createElement(HWPXConstant.DUMMY.getValue());
            common.appendChild(elem);
            elem.appendChild(groupOffset);
            elem.appendChild(originSize);
            elem.appendChild(currentSize);
            elem.appendChild(filp);
            elem.appendChild(rotaionInfo);
            if (lineShape != null) {
                elem.appendChild(lineShape);
            }
            if (fillBrush != null) {
                elem.appendChild(fillBrush);
            }
            elem.appendChild(renderingInfo);
        } else {
            common.appendChild(groupOffset);
            common.appendChild(originSize);
            common.appendChild(currentSize);
            common.appendChild(filp);
            common.appendChild(rotaionInfo);
            if (lineShape != null) {
                common.appendChild(lineShape);
            }
            if (fillBrush != null) {
                common.appendChild(fillBrush);
            }
            common.appendChild(renderingInfo);
        }

        switch (hwpCtrl) {
            case ENTITY_CTRL_ELL:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_ELLIPSE.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_ELLIPSE.getValue());
                }
                break;
            case ENTITY_CTRL_POL:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_POLYGON.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_POLYGON.getValue());
                }
                break;
            case ENTITY_CTRL_ARC:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_ARC.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_ARC.getValue());
                }
                break;
            case ENTITY_CTRL_CUR:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_CURVE.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_CURVE.getValue());
                }
                break;
            case ENTITY_CTRL_LINE:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_LINE.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_LINE.getValue());
                }
                break;
            case ENTITY_CTRL_RECT:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_RECT.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_RECT.getValue());
                }
                break;
            case ENTITY_CTRL_PICTURE:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_PICTURE.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_PICTURE.getValue());
                }
                break;
            case ENTITY_CTRL_OLE:
                if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue()) && elem != null) {
                    elem = (Element) sectionDoc.renameNode(elem, "", HWPXConstant.RUN_OLE.getValue());
                } else {
                    common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_OLE.getValue());
                }
                break;
            case ENTITY_CTRL_CON: //최상위 
                if (record.length > offset + 2) { //optional
                    int groupCount = LittleEndian.getUShort(record, offset);
                    common.setAttribute("shapeCount", String.valueOf(groupCount));
                    offset += 2;
                    if (record.length > offset + (groupCount * 4)) {
                        for (int i = 0; i < groupCount; i++) {
                            common.setAttribute(String.format("s%d", i), HWPUtil.make_4CHID(ByteUtil.getBytes(record, offset, 4)).toUpperCase());
                            offset += 4;
                        }
                    }
                }
                common = (Element) sectionDoc.renameNode(common, "", HWPXConstant.RUN_CONTAINER.getValue());
                break;
            case NONE:
                throw new DocumentHtmlConverterException(String.format("Unsupported Entity Control. (%s)", hwpCtrl.getValue()), 30249);
            default:
                throw new DocumentHtmlConverterException(String.format("Unsupported Entity Control. (%s)", hwpCtrl.getValue()), 30249);

        }

        return common;
    }

    /**
     *
     * @param record
     * @param recordLevel
     * @param parent
     * @return
     * @throws Exception
     */
    private Element parseCommonProperties(byte[] record, int recordLevel, Element run) throws Exception {
        String code = HWPUtil.make_4CHID(ByteUtil.getBytes(record, 0, 4));
        
        HWPFieldCTRLConstant fieldCtrl = getFieldCTRLConstant(code);
        if (fieldCtrl.equals(HWPFieldCTRLConstant.NONE)) {
            HWPCTRLConstant hwpCtrl = getCTRLConstant(code.toUpperCase());

            if (isCommonPropertyControl(hwpCtrl)) {
                //System.out.println("parseCommonProperties = " + code + "," + String.valueOf(LittleEndian.getUInt(record, 36)));
                ctrlType = code.toUpperCase();
                Element dummy = sectionDoc.createElement(HWPXConstant.DUMMY.getValue());
                dummy.setAttribute("ctrlId", String.valueOf(LittleEndian.getUInt(record, 0)));
                dummy.setAttribute("instanceId", String.valueOf(LittleEndian.getUInt(record, 36)));
                dummy.setAttribute("level", String.valueOf(recordLevel));

                Element inMargin = sectionDoc.createElement(HWPXConstant.IN_MARGIN.getValue()); //공식 문서와 다름 
                inMargin.setAttribute("top", String.valueOf(LittleEndian.getUShort(record, 8)));
                inMargin.setAttribute("right", String.valueOf(LittleEndian.getUShort(record, 10)));
                inMargin.setAttribute("left", String.valueOf(LittleEndian.getUShort(record, 12)));
                inMargin.setAttribute("bottom", String.valueOf(LittleEndian.getUShort(record, 14)));

                Element size = sectionDoc.createElement(HWPXConstant.SIZE.getValue());
                size.setAttribute("width", String.valueOf(LittleEndian.getUInt(record, 16)));
                size.setAttribute("height", String.valueOf(LittleEndian.getUInt(record, 20)));

                Element outMargin = sectionDoc.createElement(HWPXConstant.OUT_MARGIN.getValue());
                outMargin.setAttribute("top", String.valueOf(LittleEndian.getUShort(record, 28)));
                outMargin.setAttribute("right", String.valueOf(LittleEndian.getUShort(record, 30)));
                outMargin.setAttribute("left", String.valueOf(LittleEndian.getUShort(record, 32)));
                outMargin.setAttribute("bottom", String.valueOf(LittleEndian.getUShort(record, 34)));

                int property = Long.valueOf(LittleEndian.getUInt(record, 4)).intValue();
                Element pos = sectionDoc.createElement(HWPXConstant.POS.getValue());
                pos.setAttribute("vertRelTo", verRelToValue(BitFlag.getBitValueFromBinaryStringFormat(property, 3, 4)));
                pos.setAttribute("vertAlign", vertAlignValue(BitFlag.getBitValueFromBinaryStringFormat(property, 3, 4),
                        BitFlag.getBitValueFromBinaryStringFormat(property, 5, 7)));

                pos.setAttribute("horzRelTo", horzRelToValue(BitFlag.getBitValueFromBinaryStringFormat(property, 8, 9)));
                pos.setAttribute("horzAlign", horzAlignValue(BitFlag.getBitValueFromBinaryStringFormat(property, 8, 9),
                        BitFlag.getBitValueFromBinaryStringFormat(property, 10, 12)));

                int len = LittleEndian.getUShort(record, 42);
                if (len > 0) {
                    dummy.setAttribute("description", ByteUtil.wordArrayToString(ByteUtil.getBytes(record, 44, len * 2)));
                }
                switch (hwpCtrl) {
                    case CTRL_SECD:
                        Element secPr = sectionDoc.createElement(HWPXConstant.RUN_SECPR.getValue());
                        copyAttributes(dummy, secPr);
                        secPr.appendChild(size);
                        secPr.appendChild(inMargin);
                        secPr.appendChild(outMargin);
                        secPr.appendChild(pos);

                        Element paragraph = (Element) run.getParentNode();
                        if (paragraph.getElementsByTagName(HWPXConstant.RUN_SECPR.getValue()).getLength() == 0) {
                            //섹션 정보는 추가로 run 생성
                            Element newRun = sectionDoc.createElement(HWPXConstant.PARAGRAPH_RUN.getValue());
                            newRun.appendChild(secPr);
                            paragraph.insertBefore(newRun, run);
                            return secPr;
                        } else {
                            throw new DocumentHtmlConverterException("Two Section Properties cannot appear in one Document.", 30251);
                        }
                    case ENTITY_CTRL_GSO: //그리기 개체와 테이블이 같이 올때는 하나의 run에 올수 없다.
                        Element container = sectionDoc.createElement(HWPXConstant.RUN_GSO.getValue());
                        copyAttributes(dummy, container);
                        container.appendChild(size);
                        container.appendChild(inMargin);
                        container.appendChild(outMargin);
                        container.appendChild(pos);
                        run.appendChild(container);
                        return container;
                    case ENTITY_CTRL_TABLE:
                        Element table = sectionDoc.createElement(HWPXConstant.TABLE.getValue());
                        copyAttributes(dummy, table);
                        table.appendChild(size);
                        //table.appendChild(inMargin); //테이블은 표 개체 속성에 inMargin이 있음 
                        table.appendChild(outMargin);
                        table.appendChild(pos);
                        run.appendChild(table);
                        return table;
                    case ENTITY_CTRL_EQED:  //수식은 텍스트 하위로 삽입
                        NodeList runTexts = run.getElementsByTagName(HWPXConstant.RUN_TEXT.getValue());
                        for (int i = 0; i < runTexts.getLength(); i++) {
                            Element runText = (Element) runTexts.item(i);
                            if (((Element) runText).getElementsByTagName(HWPXConstant.RUN_EQUATION.getValue()).getLength() == 0
                                    && runText.getTextContent().contains(HWPCTRLConstant.ENTITY_CTRL_EQED.getValue())) {
                                Element eqed = sectionDoc.createElement(HWPXConstant.RUN_EQUATION.getValue());
                                copyAttributes(dummy, eqed);
                                eqed.appendChild(size);
                                eqed.appendChild(inMargin);
                                eqed.appendChild(outMargin);
                                eqed.appendChild(pos);
                                runText.appendChild(eqed);
                                return eqed;
                            }
                        }
                        break;
                    default:
                        break;

                }
            } else if (ctrlType.equalsIgnoreCase(HWPCTRLConstant.CTRL_FN.getValue())) {

            } else if (ctrlType.equalsIgnoreCase(HWPCTRLConstant.CTRL_ATNO.getValue())) {

            }
        } else { //필드 컨트롤인 경우
            long fieldCtrlId = LittleEndian.getUInt(record, 0);
        }
        return null;
    }

    /**
     *
     * @param common
     * @param record
     */
    private void setLineShapeComponent(Element common, byte[] record) {

        Element line = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())) {
            line = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())
                        && (child.getElementsByTagName(HWPXConstant.START_POINT.getValue()).getLength() == 0
                        || child.getElementsByTagName(HWPXConstant.END_POINT.getValue()).getLength() == 0)) {
                    line = child;
                }
            }
        }

        Element startPoint = sectionDoc.createElement(HWPXConstant.START_POINT.getValue());
        startPoint.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 0)));
        startPoint.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 4)));
        startPoint.setAttribute("flag", String.valueOf(LittleEndian.getUShort(record, 16)));
        Element endPoint = sectionDoc.createElement(HWPXConstant.END_POINT.getValue());
        endPoint.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 8)));
        endPoint.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 12)));

        line.insertBefore(startPoint, line.getLastChild());
        line.insertBefore(endPoint, line.getLastChild());
    }

    /**
     *
     * @param common
     * @param record
     */
    private void setRectShapeComponent(Element common, byte[] record) {

        Element rect = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())) {
            rect = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())
                        && child.getElementsByTagName(String.format("%s%d", HWPXConstant.POINT.getValue(), 0)).getLength() == 0) {
                    rect = child;
                }
            }
        }
        rect.setAttribute("radius", String.valueOf(record[0]));
        for (int i = 0; i < 4; i++) {
            Element point = sectionDoc.createElement(String.format("%s%d", HWPXConstant.POINT.getValue(), i));
            point.setAttribute("x", String.valueOf(LittleEndian.getInt(record, i * 8 + 1)));
            point.setAttribute("y", String.valueOf(LittleEndian.getInt(record, i * 8 + 5)));
            rect.insertBefore(point, rect.getLastChild());
        }

    }

    /**
     *
     * @param common
     * @param record
     */
    private void setEllipseShapeComponent(Element common, byte[] record) {
        Element ellipse = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())) {
            ellipse = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())
                        && child.getElementsByTagName(HWPXConstant.CENTER_POINT.getValue()).getLength() == 0) {
                    ellipse = child;
                }
            }
        }

        int property = Long.valueOf(LittleEndian.getUInt(record, 0)).intValue();
        ellipse.setAttribute("arcIntervalReCal", BitFlag.isOn(property, 0) ? "TRUE" : "FALSE");
        ellipse.setAttribute("arcChanged", BitFlag.isOn(property, 1) ? "TRUE" : "FALSE");
        ellipse.setAttribute("arcType", String.valueOf(BitFlag.getBitValueFromBinaryStringFormat(property, 2, 9)));

        Element centerPoint = sectionDoc.createElement(HWPXConstant.CENTER_POINT.getValue());
        centerPoint.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 4)));
        centerPoint.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 8)));
        ellipse.insertBefore(centerPoint, ellipse.getLastChild());

        Element axPoint1 = sectionDoc.createElement(HWPXConstant.AX_POINT.getValue() + "1");
        axPoint1.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 12)));
        axPoint1.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 16)));
        ellipse.insertBefore(axPoint1, ellipse.getLastChild());

        Element axPoint2 = sectionDoc.createElement(HWPXConstant.AX_POINT.getValue() + "2");
        axPoint2.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 20)));
        axPoint2.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 24)));
        ellipse.insertBefore(axPoint2, ellipse.getLastChild());

        Element startPoint1 = sectionDoc.createElement(HWPXConstant.START_POINT.getValue() + "1");
        startPoint1.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 28)));
        startPoint1.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 32)));
        ellipse.insertBefore(startPoint1, ellipse.getLastChild());

        Element endPoint1 = sectionDoc.createElement(HWPXConstant.END_POINT.getValue() + "1");
        endPoint1.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 36)));
        endPoint1.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 40)));
        ellipse.appendChild(endPoint1);

        Element startPoint2 = sectionDoc.createElement(HWPXConstant.START_POINT.getValue() + "2");
        startPoint2.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 44)));
        startPoint2.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 48)));
        ellipse.insertBefore(startPoint2, ellipse.getLastChild());

        Element endPoint2 = sectionDoc.createElement(HWPXConstant.END_POINT.getValue() + "2");
        endPoint2.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 52)));
        endPoint2.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 56)));
        ellipse.insertBefore(endPoint2, ellipse.getLastChild());

    }

    /**
     *
     * @param common
     * @param record
     */
    private void setArcShapeComponent(Element common, byte[] record) {

        Element arc = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())) {
            arc = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())
                        && child.getElementsByTagName(String.format("%s%d", HWPXConstant.CENTER_POINT.getValue(), 0)).getLength() == 0) {
                    arc = child;
                }
            }
        }
        //공식 문서에는 길이가 28이나 실제 사이즈는 25 (속성이 1바이트라고 간주 해야함)
        Element centerPoint = sectionDoc.createElement(HWPXConstant.CENTER_POINT.getValue());
        centerPoint.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 1)));
        centerPoint.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 5)));
        arc.insertBefore(centerPoint, arc.getLastChild());

        Element axPoint1 = sectionDoc.createElement(HWPXConstant.AX_POINT.getValue() + "1");
        axPoint1.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 9)));
        axPoint1.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 13)));
        arc.insertBefore(axPoint1, arc.getLastChild());

        Element axPoint2 = sectionDoc.createElement(HWPXConstant.AX_POINT.getValue() + "2");
        axPoint2.setAttribute("x", String.valueOf(LittleEndian.getInt(record, 17)));
        axPoint2.setAttribute("y", String.valueOf(LittleEndian.getInt(record, 21)));
        arc.insertBefore(axPoint2, arc.getLastChild());
    }

    /**
     *
     * @param common
     * @param record
     */
    private void setPolygonShapeComponent(Element common, byte[] record) {

        Element polygon = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())) {
            polygon = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())
                        && child.getElementsByTagName(String.format("%s%d", HWPXConstant.POINT.getValue(), 0)).getLength() == 0) {
                    polygon = child;
                }
            }
        }

        int offset = 0;
        int count = Long.valueOf(LittleEndian.getUInt(record, offset)).intValue();
        offset += 4; //count 값이 2가 아니고 4임 (문서와 다름) 
        for (int i = 0; i < count; i++) {
            Element point = sectionDoc.createElement(String.format("%s%d", HWPXConstant.POINT.getValue(), i));
            point.setAttribute("x", String.valueOf(LittleEndian.getInt(record, offset)));
            offset += 4;
            point.setAttribute("y", String.valueOf(LittleEndian.getInt(record, offset)));
            offset += 4;
            polygon.insertBefore(point, polygon.getLastChild());

        }
    }

    /**
     *
     * @param common
     * @param record
     */
    private void setCurveShapeComponent(Element common, byte[] record) {
        Element curve = null;

        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())) {
            curve = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())
                        && child.getElementsByTagName(String.format("%s%d", HWPXConstant.SEGMENT.getValue(), 0)).getLength() == 0) {
                    curve = child;
                }
            }
        }
        int offset = 0;
        int count = LittleEndian.getShort(record, 0);
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            points.add(new Point(LittleEndian.getInt(record, i * 8 + 2), LittleEndian.getInt(record, i * 8 + 6)));
            offset = i * 8 + 6;
        }
        offset += 4;
        for (int i = 0; i < count; i++) {
            Element seg = sectionDoc.createElement(String.format("%s%d", HWPXConstant.SEGMENT.getValue(), i));
            seg.setAttribute("type", ((int) LittleEndian.getUByte(record, offset)) == 1 ? "CURVE" : "LINE");
            seg.setAttribute("x", String.valueOf(points.get(i).x));
            seg.setAttribute("y", String.valueOf(points.get(i).y));
            offset += 1;
            curve.insertBefore(seg, curve.getLastChild());
        }

    }

    /**
     *
     * @param common
     * @param record
     */
    private void setOLEShapeComponent(Element common, byte[] record) {

        Element ole = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_OLE.getValue())) {
            ole = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_OLE.getValue())
                        && child.getElementsByTagName(HWPXConstant.EXTENT.getValue()).getLength() == 0) {
                    ole = child;
                }
            }
        }
        int offset = 0;
        offset += 4;
        Element extent = sectionDoc.createElement(HWPXConstant.EXTENT.getValue());
        extent.setAttribute("x", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        extent.setAttribute("y", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        ole.insertBefore(extent, ole.getLastChild());

        ole.setAttribute("binaryItemIDRef", String.valueOf(LittleEndian.getShort(record, offset)));
        offset += 2;

        Element lineShape = sectionDoc.createElement(HWPXConstant.LINE_SHAPE.getValue());
        lineShape.setAttribute("color", HWPHTMLExtractor.getRGBColor(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue()));
        offset += 4;
        lineShape.setAttribute("width", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        lineShape.setAttribute("style", String.valueOf(BitFlag.getBitValueFromBinaryStringFormat(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue(), 0, 5)));

        if (ole.getElementsByTagName(HWPXConstant.LINE_SHAPE.getValue()).getLength() == 0) {
            ole.insertBefore(lineShape, ole.getLastChild());
        }

    }

    /**
     *
     * @param common
     * @param record
     */
    private void setPictureShapeComponent(Element common, byte[] record) {

        Element picture = null;
        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_PICTURE.getValue())) {
            picture = common;
        } else if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CONTAINER.getValue())) { //group
            NodeList childNodes = common.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Element child = (Element) childNodes.item(i);
                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_PICTURE.getValue())
                        && child.getElementsByTagName(HWPXConstant.CONTENT_IMAGE.getValue()).getLength() == 0) {
                    picture = child;
                }
            }
        }
        int offset = 0;
        Element lineShape = sectionDoc.createElement(HWPXConstant.LINE_SHAPE.getValue());
        lineShape.setAttribute("color", HWPHTMLExtractor.getRGBColor(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue()));
        offset += 4;
        lineShape.setAttribute("width", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        lineShape.setAttribute("style", String.valueOf(BitFlag.getBitValueFromBinaryStringFormat(Long.valueOf(LittleEndian.getUInt(record, offset)).intValue(), 0, 5)));
        offset += 4;
        if (picture.getElementsByTagName(HWPXConstant.LINE_SHAPE.getValue()).getLength() == 0) {
            picture.appendChild(lineShape);
        }

        Element imageRect = sectionDoc.createElement(HWPXConstant.IMAGE_RECT.getValue());
        for (int i = 0; i < 4; i++) {
            Element point = sectionDoc.createElement(String.format("%s%d", HWPXConstant.POINT.getValue(), i));
            point.setAttribute("x", String.valueOf(LittleEndian.getInt(record, offset)));
            offset += 4;
            point.setAttribute("y", String.valueOf(LittleEndian.getInt(record, offset)));
            offset += 4;
            imageRect.appendChild(point);
        }
        picture.appendChild(imageRect);

        Element imageClip = sectionDoc.createElement(HWPXConstant.IMAGE_CLIP.getValue());
        imageClip.setAttribute("left", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        imageClip.setAttribute("top", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        imageClip.setAttribute("right", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        imageClip.setAttribute("bottom", String.valueOf(LittleEndian.getInt(record, offset)));
        offset += 4;
        picture.appendChild(imageClip);

        Element inMargin = sectionDoc.createElement(HWPXConstant.IN_MARGIN.getValue()); //공식 문서와 다름 
        inMargin.setAttribute("left", String.valueOf(LittleEndian.getUShort(record, offset)));
        offset += 2;
        inMargin.setAttribute("right", String.valueOf(LittleEndian.getUShort(record, offset)));
        offset += 2;
        inMargin.setAttribute("top", String.valueOf(LittleEndian.getUShort(record, offset)));
        offset += 2;
        inMargin.setAttribute("bottom", String.valueOf(LittleEndian.getUShort(record, offset)));
        offset += 2;

        if (picture.getElementsByTagName(HWPXConstant.IN_MARGIN.getValue()).getLength() == 0) {
            picture.appendChild(inMargin);
        }

        Element contentImage = sectionDoc.createElement(HWPXConstant.CONTENT_IMAGE.getValue());
        contentImage.setAttribute(HWPXConstant.BINARY_PROPERTY_ID_REF.getValue(), String.valueOf(LittleEndian.getUShort(record, offset)));
        contentImage.setAttribute("alpha", String.valueOf(LittleEndian.getUByte(record, offset + 5)));
        contentImage.setAttribute("id", String.valueOf(LittleEndian.getUInt(record, offset + 6)));
        picture.appendChild(contentImage);
    }

    /**
     *
     * @param run
     * @param record
     * @return
     */
    private void setEQEDShapeComponent(Element common, byte[] record) {

        if (common.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_EQUATION.getValue())) {
            Element script = sectionDoc.createElement(HWPXConstant.SCRIPT.getValue());
            int offset = 0;
            int scriptLength = LittleEndian.getShort(record, 4);
            offset += 6;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < scriptLength; i++) {
                sb.append((char) LittleEndian.getShort(record, offset));
                offset += 2;
            }
            script.setAttribute("str", sb.toString());
            script.setAttribute("fontSize", String.valueOf(LittleEndian.getUInt(record, offset)));
            offset += 4;
            script.setAttribute("fontColor", HWPHTMLExtractor.getRGBColor(LittleEndian.getInt(record, offset)));
            offset += 4;
            script.setAttribute("baseLine", String.valueOf(LittleEndian.getShort(record, offset)));
            offset += 4;
            sb = null;
            sb = new StringBuilder();
            for (int i = 0; i < scriptLength && offset < record.length; i++) {
                sb.append((char) LittleEndian.getShort(record, offset));
                offset += 2;
            }
            script.setAttribute("version", sb.toString());
            common.appendChild(script);
        }

    }

    /**
     *
     * @param record
     * @param recordLevel
     * @param common
     * @return
     */
    private Element parseParagraphListHeader(byte[] record, int recordLevel, Element common) {

        int paragraphCount = LittleEndian.getShort(record, 0);
        if (common != null) {
            HWPXConstant constant = getHWPXConstant(common.getTagName());
            Element subList = sectionDoc.createElement(HWPXConstant.SUB_LIST.getValue());
            subList.setAttribute("paragraphCnt", String.valueOf(paragraphCount));
            switch (constant) {
                case TABLE:
                    //기본 : 컨트롤 헤더-> 표개체 -> 문단 리스트,  캡션 : 컨트롤 헤더 -> 문단 리스트                      
                    if (record.length >= 34) { //table cell property
                        Element cellAddr = sectionDoc.createElement(HWPXConstant.TABLE_CELL_ADDR.getValue());
                        cellAddr.setAttribute("colAddr", String.valueOf(LittleEndian.getUShort(record, 8)));
                        cellAddr.setAttribute("rowAddr", String.valueOf(LittleEndian.getUShort(record, 10)));
                        
                        Element cellSpan = sectionDoc.createElement(HWPXConstant.TABLE_CELL_SPAN.getValue());
                        cellSpan.setAttribute("colSpan", String.valueOf(LittleEndian.getUShort(record, 12)));
                        cellSpan.setAttribute("rowSpan", String.valueOf(LittleEndian.getUShort(record, 14)));

                        Element cellSize = sectionDoc.createElement(HWPXConstant.TABLE_CELL_SZ.getValue());
                        cellSize.setAttribute("width", String.valueOf(LittleEndian.getUInt(record, 16)));
                        cellSize.setAttribute("height", String.valueOf(LittleEndian.getUInt(record, 20)));

                        Element cellMargin = sectionDoc.createElement(HWPXConstant.TABLE_CELL_MARGIN.getValue());
                        cellMargin.setAttribute("left", String.valueOf(LittleEndian.getUShort(record, 24)));
                        cellMargin.setAttribute("right", String.valueOf(LittleEndian.getUShort(record, 26)));
                        cellMargin.setAttribute("top", String.valueOf(LittleEndian.getUShort(record, 28)));
                        cellMargin.setAttribute("bottom", String.valueOf(LittleEndian.getUShort(record, 30)));

                        Element tableCell = sectionDoc.createElement(HWPXConstant.TABLE_CELL.getValue());
                        tableCell.setAttribute("borderFillIDRef", String.valueOf(LittleEndian.getUShort(record, 32)));

                        tableCell.appendChild(cellAddr);
                        tableCell.appendChild(cellSpan);
                        tableCell.appendChild(cellSize);
                        tableCell.appendChild(cellMargin);

                        List<Element> rows = CommonUtil.findSiblingTags(common, HWPXConstant.TABLE_ROW.getValue());
                        
                        if (rows.size() == Integer.parseInt(cellAddr.getAttribute("rowAddr"))) {
                            Element tableRow = sectionDoc.createElement(HWPXConstant.TABLE_ROW.getValue());
                            tableRow.appendChild(tableCell);
                            common.appendChild(tableRow);
                        } else {
                            rows.get(rows.size() - 1).appendChild(tableCell);
                        }

                        if (paragraphCount > 0) {
                            tableCell.appendChild(subList);
                            return subList;
                        }
                    } else { //caption
                        if (common.getElementsByTagName(HWPXConstant.CAPTION.getValue()).getLength() == 0) {
                            Element caption = sectionDoc.createElement(HWPXConstant.CAPTION.getValue());
                            caption.appendChild(subList);
                            common.appendChild(caption);
                            return subList;
                        }
                    }
                    break;
                case RUN_CONTAINER:
                    HWPCTRLConstant hwpCtrl = getCTRLConstant(ctrlType);
                    NodeList childNodes = common.getChildNodes();
                    Element drawText = sectionDoc.createElement(HWPXConstant.DRAW_TEXT.getValue());
                    drawText.appendChild(subList);
                    switch (hwpCtrl) {
                        case ENTITY_CTRL_ELL:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ELLIPSE.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_POL:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_POLYGON.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_ARC:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_ARC.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_CUR:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_CURVE.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_LINE:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_LINE.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_RECT:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_RECT.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_PICTURE:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_PICTURE.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                        case ENTITY_CTRL_OLE:
                            for (int i = 0; i < childNodes.getLength(); i++) {
                                Element child = (Element) childNodes.item(i);
                                if (child.getNodeName().equalsIgnoreCase(HWPXConstant.RUN_OLE.getValue())
                                        && child.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                                    child.appendChild(drawText);
                                    return subList;
                                }
                            }
                            break;
                    }
                    break;
                case RUN_GSO: //caption
                    if (common.getElementsByTagName(HWPXConstant.CAPTION.getValue()).getLength() == 0) {
                        Element caption = sectionDoc.createElement(HWPXConstant.CAPTION.getValue());
                        caption.appendChild(subList);
                        common.appendChild(caption);
                        return subList;
                    }
                    break;
                case RUN_ELLIPSE:
                case RUN_POLYGON:
                case RUN_ARC:
                case RUN_CURVE:
                case RUN_LINE:
                case RUN_RECT:
                case RUN_PICTURE:
                case RUN_OLE:
                    if (common.getElementsByTagName(HWPXConstant.DRAW_TEXT.getValue()).getLength() == 0) {
                        drawText = sectionDoc.createElement(HWPXConstant.DRAW_TEXT.getValue());
                        drawText.appendChild(subList);
                        common.appendChild(drawText);
                        return subList;
                    }
                    break;
                default:
                    break;
            }
        }
        return null;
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
     * @param source
     * @param target
     */
    private static void copyAttributes(Element source, Element target) {
        NamedNodeMap attributes = source.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Attr attr = (Attr) attributes.item(i);
            target.setAttribute(attr.getName(), attr.getValue());
        }
    }

    /**
     *
     * @param ctrl
     * @return
     */
    private static boolean isCommonPropertyControl(HWPCTRLConstant ctrl) {

        return ctrl.equals(HWPCTRLConstant.CTRL_SECD) || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_GSO) || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_TABLE)
                || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_EQED)
                || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_PICTURE) || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_OLE)
                || ctrl.equals(HWPCTRLConstant.ENTITY_CTRL_CON);
    }

    /**
     *
     * @param value
     * @return
     */
    private static HWPXConstant getHWPXConstant(String value) {
        for (HWPXConstant c : HWPXConstant.values()) {
            if (value.equalsIgnoreCase(c.getValue())) {
                return c;
            }
        }
        return HWPXConstant.DUMMY;
    }

    /**
     *
     * @param value
     * @return
     */
    private static HWPCTRLConstant getCTRLConstant(String value) {
        for (HWPCTRLConstant c : HWPCTRLConstant.values()) {
            if (value.equalsIgnoreCase(c.getValue())) {
                return c;
            }
        }
        return HWPCTRLConstant.NONE;
    }

    /**
     *
     * @param value
     * @return
     */
    private static HWPFieldCTRLConstant getFieldCTRLConstant(String value) {
        for (HWPFieldCTRLConstant c : HWPFieldCTRLConstant.values()) {
            if (value.equalsIgnoreCase(c.getValue())) {
                return c;
            }
        }

        return HWPFieldCTRLConstant.NONE;
    }

    /**
     *
     * @param result
     * @return
     */
    private static String intArrayToString(ArrayList<Integer> result) {

        StringBuilder sb = new StringBuilder(result.size());

        for (int i = 0; i < result.size(); i++) {
            int codePoint = result.get(i);
            sb.append((char) codePoint);
        }
        return sb.toString();
    }

    /**
     *
     * @param bitFlag
     * @return
     */
    private String verRelToValue(int bitFlag) {
        switch (bitFlag) {
            case 0:
                return "PAPER";
            case 1:
                return "PAGE";
            case 2:
                return "PARA";
            default:
                return "";
        }
    }

    /**
     *
     * @param verRelTo
     * @param bitFlag
     * @return
     */
    private String vertAlignValue(int verRelTo, int bitFlag) {
        switch (bitFlag) {
            case 0:
                switch (verRelTo) {
                    case 0:
                    case 1:
                        return "TOP";
                    default:
                        return "LEFT";
                }
            case 1:
                switch (verRelTo) {
                    case 0:
                    case 1:
                        return "MIDDLE";
                    default:
                        return "";
                }
            case 2:
                switch (verRelTo) {
                    case 0:
                    case 1:
                        return "BOTTOM";
                    default:
                        return "RIGHT";
                }
            case 3:
                switch (verRelTo) {
                    case 0:
                    case 1:
                        return "SUB";
                    default:
                        return "";
                }
            case 4:
                switch (verRelTo) {
                    case 0:
                    case 1:
                        return "TEXT-TOP";
                    default:
                        return "";
                }
            default:
                return "";
        }
    }

    /**
     *
     * @param bitFlag
     * @return
     */
    private String horzRelToValue(int bitFlag) {
        switch (bitFlag) {
            case 0:
                return "PAPER";
            case 1:
                return "PAGE";
            case 2:
                return "COLUMN";
            case 3:
                return "PARA";
            default:
                return "";
        }
    }

    /**
     *
     * @param horzRelTo
     * @param bitFlag
     * @return
     */
    private String horzAlignValue(int horzRelTo, int bitFlag) {
        switch (bitFlag) {
            case 0:
                switch (horzRelTo) {
                    case 0:
                    case 1:
                        return "START";
                    default:
                        return "LEFT";
                }
            case 1:
                switch (horzRelTo) {
                    case 0:
                    case 1:
                        return "CENTER";
                    default:
                        return "";
                }
            case 2:
                switch (horzRelTo) {
                    case 0:
                    case 1:
                        return "END";
                    default:
                        return "RIGHT";
                }
            case 3:
                switch (horzRelTo) {
                    case 0:
                    case 1:
                        return "JUSTIFY";
                    default:
                        return "";
                }
            case 4:
                switch (horzRelTo) {
                    case 0:
                    case 1:
                        return "MATCH-PARENT;";
                    default:
                        return "";
                }
            default:
                return "";
        }
    }
}
