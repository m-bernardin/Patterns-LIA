package ca.mbernardin.service;

import java.util.HashSet;
import java.util.Set;

import ca.mbernardin.dao.UserDatabaseAccessObject;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.exceptions.InvalidFormatException;

/**
 *  Class for verifying user input before getting it to the database, or controller.
 * @author Mohammad
 */

public class UserService {
    /**
     * Validates the provided account information and, if valid, creates a new
     * user account with a hashed password.
     * @param name - the full name for the new account.
     * @param email - the email for the new account.
     * @param age - the age for the new account, as a String.
     * @param psswd - the plaintext password for the new account.
     * @return - true if the account was created successfully; false otherwise.
     * @throws InvalidFormatException - if any of the provided fields are invalid.
     */
    public static boolean serviceCreateAccount(String name,String email,String age,String psswd) throws InvalidFormatException{
        if(AccountValidator.validateNewAccount(name, email, age, psswd))return UserDatabaseAccessObject.create(name, email, numerizeAge(age), HashingService.hash(psswd));
        return false;
    }
    /**
     * Updates the current user's full name, if the provided name is valid.
     * @param fullname - the new full name.
     */
    public static void serviceModifyName(String fullname) {
        if(isValidName(fullname)) {
            UserDatabaseAccessObject.updateFullName(Session.getCurrentUserId(), fullname);
        }
    }
    /**
     * Updates the current user's email, if the provided email is valid.
     * @param email - the new email.
     */
    public static void serviceModifyEmail(String email) {
        if(isValidEmail(email)) {
            UserDatabaseAccessObject.updateEmail(Session.getCurrentUserId(), email);
        }

    }
    /**
     * Updates the current user's age, if the provided age is valid.
     * @param age - the new age, as a String.
     */
    public static void serviceModifyAge(String age) {
        if(isRightAge(age)){
            UserDatabaseAccessObject.updateAge(Session.getCurrentUserId(), numerizeAge(age));
        }
    }
    /**
     * Checks whether the provided name matches the required format.
     * @param name - the name to validate.
     * @return true if the name is valid; false otherwise.
     */
    public static boolean isValidName(String name){return AccountValidator.validateName(name.trim() + " ");}

    /**
     * Checks whether the provided email matches the required format.
     * @param email - the email to validate.
     * @return true if the email is valid; false otherwise.
     */
    public static boolean isValidEmail(String email){return AccountValidator.validateEmail(email);}

    /**
     * Checks whether the provided age is a valid, positive integer.
     * @param age - the age to validate, as a String.
     * @return true if the age is valid; false otherwise.
     */
    public static boolean isRightAge(String age){return AccountValidator.validateAge(age);}

    /**
     * Parses an age String into an int.
     * @param age - the age to parse.
     * @return the parsed age, or -1 if the String is not a valid integer.
     */
    private static int numerizeAge(String age){
        try{
            return Integer.parseInt(age);
        }
        catch(NumberFormatException e){
            return -1;
        }
    }
    public static Set<Integer> getIds(){
        Set<User> confs=UserDatabaseAccessObject.getAll();
        Set<Integer> ids=new HashSet<>();
        confs.forEach(t->ids.add(t.getUserId()));
        return ids;
    }
    public static boolean emailExists(String email) {
        return UserDatabaseAccessObject.getIdByEmail(email) != -1;
    }
}
