package ca.mbernardin.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ca.mbernardin.service.exceptions.InvalidFormatException;

/**
 * AccountValidatorTest
 */
public class AccountValidatorTest {
    private String validName="Wally-Dorde Borkus ";
    private String validEmail="_w.Dorde-12@99.1_f-m.info";
    private String validAge="42";
    private String validPsswd="-#W4d3...!";
    private String invalidName="#!!!!";
    private String invalidEmail="[]aass@";
    private String invalidAge="-2";
    private String invalidPsswd="aaa{}";
    @Test
    public void testPositiveValidateNewAccount(){
        boolean passed;
        try{
            passed=AccountValidator.validateNewAccount(validName,validEmail,validAge,validPsswd);
        }
        catch(InvalidFormatException e){
            passed=false;
        }
        assertTrue(passed);
    }
    @Test
    public void testPositiveValidateAge(){
        assertTrue(AccountValidator.validateAge(validAge));
    }
    @Test
    public void testPositiveValidateName(){
        assertTrue(AccountValidator.validateName(validName));
    }
    @Test
    public void testPositiveValidateEmail(){
        assertTrue(AccountValidator.validateEmail(validEmail));
    }
    @Test
    public void testPositiveValidatePsswd(){
        assertTrue(AccountValidator.validatePsswd(validPsswd));
    }
    @Test
    public void testNegativeValidateNewAccount(){
        boolean passed;
        try{
            passed=AccountValidator.validateNewAccount(invalidName,invalidEmail,invalidAge,invalidPsswd);
        }
        catch(InvalidFormatException e){
            passed=false;
        }
        assertFalse(passed);
    }
    @Test
    public void testNegativeValidateAge(){
        assertFalse(AccountValidator.validateAge(invalidAge));
    }
    @Test
    public void testNegativeValidateName(){
        assertFalse(AccountValidator.validateName(invalidName));
    }
    @Test
    public void testNegativeValidateEmail(){
        assertFalse(AccountValidator.validateEmail(invalidEmail));
    }
    @Test
    public void testNegativeValidatePsswd(){
        assertFalse(AccountValidator.validatePsswd(invalidPsswd));
    }
}
