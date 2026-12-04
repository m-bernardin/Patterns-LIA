package ca.mbernardin.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * HashingServiceTest
 */
public class HashingServiceTest {
    private String theAnswer="42";
    private String theOtherAnswer="42";
    private String theFalseAnswer="41";
    @Test
    public void testPositiveSameTextDifferentVarsHashing(){
        assertTrue(HashingService.hash(theAnswer).equals(HashingService.hash(theOtherAnswer)));
    }
    @Test
    public void testPositiveSameTextHashing(){
        assertTrue(HashingService.hash(theAnswer).equals(HashingService.hash(theAnswer)));
    }
    @Test
    public void testNegativeDifferentHashDifferentText(){
        assertFalse(HashingService.hash(theAnswer).equals(HashingService.hash(theFalseAnswer)));
    }
}
