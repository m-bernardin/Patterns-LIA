package ca.mbernardin.service;

import java.sql.SQLException;
import java.time.LocalDateTime;

import ca.mbernardin.service.exceptions.DuplicateStageException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * Logger
 */
public class LoggingService {
    private static final File LOG_TARGET=new File("src/main/resources/ca/mbernardin/errorlog.log");
    private static String formatMessage(String message){
        return String.format("[ERROR] @ %s\n%s",LocalDateTime.now(),message);
    }
    private static void log(String message){
        try(FileWriter writer=new FileWriter(LOG_TARGET)){
            if(!LOG_TARGET.exists())LOG_TARGET.createNewFile();
            writer.append(formatMessage(message));
        }
        catch(IOException e){
            System.out.println(formatMessage("Catastrophic failure. Could not write previous error to log.\n"+e.getStackTrace()));
        }
    }
    public static void logSQL(SQLException e){
        log(String.format("[%d] SQL Exception: %s\n%s",e.getErrorCode(),e.getLocalizedMessage(),e.getStackTrace()));
    }
    public static void logIO(IOException e){
        log(String.format("IO Exception: %s\n%s",e.getLocalizedMessage(),e.getStackTrace()));
    }
    public static void logDuplicateStage(DuplicateStageException e){
        log(String.format("DuplicateStageException\n%s",e.getStackTrace().toString()));
    }
    public static void logCrypto(NoSuchAlgorithmException e){
        log(String.format("NoSuchAlgorithmException\n%s",e.getStackTrace().toString()));
    }
}
