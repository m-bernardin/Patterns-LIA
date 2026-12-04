package ca.mbernardin.service;

import java.util.HashSet;
import java.util.Set;

import ca.mbernardin.dao.UserDatabaseAccessObject;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.exceptions.InvalidFormatException;

public class UserService {
    public static boolean serviceCreateAccount(String name,String email,String age,String psswd) throws InvalidFormatException{
        if(AccountValidator.validateNewAccount(name, email, age, psswd))return UserDatabaseAccessObject.create(name, email, numerizeAge(age), HashingService.hash(psswd));
        return false;
    }
    public static void serviceModifyName(String fullname) {
        if(isValidName(fullname)) {
            UserDatabaseAccessObject.updateFullName(Session.getCurrentUserId(), fullname);
        }
    }
    public static void serviceModifyEmail(String email) {
        if(isValidEmail(email)) {
            UserDatabaseAccessObject.updateEmail(Session.getCurrentUserId(), email);
        }

    }
    public static void serviceModifyAge(String age) {
        if(isRightAge(age)){
            UserDatabaseAccessObject.updateAge(Session.getCurrentUserId(), numerizeAge(age));
        }
    }
    public static boolean isValidName(String name){return AccountValidator.validateName(name);}
    public static boolean isValidEmail(String email){return AccountValidator.validateEmail(email);}
    public static boolean isRightAge(String age){return AccountValidator.validateAge(age);}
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
}
