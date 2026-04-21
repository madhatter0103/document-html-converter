/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.constant;

/**
 *
 * @author madhatter
 */
public enum HWPCTRLConstant {
    
    GSO_PICTURE("PICTURE"),
    
    NONE("NONE"),
    /* 개체 이외 컨트롤 */
    CTRL_SECD("SECD"), //구역정의 (para list)
    CTRL_COLD("COLD"), //단 정의 
    CTRL_HEAD("HEAD"), //머리말 (para list)
    CTRL_FOOT("FOOT"), //꼬리말 (para list)
    CTRL_FN("FN  "), //각주 (para list)
    CTRL_EN("EN  "), //미주 (para list)
    
    CTRL_ATNO("ATNO"), //자동번호 (extended, para list)
    CTRL_NWNO("NWNO"), //새번호지정
    
    CTRL_PGHD("PGHD"), //감추기
    CTRL_PGCT("PGCT"), //홀/짝수 조정
    CTRL_PGNP("PGNP"), //쪽번호 위치
    
    CTRL_IDXM("IDXM"), //찾아보기 표식
    CTRL_BOKM("BOKM"), //책갈피
    CTRL_TCPS("TCPS"), //글자겹칩
    CTRL_TDUT("TDUT"),//덧말
    CTRL_TCMT("TCMT"),//숨은설명 (para list)
    
    /*개체 컨트롤 공식 문서에는 없지만 GSO도 컨트롤 헤더에 있음*/
    ENTITY_CTRL_GSO("GSO "), //개체??
    //테이블 (common)
    ENTITY_CTRL_TABLE("TBL "), 
    //그리기 개체 (common, element)
    ENTITY_CTRL_ELL("$ELL"), //타원
    ENTITY_CTRL_POL("$POL"), //다각형
    ENTITY_CTRL_ARC("$ARC"), //호
    ENTITY_CTRL_CUR("$CUR"), //곡선
    ENTITY_CTRL_LINE("$LIN"), //선
    ENTITY_CTRL_RECT("$REC"), //사각형
    //그림 (common, element)
    ENTITY_CTRL_PICTURE("$PIC"), 
    //한글 97 수식 (common)
    ENTITY_CTRL_EQED("EQED"),
    
    //OLE 
    ENTITY_CTRL_OLE("$OLE"),
    //묶음개체 (common, element)
    ENTITY_CTRL_CON("$CON"),
    
    TEXT_CTRL_EQED("\\[EQED\\]");
   

    private String value;

    HWPCTRLConstant(String value) {
        this.value = value;
    }

    /**
     *
     * @return
     */
    public String getValue() {
        return value;
    }

}
