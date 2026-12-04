package ca.mbernardin.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.mbernardin.service.LoggingService;

/**
 * PasswordDatabaseAccessObject
 * Allows other classes to access information from the Password table in the database.
 * @author Mathieu Bernardin
 */
public class PasswordDatabaseAccessObject extends DatabaseAccessObject{
    /**
     * Validates that a password for a user is the same as the stored password.
     * @param user_id - the ID of the user to be validated.
     * @param hashedPassword - the password to be validated, should be pre-hashed.
     * @return true if succesful; false otherwise.
     */
    public static boolean validatePassword(int user_id,String hashedPassword){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT password_hash FROM Credentials WHERE user_id=?;");){
                query.setInt(1,user_id);
                ResultSet resultSet=query.executeQuery();
                String storedPassword="";
                while(resultSet.next()){
                    storedPassword=resultSet.getString("password_hash");
                }
                return hashedPassword.equals(storedPassword);

        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Stores a new password in the database.
     * @param user_id - the ID of the user the password is for.
     * @param password_hash - the password to be stored, should be pre-hashed.
     * @return true if succesful; false otherwise.
     */
    protected static boolean create(int user_id,String password_hash){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement inserter=connection.prepareStatement("INSERT INTO Credentials(user_id,password_hash) VALUES(?,?);");){
                inserter.setInt(1,user_id);
                inserter.setString(2,password_hash);
                inserter.executeUpdate();
                return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Updates the stored password of a specified user.
     * @param user_id - the ID of the targted user.
     * @param password_hash - the new password, should be pre-hashed.
     * @return true if succesful; false otherwise.
     */
    public static boolean update(int user_id,String password_hash){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Credentials SET password_hash=? WHERE user_id=?;");){
                updater.setString(1,password_hash);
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
