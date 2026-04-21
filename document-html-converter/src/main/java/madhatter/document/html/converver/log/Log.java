/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package madhatter.document.html.converver.log;

import madhatter.document.html.converver.util.CommonUtil;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Formatter;

/**
 *
 * @author madhatter
 */
public class Log {

    public static final String WARN = "[WARN]";
    public static final String ERROR = "[ERROR]";
    public static final String INFO = "[INFO]";
    public static final String DEBUG = "[DEBUG]";
    public static final String ETC = "[ETC]";
    
    private static final String LOG_PATH = new File(Log.class.getResource("").getPath().replace("\\", "/")).getAbsolutePath() + "/" + CommonUtil.getDateStamp() + ".log";

    /**
     * 로그 파일 열기 (yyyyMMdd.log)
     *
     * @return
     * @throws Exception
     */
    public static BufferedWriter openLog() throws Exception {
        
                
        File file = new File(LOG_PATH);
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8));
    }

    /**
     *
     * @param typeStr
     * @param className
     * @param methodName
     * @param codeMessage
     */
    public static void writeLog(String typeStr, String className, String methodName, String codeMessage) {
        try {

            Formatter logger = new Formatter(openLog());
            logger.format("[%tY%<tm%<td:%<tH%<tM%<tS] %s [%s] [%s.%s]%n", Calendar.getInstance(), typeStr, codeMessage, className, methodName);
            logger.close();

            checkLog(); //로그파일 크기 체크
        } catch (Exception e) {
        }
    }

    /**
     *
     * @param typeStr
     * @param className
     * @param methodName
     * @param codeMessage
     * @param exit
     * @param errCode
     */
    public static void writeLog(String typeStr, String className, String methodName, String codeMessage, boolean exit, int errCode) {
        try {
            Formatter logger = new Formatter(openLog());
            logger.format("[%tY%<tm%<td:%<tH%<tM%<tS] %s [%s] [%s.%s]%n", Calendar.getInstance(), typeStr, codeMessage, className, methodName);
            if(typeStr == ERROR)
                System.out.println(codeMessage);
            logger.close();

            if (exit) {
                System.exit(errCode);
            }

            checkLog();
        } catch (Exception e) {
            System.out.println(codeMessage);
            System.exit(errCode);
            e.printStackTrace();
        }
    }

    /**
     *
     */
    private static void checkLog() {
        File systemlog = new File(LOG_PATH);

        if (systemlog.length() < 2000000) {
            return;
        }

        systemlog.renameTo(new File(LOG_PATH + "." + CommonUtil.getDateTimeStamp()));
    }
}
