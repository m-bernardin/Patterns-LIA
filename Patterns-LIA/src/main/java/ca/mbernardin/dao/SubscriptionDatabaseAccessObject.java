package ca.mbernardin.dao;

import java.util.HashSet;
import java.util.Set;

import ca.mbernardin.model.Subscription;
import ca.mbernardin.model.User;
import ca.mbernardin.model.Conference;
import ca.mbernardin.service.LoggingService;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


/**
 * SubscriptionDatabaseAccessObject
 * Allows other classes to access information from the Subscription table in the database.
 * @author Mathieu Bernardin
 */
public class SubscriptionDatabaseAccessObject extends DatabaseAccessObject{
    /**
     * Converts a stored date text (yyyy-MM-dd, yyyy-MM-dd HH:mm, or yyyy-MM-dd HH:mm:ss[.SSS]) to a {@link Date}.
     * @param text - the stored text.
     * @return the parsed date; null if the text is empty or unreadable.
     */
    private static Date readDate(String text){
        if(text==null)return null;
        text=text.trim().replace('T',' ');
        if(text.length()==10)text+=" 00:00:00";
        else if(text.length()==16)text+=":00";
        try{
            return new Date(java.sql.Timestamp.valueOf(text).getTime());
        }
        catch(IllegalArgumentException e){
            return null;
        }
    }
    /**
     * Gets all registered subscriptions in the database.
     * @return Set of all registered subscriptions; null if a connection error occurs.
     */
    public static Set<Subscription> getAll(){
        try(Connection connection=DriverManager.getConnection(target);
            Statement query=connection.createStatement();
            ResultSet resultSet=query.executeQuery("SELECT * FROM Subscription;")){
            Set<Subscription> results=new HashSet<>();
            while(resultSet.next()){
                int subscription_id=resultSet.getInt("subscription_id");
                int user_id=resultSet.getInt("user_id");
                int conference_id=resultSet.getInt("conference_id");
                boolean waitinglist_status=Boolean.parseBoolean(resultSet.getString("waitinglist_status"));
                Date waitinglist_position=readDate(resultSet.getString("waitinglist_position"));
                results.add(new Subscription(subscription_id, user_id, conference_id, waitinglist_status, waitinglist_position));
            }
            return results;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Registers a new subscription in the database.
     * @param user_id - the ID of the user who made the subscription.
     * @param conference_id - the ID of the conference being subscribed to.
     * @param waitinglist_status - wether or not this subscription is waitlisted.
     * @param waitinglist_position - the time the subscription was made. Used for determining where in the waitlist users are.
     * @return true if succesful; false otehrwise.
     */
    public static boolean create(int user_id,int conference_id,boolean waitinglist_status,Date waitinglist_position){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement inserter=connection.prepareStatement("INSERT INTO Subscription (user_id, conference_id, waitinglist_status, waitinglist_position) VALUES (?, ?, ?, ?);");){
            inserter.setInt(1,user_id);
            inserter.setInt(2,conference_id);
            inserter.setString(3,String.valueOf(waitinglist_status));
            inserter.setString(4,waitinglist_position.toString()+" 00:00:00");
            inserter.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Removes a subscription from the database.
     * @param user_id - the ID of the user trying to unsubscribe.
     * @param conference_id - the ID of the conference to be unsubscribed from.
     * @return true if succesful; false otheriwse.
     */
    public static boolean remove(int user_id,int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement remover=connection.prepareStatement("DELETE FROM Subscription WHERE user_id=? AND conference_id=?;");){
            remover.setInt(1,user_id);
            remover.setInt(2,conference_id);
            remover.executeUpdate();
            return true;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return false;
        }
    }
    /**
     * Dewaitlists a user from a conference.
     * @param user_id - the ID of the user to be dewaitlisted.
     * @param conference_id - the ID of the conference to be dewaitlisted from.
     * @return true if succesful; false otherwise.
     */
    public static boolean removeFromWaitingList(int user_id,int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement updater=connection.prepareStatement("UPDATE Subscription SET waitinglist_status='False' WHERE user_id=? AND conference_id=?;");){
            updater.setInt(1,user_id);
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
     * Gets all of a user's subscriptions.
     * @param user_id - the ID of the user to find subscriptions for.
     * @return Set of the user's subscriptions; null if none found.
     */
    public static Set<Conference> getSubscriptions(int user_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE user_id=?;");){
            query.setInt(1,user_id);
            ResultSet resultSet=query.executeQuery();
            Set<Conference> subscriptions=new HashSet<>();
            while(resultSet.next()){
                subscriptions.add(ConferenceDatabaseAccessObject.getById(resultSet.getInt("conference_id")));
            }
            return subscriptions;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets all of a user's confirmed (non-waitlisted) subscriptions.
     * @param user_id - the ID of the user to find confirmed subscriptions for.
     * @return Set of the user's confirmed subscriptions; null if none found.
     */
    public static Set<Conference> getConfirmedSubscriptions(int user_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE user_id=? AND LOWER(waitinglist_status)='false';");){
            query.setInt(1,user_id);
            ResultSet resultSet=query.executeQuery();
            Set<Conference> subscriptions=new HashSet<>();
            while(resultSet.next()){
                subscriptions.add(ConferenceDatabaseAccessObject.getById(resultSet.getInt("conference_id")));
            }
            return subscriptions;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets all of a user's waitlisted subscriptions.
     * @param user_id - the ID of the user to find waitlisted subscriptions for.
     * @return Set of the user's waitlisted subscriptions; null if none found.
     */
    public static Set<Conference> getWaitlistedSubscriptions(int user_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE user_id=? AND LOWER(waitinglist_status)='true';");){
            query.setInt(1,user_id);
            ResultSet resultSet=query.executeQuery();
            Set<Conference> subscriptions=new HashSet<>();
            while(resultSet.next()){
                subscriptions.add(ConferenceDatabaseAccessObject.getById(resultSet.getInt("conference_id")));
            }
            return subscriptions;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets all of a conference's subscribers.
     * @param conference_id - the ID of the conference to find subscribers for.
     * @return Set of the conference's subscribers; null if none found.
     */
    public static Set<User> getSubscribers(int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE conference_id=?;");){
            query.setInt(1,conference_id);
            ResultSet resultSet=query.executeQuery();
            Set<User> subscribers=new HashSet<>();
            while(resultSet.next()){
                subscribers.add(UserDatabaseAccessObject.getById(resultSet.getInt("user_id")));
            }
            return subscribers;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets all of a conference's confirmed (non-waitlisted) subscribers.
     * @param conference_id - the ID of the conference to find confirmed subscribers for.
     * @return Set of the conference's confirmed subscribers; null if none found.
     */
    public static Set<User> getConfirmedSubscribers(int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE conference_id=? AND LOWER(waitinglist_status)='false';");){
            query.setInt(1,conference_id);
            ResultSet resultSet=query.executeQuery();
            Set<User> subscribers=new HashSet<>();
            while(resultSet.next()){
                subscribers.add(UserDatabaseAccessObject.getById(resultSet.getInt("user_id")));
            }
            return subscribers;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    /**
     * Gets all of a conference's waitlisted subscribers.
     * @param conference_id - the ID of the conference to find waitlisted subscribers for.
     * @return Set of the conference's waitlisted subscribers; null if none found.
     */
    public static Set<User> getWaitlistedSubscribers(int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE conference_id=? AND LOWER(waitinglist_status)='true';");){
            query.setInt(1,conference_id);
            ResultSet resultSet=query.executeQuery();
            Set<User> subscribers=new HashSet<>();
            while(resultSet.next()){
                subscribers.add(UserDatabaseAccessObject.getById(resultSet.getInt("user_id")));
            }
            return subscribers;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
    // TODO javadocs
    public static Subscription getSubscription(int user_id,int conference_id){
        try(Connection connection=DriverManager.getConnection(target);
            PreparedStatement query=connection.prepareStatement("SELECT * FROM Subscription WHERE conference_id=? AND user_id=?;");){
            query.setInt(1,conference_id);
            query.setInt(2,user_id);
            ResultSet resultSet=query.executeQuery();
            if(resultSet.next()){
                int subscription_id=resultSet.getInt("subscription_id");
                boolean waitinglist_status=Boolean.parseBoolean(resultSet.getString("waitinglist_status"));
                Date waitinglist_position=readDate(resultSet.getString("waitinglist_position"));
                return new Subscription(subscription_id,user_id,conference_id,waitinglist_status,waitinglist_position);
            }
            return  null;
        }
        catch(SQLException e){
            LoggingService.logSQL(e);
            return null;
        }
    }
}