package ca.mbernardin.dao;

import java.util.HashSet;
import java.util.Set;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import ca.mbernardin.model.User;
import ca.mbernardin.service.LoggingService;

/**
 * UsersDatabaseObject
 * Allows other classes to access information from the User table in the database.
 * @author Mathieu Bernardin
 */
public class UserDatabaseAccessObject extends DatabaseAccessObject{
    /**
     * Gets all users registered in the database.
     * @return Set of all registered users; null if an error connecting to the database occurs.
     */
    public static Set<User> getAll(){
        try(Connection connection=DriverManager.getConnection(target);
            Statement query=connection.createStatement();
            ResultSet resultSet=query.executeQuery("SELECT * FROM User;")){
                Set<User> users=new HashSet<>();
                while(resultSet.next()){
                    int user_id=resultSet.getInt("user_id");
                    String full_name=resultSet.getString("full_name");
                    String email=resultSet.getString("email");
                    int age=resultSet.getInt("age");
                    String usertype=resultSet.getString("usertype");
                    users.add(new User(user_id,full_name,email,age,usertype));
                }
                return users;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets the {@link ca.mbernardin.model.User} with the provided ID.
     * @param id - the ID of the User to be found.
     * @return the found user; null if they cannot be found.
     */
    public static User getById(int id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM User WHERE user_id=?;");){
                query.setInt(1,id);
                ResultSet resultSet=query.executeQuery();
                int user_id=resultSet.getInt("user_id");
                String full_name=resultSet.getString("full_name");
                String email=resultSet.getString("email");
                int age=resultSet.getInt("age");
                String usertype=resultSet.getString("usertype");
                return new User(user_id, full_name, email, age, usertype);
            }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Removes the {@link ca.mbernardin.model.User} with the specified ID from the database.
     * @param id - the ID of the User to be removed.
     * @return true if succesful; false otherwise.
     */
    public static boolean removeById(int id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement userTableRemover=connection.prepareStatement("DELETE FROM User WHERE user_id=?;");){
                userTableRemover.setInt(1,id);
                userTableRemover.executeUpdate();
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Adds a user to the database.
     * @param full_name - the full name of the new user.
     * @param email - the email of the new user.
     * @param age - the age of the new user.
     * @param hashedPassword - the password of the new user, should be pre-hashed.
     * @return true if succesful; false otherwise.
     */
    public static boolean create(String full_name,String email,int age,String hashedPassword){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement inserter=connection.prepareStatement("INSERT INTO User(full_name,email,age,usertype) VALUES(?,?,?,'Participant');");){
                inserter.setString(1,full_name);
                inserter.setString(2,email);
                inserter.setInt(3,age);
                inserter.executeUpdate();
                PasswordDatabaseAccessObject.create(getIdByEmail(email),hashedPassword);
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Gets the ID of the user with the provided email.
     * @param email - the email of the user to be searched for.
     * @return the ID of the found user; -1 if none was found.
     */
    public static int getIdByEmail(String email){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT user_id FROM User WHERE email=?;");){
                query.setString(1,email);
                ResultSet results=query.executeQuery();
                if(results.next()){
                    return results.getInt("user_id");
                }
                else return -1;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return -1;
        }
    }
    /**
     * Updates the full name of the specified user.
     * @param user_id - the ID of the target user.
     * @param full_name - the new full name.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateFullName(int user_id, String full_name){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE User SET full_name=? WHERE user_id=?;");){
                updater.setString(1,full_name);
                updater.setInt(2,user_id);
                updater.executeUpdate();
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the email of the specified user.
     * @param user_id - the ID of the target user.
     * @param email - the new email.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateEmail(int user_id, String email){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE User SET email=? WHERE user_id=?;");){
                updater.setString(1,email);
                updater.setInt(2,user_id);
                updater.executeUpdate();
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the age of the specified user.
     * @param user_id - the ID of the target user.
     * @param age - the new age.
     * @return true if succesful; false otherwise.
     */
    public static boolean updateAge(int user_id, int age){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE User SET age=? WHERE user_id=?;");){
                updater.setInt(1,age);
                updater.setInt(2,user_id);
                updater.executeUpdate();
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
}
