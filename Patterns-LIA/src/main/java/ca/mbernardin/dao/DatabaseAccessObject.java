package ca.mbernardin.dao;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import ca.mbernardin.service.LoggingService;

/**
 * DatabaseObject
 * Generic DAO. Parent of all other DAOs. Provides general info, such as the location of the database file, and generally useful methods, such as intializeDatabase().
 * @author Mathieu Bernardin
 */
public class DatabaseAccessObject {
    /**
     * The absoulte project path of the sqlite database file.
     */
    private static String fileLocation="src/main/resources/ca/mbernardin/database/database.db";
    /**
     * The target for sql {@link Connection}s.
     */
    protected static String target="jdbc:sqlite:"+fileLocation;
    /**
     * Initliazes the database from <i>src/main/resources/ca/mbernardin/sql/schema.sql</i> and <i>src/main/resources/ca/mbernardin/sql/seed.sql</i>.
     */
    public static boolean intializeDatabase(){
        File database=new File(fileLocation);
        boolean fresh=!database.exists();
        if(!fresh)return true;
        try{
            database.getParentFile().mkdirs();
            database.createNewFile();
        }
        catch(IOException e0){
            LoggingService.logIO(e0);
            return false;
        }
        try(Connection connection=DriverManager.getConnection(target);
            Statement executer=connection.createStatement();){
            List<String> definitionCommands=readFile(new File("src/main/resources/ca/mbernardin/sql/schema.sql"));
            List<String> seedingCommands=readFile(new File("src/main/resources/ca/mbernardin/sql/seed.sql"));
            for(int i=0;i<definitionCommands.size();++i)executer.executeUpdate(definitionCommands.get(i));
            for(int i=0;i<seedingCommands.size();++i)executer.executeUpdate(seedingCommands.get(i));
            return true;
        }
        catch(IOException e1){
            LoggingService.logIO(e1);
            return false;
        }
        catch(SQLException e2){
            LoggingService.logSQL(e2);
            return false;
        }
    }
    /**
     * Parses a sql script file into a {@link List} of commands.
     * @param file - the {@link File} to be read.
     * @return List of commands parsed from the file.
     */
    private static List<String> readFile(File file) throws FileNotFoundException{
        List<String> commands=new ArrayList<>();
        Scanner reader=new Scanner(file);
        String command="";
        String line="";
        while(reader.hasNext()){
            line=reader.nextLine().trim();
            if(line.matches("--.*"))continue;
            command+=line+" ";
            if(line.matches(".*;")){
                commands.add(command);
                command="";
            }
        }
        reader.close();
        return commands;
    }
}