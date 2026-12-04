package ca.mbernardin.model;

import java.util.Locale;

public class Session {
    private static final Session INSTANCE = new Session();

    private static User currentUser;
    private static Locale locale = Locale.ENGLISH;

    private Session() {}
    public static Session getInstance() {
        return INSTANCE;
    }

    public static User getCurrentUser() {
        return currentUser;
    }
    public static void setCurrentUser(User newUser) {
        currentUser = newUser;
    }

    public static int getCurrentUserId() {

        if(currentUser != null) {
            return currentUser.getUserId();
        }
        else {
            return -1;
        }
    }
    public static void clear() {
        currentUser = null;
    }

    public static Locale getLocale() {
        return locale;
    }

    public static void setLocale(Locale locale) {
        Session.locale = locale;
    }

    public static void toggleLocale() {
        if(getLocale() == Locale.FRENCH) {
            setLocale(Locale.ENGLISH);
        }
        else if(getLocale() == Locale.ENGLISH) {
            setLocale(Locale.FRENCH);
        }
    }
}
