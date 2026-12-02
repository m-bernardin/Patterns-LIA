package ca.mbernardin.service;

import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
* Tests login authentication validation.
* @author Manal
*/
public class LoginServiceTest{

	    @Test
	    void testEmptyEmail(){
	        assertNull(LoginService.authenticate("", "password123"));
	    }
	    @Test
	    void testEmptyPassword(){
	        assertNull(LoginService.authenticate("test@gmail.com", ""));
	    }
	    @Test
	    void testNullEmail(){
	        assertNull(LoginService.authenticate(null, "password123"));
	    }
	    @Test
	    void testNullPassword(){
	        assertNull(LoginService.authenticate("test@gmail.com", null));
	    }
	    @Test
	    void testBlankEmail(){
	        assertNull(LoginService.authenticate("  ", "password123"));
	    }

}
