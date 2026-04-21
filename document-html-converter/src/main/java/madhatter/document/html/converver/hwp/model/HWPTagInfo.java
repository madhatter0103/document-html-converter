/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.hwp.model;

import java.io.BufferedInputStream;
import lombok.Data;
import org.apache.poi.util.LittleEndian;

/**
 *
 * @author madhatter
 */
@Data
public class HWPTagInfo {

    private static final int HWPTAG_BEGIN = 0x010;
    private int recordID;
    private int recordLevel;
    private int recordSize;
    private String recordName;

    /**
     *
     * @param input
     * @return
     * @throws Exception
     */
    public boolean readTagInfo(BufferedInputStream input) throws Exception {

        byte[] recordHeader = new byte[4];
        int readNum = input.read(recordHeader);
        if (readNum == -1) {
            return false;
        }

        long longrecordHeader = LittleEndian.getUInt(recordHeader);

        this.recordID = (int) longrecordHeader & 0x3FF;
        this.recordLevel = (int) (longrecordHeader >> 10) & 0x3FF;
        this.recordSize = (int) (longrecordHeader >> 20) & 0xFFF;

        if (this.recordSize == 0xFFF) { //4095 확장 데이터 레코드
            byte[] expandSize = new byte[4];
            input.read(expandSize);
            this.recordSize = (int) LittleEndian.getUInt(expandSize);
        }

        this.recordName = getTagInfoName(this.recordID);
        return true;
    }

    /**
     *
     * @param recordID
     * @return
     */
    private static String getTagInfoName(int recordID) {
        switch (recordID) {
            case HWPTAG_BEGIN + 50:
                return "문단 헤더 (50)";
            case HWPTAG_BEGIN + 51:
                return "문단 텍스트 (51)";
            case HWPTAG_BEGIN + 52:
                return "문단 글자 모양 (52)";
            case HWPTAG_BEGIN + 53:
                return "문단 레이아웃 (53)";
            case HWPTAG_BEGIN + 54:
                return "문단 영역 태그 (54)";
            case HWPTAG_BEGIN + 55:
                return "컨트롤 헤더 (55)";
            case HWPTAG_BEGIN + 56:
                return "문단 리스트 헤더 (56)";
            case HWPTAG_BEGIN + 57:
                return "용지 설정 (57)";
            case HWPTAG_BEGIN + 58:
                return "각주/미주 모양 (58)";
            case HWPTAG_BEGIN + 59:
                return "쪽 테두리/배경 (59)";
            case HWPTAG_BEGIN + 60:
                return "개체 / 요소속성 (60)";
            case HWPTAG_BEGIN + 61:
                return "표 개체 (61)";
            case HWPTAG_BEGIN + 62:
                return "직선 개체 (62)";
            case HWPTAG_BEGIN + 63:
                return "사각형 개체 (63)";
            case HWPTAG_BEGIN + 64:
                return "타원 개체 (64)";
            case HWPTAG_BEGIN + 65:
                return "호 개체 (65)";
            case HWPTAG_BEGIN + 66:
                return "다각형 개체 (66)";
            case HWPTAG_BEGIN + 67:
                return "곡선 개체 (67)";
            case HWPTAG_BEGIN + 68:
                return "OLE 개체 (68)";
            case HWPTAG_BEGIN + 69:
                return "그림 개체 (69)";
            case HWPTAG_BEGIN + 70:
                return "묶음 개체 (70)";
            case HWPTAG_BEGIN + 71:
                return "컨트롤 임의 데이터 (71)";
            case HWPTAG_BEGIN + 72:
                return "수식 개체 (72)";
            case HWPTAG_BEGIN + 73:
                return "예약 (73)";
            case HWPTAG_BEGIN + 74:
                return "글맵시 (74)";
            case HWPTAG_BEGIN + 75:
                return "양식 개체 (75)";
            case HWPTAG_BEGIN + 76:
                return "메모 모양 (76)";
            case HWPTAG_BEGIN + 77:
                return "메모 리스트 헤더";
            case HWPTAG_BEGIN + 78:
                return "차트 데이터 (78)";
            case HWPTAG_BEGIN + 79:
                return "비디오 데이터 (79)";
            default:
                return "NONE";
        }
    }
}
