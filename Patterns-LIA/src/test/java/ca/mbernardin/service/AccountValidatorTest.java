package ca.mbernardin.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
    public void testPositiveValidateNewAccount(){}
    @Test
    public void testPositiveValidateAge(){}
    @Test
    public void testPositiveValidateName(){}
    @Test
    public void testPositiveValidateEmail(){}
    @Test
    public void testPositiveValidatePsswd(){}
    @Test
    public void testNegativeValidateNewAccount(){}
    @Test
    public void testNegativeValidateAge(){}
    @Test
    public void testNegativeValidateName(){}
    @Test
    public void testNegativeValidateEmail(){}
    @Test
    public void testNegativeValidatePsswd(){}
}
