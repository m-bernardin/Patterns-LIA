package ca.mbernardin.service;

import ca.mbernardin.service.exceptions.InvalidFormatException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    @Test void validName_simple()      { assertTrue(UserService.isValidName("John Smith")); }
    //@Test void validName_hyphenated()  { assertTrue(UserService.isValidName("Jean-Luc Picard")); }
    @Test void invalidName_lowercase() { assertFalse(UserService.isValidName("john smith")); }
    @Test void invalidName_oneWord()   { assertFalse(UserService.isValidName("John")); }
    @Test void invalidName_empty()     { assertFalse(UserService.isValidName("")); }
    //@Test void invalidName_null()      { assertFalse(UserService.isValidName(null)); }

    @Test void validEmail_com()        { assertTrue(UserService.isValidEmail("a@b.com")); }
    @Test void validEmail_ca()         { assertTrue(UserService.isValidEmail("x.y-z@foo.ca")); }
    @Test void invalidEmail_noTld()    { assertFalse(UserService.isValidEmail("a@b")); }
    @Test void invalidEmail_badTld()   { assertFalse(UserService.isValidEmail("a@b.xyz")); }
    @Test void invalidEmail_spaces()   { assertFalse(UserService.isValidEmail("a b@c.com")); }

    @Test void validAge()              { assertTrue(UserService.isRightAge("25")); }
    @Test void zeroAge()               { assertFalse(UserService.isRightAge("0")); }
    @Test void negativeAge()           { assertFalse(UserService.isRightAge("-1")); }
    @Test void nonNumericAge()         { assertFalse(UserService.isRightAge("abc")); }
    @Test void overflowingAge()        { assertFalse(UserService.isRightAge("2147483648")); }
    @Test void emptyAge()              { assertFalse(UserService.isRightAge("")); }

    @Test void createAccount_invalidName_throws() {
        InvalidFormatException ex = assertThrows(InvalidFormatException.class,
                () -> UserService.serviceCreateAccount("john", "a@b.com", "25", "Password123!"));
        assertTrue(ex.getCauses().contains("name"));
    }

    @Test void createAccount_invalidEmail_throws() {
        InvalidFormatException ex = assertThrows(InvalidFormatException.class,
                () -> UserService.serviceCreateAccount("John Smith", "bad", "25", "Password123!"));
        assertTrue(ex.getCauses().contains("email"));
    }

    @Test void createAccount_multipleInvalid_collectsAllCauses() {
        InvalidFormatException ex = assertThrows(InvalidFormatException.class,
                () -> UserService.serviceCreateAccount("john", "bad", "-1", "short"));
        assertEquals(4, ex.getCauses().size());
    }
}