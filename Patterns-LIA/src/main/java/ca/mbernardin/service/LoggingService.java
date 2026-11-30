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
 * Formats, then logs exceptions to ca/mbernardin/error.log
 * @author Mathieu Bernardin
 */
public class LoggingService {
    /**
     * Location of the log file.
     */
    private static final File LOG_TARGET=new File("src/main/resources/ca/mbernardin/errorlog.log");
    /**
     * Generically formats any message, by adding an error tag and a time stamp.
     * @param message - the message to be formatted.
     * @return the formatted message.
     */
    private static String formatMessage(String message){
        return String.format("[ERROR] @ %s\n%s",LocalDateTime.now(),message);
    }
    /**
     * Generically logs a message to {@link #LOG_TARGET}.
     * @param message the message to be logged.
     */
    private static void log(String message){
        try(FileWriter writer=new FileWriter(LOG_TARGET)){
            if(!LOG_TARGET.exists())LOG_TARGET.createNewFile();
            writer.append(formatMessage(message));
        }
        catch(IOException e){
            System.out.println(formatMessage("Catastrophic failure. Could not write previous error to log.\n"+e.getStackTrace()));
        }
    }
    /**
     * Logs a {@link SQLException} to {@link #LOG_TARGET}.
     * @param e - the {@link SQLException} to be logged.
     */
    public static void logSQL(SQLException e){
        log(String.format("[%d] SQL Exception: %s\n%s",e.getErrorCode(),e.getLocalizedMessage(),e.getStackTrace()));
    }
    /**
     * Logs an {@link IOException} to {@link #LOG_TARGET}.
     * @param e - the {@link IOException} to be logged.
     */
    public static void logIO(IOException e){
        log(String.format("IO Exception: %s\n%s",e.getLocalizedMessage(),e.getStackTrace()));
    }
    /**
     * Logs a {@link DuplicateStageException} to {@link #LOG_TARGET}.
     * @param e - the {@link DuplicateStageException} to be logged.
     */
    public static void logDuplicateStage(DuplicateStageException e){
        log(String.format("DuplicateStageException\n%s",e.getStackTrace().toString()));
    }
    /**
     * Logs a {@link NoSuchAlgorithmException} to {@link #LOG_TARGET}.
     * @param e - the {@link NoSuchAlgorithmException} to be logged.
     */
    public static void logCrypto(NoSuchAlgorithmException e){
        log(String.format("NoSuchAlgorithmException\n%s",e.getStackTrace().toString()));
    }
}
