package ca.mbernardin.service;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

/**
 * Tests participant registration and waiting-list.
 * @author Manal
 */
public class ParticipantServiceTest{
	@Test
    void testRegisterNullConference(){
        assertFalse(ParticipantService.register(1, null));
    }

    @Test
    void testRegisterInvalidUser(){
        assertFalse(ParticipantService.register(-1, null));
    }

    @Test
    void testWaitingListNullConference(){
        assertFalse(ParticipantService.joinWaitingList(1, null));
    }

    @Test
    void testWaitingListInvalidUser(){
        assertFalse(ParticipantService.joinWaitingList(-1, null));
    }

    @Test
    void testFillAvailableSeatNullConference(){
        assertFalse(ParticipantService.fillAvailableSeat(null));
    }

}
