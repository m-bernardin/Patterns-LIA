package ca.mbernardin.service;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.Subscription;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;
import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import java.util.Set;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 Handles participant registration, scheduling overlaps, and waiting-list management.
 * @author Manal
 **/
public class ParticipantService {

    /**
     * Counts confirmed participants for a conference.
     * excluding participants on the waiting list
     * @param conferenceId the conference ID
     * @return number of confirmed participants, or -1 on error
     */
    public static int countRegistered(int conferenceId) {
        Set<Subscription> subscriptions =SubscriptionDatabaseAccessObject.getAll();
        if(subscriptions == null) {
            return -1;
        }
        return (int) subscriptions.stream()
                .filter(s -> s.getConference_id() == conferenceId)
                .filter(s -> !s.isWaitinglist_status())
                .count();
    }
    /**
     * Checks whether a participant already has a subscription.
     * @param userId the participant ID
     * @param conferenceId the conference ID
     * @return true if the participant can subscribe
     */
    public static boolean canSubscribe(int userId, int conferenceId) {
        Set<Subscription> subscriptions = SubscriptionDatabaseAccessObject.getAll();
        if(subscriptions == null) {
            return false;
        }
        return subscriptions.stream()
                .noneMatch(s->s.getUser_id() == userId && s.getConference_id()==conferenceId);
    }
    /**
     *  Registers a participant if seats are available
     * @param userId the participant ID
     * @param conference the selected conference
     * @return true if registration is successful 
     */
    public static boolean register(int userId, Conference conference) {
        if(conference == null || userId <= 0) {
            return false;
        }
        int conferenceId = conference.getConferenceId();
        if(!canSubscribe(userId , conferenceId)) {
            return false;
        }
        int count = countRegistered(conferenceId);
        if(count == -1 || count >= conference.getCapacity()) {
            return false;
        }
        if(hasOverlaps(userId, conference)) {
            return false;
        }
        boolean isRegister= SubscriptionDatabaseAccessObject.create(userId, conferenceId, false, Date.valueOf(LocalDate.now()));
        return isRegister;
    }
    /**
     * Adds a participant to the waiting list of a full conference.
     * @param userId the participant ID
     * @param conference the selected conference
     * @return true if successfully added,
     */
    public static boolean joinWaitingList(int userId, Conference conference) {
        if(conference == null || userId <= 0 ) {
            return false;
        }
        int conferenceId = conference.getConferenceId();
        if(!canSubscribe(userId, conferenceId)) {
            return false;
        }
        int count = countRegistered(conferenceId);

        if(count == -1 || count < conference.getCapacity()) {
            return false;
        }
        boolean isWaitList = SubscriptionDatabaseAccessObject.create(userId, conferenceId, true, Date.valueOf(LocalDate.now()));
        return isWaitList;
    }

    /**
     * Checks whether a conference overlaps an existing registration.
     * @param userId the participant ID
     * @param conference the selected conference
     * @return true if a scheduling conflict exists
     */
    public static boolean hasOverlaps(int userId, Conference conference) {
        Set<Subscription> subscriptions =SubscriptionDatabaseAccessObject.getAll();
        if(subscriptions == null) {
            throw new IllegalStateException("Unable to check subscriptions.");
        }
        for(Subscription subscription : subscriptions) {
            if(subscription.getUser_id() == userId && !subscription.isWaitinglist_status()) {
                Conference exist = findConference(subscription.getConference_id());
                if(exist == null) {
                    continue;
                }
                if(!conference.getStartDate().after(exist.getEndDate()) && !conference.getEndDate().before(exist.getStartDate())) {
                    return true;
                }
            }
        }
        return false;
    }
    /**
     * Finds a conference by its ID.
     *
     * @param conferenceId the conference ID
     * @return the matching conference
     */
    private static Conference findConference(int conferenceId) {
        Set<Conference> conferences =ConferenceDatabaseAccessObject.getAll();
        if(conferences == null) {
            return null;
        }
        for(Conference conference : conferences) {
            if(conference.getConferenceId() == conferenceId) {
                return conference;
            }
        }
        return null;
    }
    /**
     * Fills an available seat with the next eligible participant
     * from the waiting list in FIFO order.
     * Skips participants with scheduling overlap.
     *
     * @param conference the selected conference
     * @return true if a seat is successfully filled
     */
    public static boolean fillAvailableSeat(Conference conference) {
        if(conference == null) {
            return false;
        }
        int conferenceId = conference.getConferenceId();
        int count = countRegistered(conferenceId);
        if(count == -1 || count >= conference.getCapacity()) {
            return false;
        }
        Set<Subscription> subs  =SubscriptionDatabaseAccessObject.getAll();
        if (subs== null) {
            return false;
        }
        Queue<Subscription> waitingList = subs.stream()
                .filter(s -> s.getConference_id() == conferenceId)
                .filter(Subscription::isWaitinglist_status)
                .sorted(Comparator.comparingInt(Subscription::getSubscription_id))
                .collect(Collectors.toCollection(LinkedList::new));
        while(!waitingList.isEmpty()) {
            Subscription next = waitingList.poll();
            if(!hasOverlaps(next.getUser_id(), conference)) {
                return SubscriptionDatabaseAccessObject.removeFromWaitingList(next.getUser_id(), conferenceId);
            }
        }
        return false;
    }

}