package ca.mbernardin.service;
import ca.mbernardin.dao.UserDatabaseAccessObject;
import ca.mbernardin.dao.PasswordDatabaseAccessObject;
import ca.mbernardin.model.User;

/**
 * Handles user authentication
 * @author Manal  
 */
public class LoginService {
	/**
	* Authenticates a user using email and password.
	*/
	 public static User authenticate(String email, String password) {
	 if(email == null || password == null) {
	        return null;
	    }
	    if(email.trim().isEmpty() || password.isEmpty()) {
	        return null;
	    }
	  //Find user 
	    int userId = UserDatabaseAccessObject.getIdByEmail(email.trim());
	    if(userId == -1) {
	        return null;
	    }
	    //Hash password
	    String hashedPassword = HashingService.hash(password);
	    // Validate password
	    if(hashedPassword == null ||
	        !PasswordDatabaseAccessObject.validatePassword(userId, hashedPassword)) {
	        return null;
	    }
	    // Return authenticated user
	    return UserDatabaseAccessObject.getById(userId);
	}

}
