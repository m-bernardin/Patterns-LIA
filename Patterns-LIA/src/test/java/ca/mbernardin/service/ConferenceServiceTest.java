package ca.mbernardin.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

/**
 * Tests conference validation.
 * @author Manal
 */

public class ConferenceServiceTest{
	 @Test
	    void testValidCap(){
	        assertTrue(ConferenceService.isValidCapacity(50));
	    }
	    @Test
	    void testZeroCap(){
	        assertFalse(ConferenceService.isValidCapacity(0));
	    }
	    @Test
	    void testNegativeCap(){
	        assertFalse(ConferenceService.isValidCapacity(-10));
	    }

	    @Test
	    void testValidDate(){
	        LocalDate start = LocalDate.of(2026, 12, 10);
	        LocalDate end = LocalDate.of(2026, 12, 12);
	        assertTrue(ConferenceService.isValidDate(start, end));
	    }
	    @Test
	    void testInvalidDate(){
	        LocalDate start = LocalDate.of(2026, 12, 12);
	        LocalDate end = LocalDate.of(2026, 12, 10);
	        assertFalse(ConferenceService.isValidDate(start, end));
	    }
	    @Test
	    void testSameDate(){
	        LocalDate date = LocalDate.of(2026, 12, 10);
	        assertTrue(ConferenceService.isValidDate(date, date));
	    }
	    @Test
	    void testNullStartDate(){
	        assertFalse(ConferenceService.isValidDate(null, LocalDate.now()));
	    }
	    @Test
	    void testNullEndDate(){
	        assertFalse(ConferenceService.isValidDate(LocalDate.now(), null));
	    }

}
