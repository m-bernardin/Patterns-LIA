package ca.mbernardin.service;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.sql.Date;
import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.model.Conference;

/**
* Handles conference business rules.
* @author Manal
*/

public class ConferenceService {
	/**
     * Validates conference capacity.
     */
    public static boolean isValidCapacity(int capacity) {
        return capacity > 0;
    }
    
    /**
    * Validates conference dates.
    */
   public static boolean isValidDate(LocalDate startDate, LocalDate endDate) {
       if (startDate == null || endDate == null) {
           return false;
       }
       boolean whenEnd=!endDate.isBefore(startDate);
       return whenEnd;
   }
   
   /**
    * Creates a new conference.
    */
   public static boolean createConference(String title, int capacity,LocalDate startDate, LocalDate endDate, String location) {
       if (!isValidCapacity(capacity) || !isValidDate(startDate, endDate)|| title == null || title.trim().isEmpty()|| location == null || location.trim().isEmpty()) {
           return false;
       }
      boolean isCreate =ConferenceDatabaseAccessObject.create(title,capacity,Date.valueOf(startDate), Date.valueOf(endDate),location);
      return isCreate;
   }
   /**
    * Updates an existing conference.
    */
   public static boolean updateConference(int conferenceId, String title, int capacity,LocalDate startDate, LocalDate endDate, String location) {
       if (conferenceId == -1 || !isValidCapacity(capacity)|| !isValidDate(startDate, endDate)|| title == null || title.trim().isEmpty()|| location == null || location.trim().isEmpty()) {
           return false;
       }
       int registered = ParticipantService.countRegistered(conferenceId);
       if(registered ==-1 || capacity < registered) {
    	   return false;
       }
       boolean isUpdate= ConferenceDatabaseAccessObject.updateTitle(conferenceId, title) && ConferenceDatabaseAccessObject.updateCapacity(conferenceId, capacity)
               && ConferenceDatabaseAccessObject.updateStartDate(conferenceId, Date.valueOf(startDate))&& ConferenceDatabaseAccessObject.updateEndDate(conferenceId, Date.valueOf(endDate)) 
         && ConferenceDatabaseAccessObject.updateLocation(conferenceId, location);
          return isUpdate;
   }
    // TODO javadocs
    public static Set<Integer> getIds(){
        Set<Conference> confs=ConferenceDatabaseAccessObject.getAll();
        Set<Integer> ids=new HashSet<>();
        confs.forEach(t->ids.add(t.getConferenceId()));
        return ids;
    } 
}
