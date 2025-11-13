package guiAdminHome;

import database.Database;
import guiDeleteUsers.ViewDeleteUsers;
import javafx.scene.control.Alert;
import java.util.List;
import java.util.regex.Pattern;

 
/*******
 * <p> Title: GUIAdminHomePage Class. </p>
 * 
 * <p> Description: The Java/FX-based Admin Home Page.  This class provides the controller actions
 * basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page contains a number of buttons that have not yet been implemented.  WHen those buttons
 * are pressed, an alert pops up to tell the user that the function associated with the button has
 * not been implemented. Also, be aware that What has been implemented may not work the way the
 * final product requires and there maybe defects in this code.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-08-17 Initial version
 *  
 */

public class ControllerAdminHome {
	
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	*/

	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/**********
	 * <p> 
	 * 
	 * Title: performInvitation () Method. </p>
	 * 
	 * <p> Description: Protected method to send an email inviting a potential user to establish
	 * an account and a specific role. </p>
	 */
	protected static void performInvitation () {
		// Verify that the email address is valid - If not alert the user and return
		String emailAddress = ViewAdminHome.text_InvitationEmailAddress.getText();
		if (invalidEmailAddress(emailAddress)) {
			return;
		}
		
		// Check to ensure that we are not sending a second message with a new invitation code to
		// the same email address.  
		if (theDatabase.emailaddressHasBeenUsed(emailAddress)) {
			ViewAdminHome.alertEmailError.setContentText(
					"An invitation has already been sent to this email address.");
			ViewAdminHome.alertEmailError.showAndWait();
			return;
		}
		
		// Inform the user that the invitation has been sent and display the invitation code
		String theSelectedRole = (String) ViewAdminHome.combobox_SelectRole.getValue();
		String invitationCode = theDatabase.generateInvitationCode(emailAddress,
				theSelectedRole);
		String msg = "Code: " + invitationCode + " for role " + theSelectedRole + 
				" was sent to: " + emailAddress;
		System.out.println(msg);
		ViewAdminHome.alertEmailSent.setContentText(msg);
		ViewAdminHome.alertEmailSent.showAndWait();
		
		// Update the Admin Home pages status
		ViewAdminHome.text_InvitationEmailAddress.setText("");
		ViewAdminHome.label_NumberOfInvitations.setText("Number of outstanding invitations: " + 
				theDatabase.getNumberOfInvitations());
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: manageInvitations () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
	
		protected static void manageInvitations() {

	        // this calls to the db to get all invites
	        List<String> invitations = theDatabase.getAllInvitations();
	        StringBuilder sb = new StringBuilder();

	        // if we dont have any invitations then this prints that we dont have any
	        if (invitations.isEmpty()) {
	            sb.append("No active invitations found.");
	        } else {

	        // this else will now actually add the invites
	            for (String invite : invitations) {
	                sb.append(invite).append("\n");
	            }
	        }

	        // this will actually show the message in the manage invites pop up window in gui
	        ViewAdminHome.alertNotImplemented.setTitle("Manage Invitations");
	        ViewAdminHome.alertNotImplemented.setHeaderText("Active Invitations");
	        ViewAdminHome.alertNotImplemented.setContentText(sb.toString());
	        ViewAdminHome.alertNotImplemented.showAndWait();
	    }
	
	/**********
	 * <p> 
	 * 
	 * Title: setOnetimePassword () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
		protected static void setOnetimePassword () {
		    // Instead of stub warning, just open your OTP GUI
		    guiOneTimePassword.ViewOneTimePassword.displayOneTimePassword(ViewAdminHome.theStage, ViewAdminHome.theUser);
		}
	
	/**********
	 * <p> 
	 * 
	 * Title: deleteUser () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
	public static void deleteUsers() {
	    ViewDeleteUsers.displayDeleteUsers(ViewAdminHome.theStage, ViewAdminHome.theUser);
	}
	
	
	/**********
	 * <p> 
	 * 
	 * Title: listUsers () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
	protected static void listUsers() {
	    try {
	    	//we are getting the list from the database
	        List<String> users = theDatabase.getUserList();

	        // telling user is empty/null and doesn't display anything
	        if (users == null || users.isEmpty()) {
	            Alert alert = new Alert(Alert.AlertType.INFORMATION);
	            alert.setTitle("User List");
	            alert.setHeaderText("No Users Found");
	            alert.setContentText("There are no users currently registered.");
	            alert.showAndWait();
	        } else {
	        	  // this will remove the select a user prompt thingy
	            users.remove("<Select a User>"); 
	            guiUserList.ViewUserList.show(ViewAdminHome.theStage, users); // show in same window
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        Alert alert = new Alert(Alert.AlertType.ERROR);
	        alert.setTitle("Error");
	        alert.setHeaderText("Database Error");
	        alert.setContentText("Could not fetch the user list.");
	        alert.showAndWait();
	    }
	}
	
	

	/**********
	 * <p> 
	 * 
	 * Title: addRemoveRoles () Method. </p>
	 * 
	 * <p> Description: Protected method that allows an admin to add and remove roles for any of
	 * the users currently in the system.  This is done by invoking the AddRemoveRoles Page. There
	 * is no need to specify the home page for the return as this can only be initiated by and
	 * Admin.</p>
	 */
	protected static void addRemoveRoles() {
		guiAddRemoveRoles.ViewAddRemoveRoles.displayAddRemoveRoles(ViewAdminHome.theStage, 
				ViewAdminHome.theUser);
	}
	

	/**********
	 * <p> 
	 * 
	 * Title: invalidEmailAddress () Method. </p>
	 * 
	 * <p> Description: Protected method that is intended to check an email address before it is
	 * used to reduce errors.  The code currently only checks to see that the email address is not
	 * empty.  In the future, a syntactic check must be performed and maybe there is a way to check
	 * if a properly email address is active.</p>
	 * 
	 * @param emailAddress	This String holds what is expected to be an email address
	 */
	
	// Email validation
	
		/* Local part (before @)
		 Can't start or end with dot (.)
		 No consecutive dots (.._
		 Only letters, digits, ., _, %, +, -
		 1 - 64 characters
		 Cannot be only digits
		 */
		private static final Pattern LOCAL_PART_PATTERN = Pattern.compile(
				"^(?![.])(?!.*[.]{2})(?!\\d+$)[A-Za-z0-9._%+-]{1,64}(?<![.])$"
		);
		
		/* Domain (after @)
		 Letters, digits, hyphens
		 1 - 63 characters
		 No starting/ending with "-"
		 */
		private static final Pattern DOMAIN_LABEL_PATTERN = Pattern.compile(
				"^(?!-)[A-Za-z0-9-]{1,63}(?<!-)$"
		);
		
		private static boolean isValidEmail(String email) {
			if (email == null) return false;
			email = email.trim();
			
			if(email.length() < 3 || email.length() > 254) return false;
			
			String[] parts = email.split("@", -1);
			if (parts.length != 2) return false;
			
			String local = parts[0];
			String domain = parts[1];
			
			if (!LOCAL_PART_PATTERN.matcher(local).matches()) return false;
			
			String[] labels = domain.split("\\.");
			if(labels.length < 2) return false;
			
			for (String label : labels) {
				if (!DOMAIN_LABEL_PATTERN.matcher(label).matches()) return false;
			}
			
			String tld = labels[labels.length - 1];
			if (!tld.matches("[A-Za-z]{2,}$")) return false;
			
			return true;
		}
		
		
		protected static boolean invalidEmailAddress(String emailAddress) {
			if(!isValidEmail(emailAddress)) {
				ViewAdminHome.alertEmailError.setTitle("Invalid Email");
				ViewAdminHome.alertEmailError.setHeaderText("Email address is not valid");
				ViewAdminHome.alertEmailError.setContentText(
						"Please enter a valid email address.\n\n" +
							    "Rules:\n" +
							    "• Local part: letters, digits, ., _, %, +, -\n" +
							    "- Cannot start/end with '.' and cannot contain '..'\n" +
							    "- Cannot be just numbers\n" +
							    "• Domain: letters, digits, hyphens (no leading trailing '-')\n" +
							    "- Must have a dot \n" +
							    "- TLD must be only letters (at least 2 letters and no hyphens)"
				);
				ViewAdminHome.alertEmailError.showAndWait();
				return true;
			}
			return false;
		}

	
	/**********
	 * <p> 
	 * 
	 * Title: performLogout () Method. </p>
	 * 
	 * <p> Description: Protected method that logs this user out of the system and returns to the
	 * login page for future use.</p>
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewAdminHome.theStage);
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: performQuit () Method. </p>
	 * 
	 * <p> Description: Protected method that gracefully terminates the execution of the program.
	 * </p>
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}
