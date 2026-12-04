package ca.mbernardin.i18n;

import ca.mbernardin.model.Session;

import java.util.Locale;
import java.util.ResourceBundle;
/**
 * I18n
 * Internationalization class for switching languages for UI
 * @author Mohammad
 */
public final class I18n {
    private I18n(){}

    /**
     *  Gets the keys (data) from the properties files, sets the default language to English.
     */
    public static ResourceBundle bundle() {
        Locale locale = Session.getLocale();
        if(locale == null) locale = Locale.ENGLISH;
        return ResourceBundle.getBundle("ca.mbernardin.i18n.messages", locale);
    }

    /**
     *  Displays translated text.
     * @param key the specific key used in the target properties file.
     * @return returns the translated text.
     */
    public static String translate(String key) {
        return bundle().getString(key);
    }
}
