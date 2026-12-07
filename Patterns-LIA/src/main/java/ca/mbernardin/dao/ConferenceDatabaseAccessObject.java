package ca.mbernardin.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.sql.PreparedStatement;

import java.util.HashSet;
import java.util.Set;

import ca.mbernardin.model.Conference;
import ca.mbernardin.service.LoggingService;

/**
 * ConferenceDatabaseAccessObject
 * Allows other classes to access information from the Password table in the database.
 * @author Mathieu Bernardin
 */
public class ConferenceDatabaseAccessObject extends DatabaseAccessObject{
    /**
     * Converts a {@link Date} (date and time) to the text format stored in the database: yyyy-MM-dd HH:mm:ss.
     */
    private static String formatDate(Date date){
        if(date==null)return null;
        return new Timestamp(date.getTime()).toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    /**
     * Converts stored text back to a {@link Date} that keeps the time of day.
     * Accepts yyyy-MM-dd, yyyy-MM-dd HH:mm, yyyy-MM-dd HH:mm:ss[.SSS], and old rows saved as epoch milliseconds.
     * @return the date; null if the text is empty or unreadable.
     */
    private static Date readDate(String text){
        if(text==null)return null;
        text=text.trim().replace('T',' ');
        if(text.isEmpty())return null;
        try{
            if(text.matches("\\d{9,}"))return new Date(Long.parseLong(text));
            if(text.length()==10)text+=" 00:00:00";
            else if(text.length()==16)text+=":00";
            return new Date(Timestamp.valueOf(text).getTime());
        }
        catch(IllegalArgumentException e){
            return null;
        }
    }
    /**
     * Gets all registered conferences in the database.
     * @return Set of all registered conferences; null if a connection error occurs.
     */
    public static Set<Conference> getAll(){
        try(Connection connection=DriverManager.getConnection(target);
            Statement query=connection.createStatement();
            ResultSet resultSet=query.executeQuery("SELECT * FROM Conference;");){
            Set<Conference> results=new HashSet<>();
            while(resultSet.next()){
                int conference_id=resultSet.getInt("conference_id");
                String title=resultSet.getString("title");
                int capacity=resultSet.getInt("capacity");
                Date start_date=readDate(resultSet.getString("start_date"));
                Date end_date=readDate(resultSet.getString("end_date"));
                String location=resultSet.getString("location");
                results.add(new Conference(conference_id, title, capacity, start_date, end_date, location));
            }
            return results;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    // TODO javadocs
    public static Set<Conference> getUnregsitered(){
        try(Connection connection=DriverManager.getConnection(target);
            Statement query=connection.createStatement();
            ResultSet resultSet=query.executeQuery("SELECT * FROM Conference WHERE conference_id NOT IN (SELECT conference_id FROM Subscription);");){
            Set<Conference> results=new HashSet<>();
            while(resultSet.next()){
                int conference_id=resultSet.getInt("conference_id");
                String title=resultSet.getString("title");
                int capacity=resultSet.getInt("capacity");
                Date start_date=readDate(resultSet.getString("start_date"));
                Date end_date=readDate(resultSet.getString("end_date"));
                String location=resultSet.getString("location");
                results.add(new Conference(conference_id, title, capacity, start_date, end_date, location));
            }
            return results;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Searches for a conference with the provided ID.
     * @param id - the ID to be searched for.
     * @return the found {@link Conference}; null if none found.
     */
    public static Conference getById(int id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Conference WHERE conference_id=?;");){
            query.setInt(1,id);
            ResultSet resultSet=query.executeQuery();
            if(!resultSet.next())return null;
            int conference_id=resultSet.getInt("conference_id");
            String title=resultSet.getString("title");
            int capacity=resultSet.getInt("capacity");
            Date start_date=readDate(resultSet.getString("start_date"));
            Date end_date=readDate(resultSet.getString("end_date"));
            String location=resultSet.getString("location");
            return new Conference(conference_id, title, capacity, start_date, end_date, location);
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Adds a new conference to the database.
     * @param title - the title of the new conference.
     * @param capacity - the capacity of the new conference.
     * @param start_date - the starting date of the new conference.
     * @param end_date - the ending date of the new conference.
     * @param location - the location of the new conference.
     * @return true if succesful; false otherwise.
     */
    public static boolean create(String title,int capacity,Date start_date,Date end_date,String location){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement inserter=connection.prepareStatement("INSERT INTO Conference(title,capacity,start_date,end_date,location) VALUES(?,?,?,?,?);");){
            inserter.setString(1,title);
            inserter.setInt(2,capacity);
            inserter.setString(3,formatDate(start_date));
            inserter.setString(4,formatDate(end_date));
            inserter.setString(5,location);
            inserter.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Deletes the conference with the specified ID.
     * @param conference_id - the ID of the conference to be deleted.
     * @return true if succesful; false otherwise.
     */
    public static boolean removeById(int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement remover=connection.prepareStatement("DELETE FROM Conference WHERE conference_id=?;");){
            remover.setInt(1,conference_id);
            remover.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the title of a conference.
     * @param conference_id - the ID of the target conference.
     * @param title - the new title.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateTitle(int conference_id,String title){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Conference SET title=? WHERE conference_id=?;");){
            updater.setString(1,title);
            updater.setInt(2,conference_id);
            updater.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the capacity of a conference.
     * @param conference_id - the ID of the target conference.
     * @param capacity - the new capacity.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateCapacity(int conference_id,int capacity){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Conference SET capacity=? WHERE conference_id=?;");){
            updater.setInt(1,capacity);
            updater.setInt(2,conference_id);
            updater.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the starting date of a conference.
     * @param conference_id - the ID of the target conference.
     * @param start_date - the new starting date.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateStartDate(int conference_id,Date start_date){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Conference SET start_date=? WHERE conference_id=?;");){
            updater.setString(1,formatDate(start_date));
            updater.setInt(2,conference_id);
            updater.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the ending date of a conference.
     * @param conference_id - the ID of the target conference.
     * @param end_date - the new ending date.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateEndDate(int conference_id,Date end_date){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Conference SET end_date=? WHERE conference_id=?;");){
            updater.setString(1,formatDate(end_date));
            updater.setInt(2,conference_id);
            updater.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the location of a conference.
     * @param conference_id - the ID of the target conference.
     * @param location - the new location.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateLocation(int conference_id,String location){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Conference SET location=? WHERE conference_id=?;");){
            updater.setString(1,location);
            updater.setInt(2,conference_id);
            updater.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
}