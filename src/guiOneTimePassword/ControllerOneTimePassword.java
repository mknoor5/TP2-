package guiOneTimePassword;

import java.util.UUID;

import database.Database;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import passwordEvaluationTestbedMain.PasswordEvaluationTestingAutomation;

public class ControllerOneTimePassword {
	
	/*-********************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	 */

	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;		

	
	/**********
	 * <p> Method: doSelectUser() </p>
	 * 
	 * <p> Description: This method uses the ComboBox widget, fetches which item in the ComboBox
	 * was selected (a user in this case), and establishes that user and the current user, setting
	 * easily accessible values without needing to do a query. </p>
	 * 
	 */
	protected static void doSelectUser() {
		ViewOneTimePassword.theSelectedUser = 
				(String) ViewOneTimePassword.combobox_SelectUser.getValue();
		theDatabase.getUserAccountDetails(ViewOneTimePassword.theSelectedUser);
		setupSelectedUser();
	}
	
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 */
	protected static void repaintTheWindow() {
		// Clear what had been displayed
		ViewOneTimePassword.theRootPane.getChildren().clear();
		
		// Determine which of the two views to show to the user
		if (ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") == 0) {
			// Only show the request to select a user to be updated and the ComboBox
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails, 
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser, ViewOneTimePassword.combobox_SelectUser, 
					ViewOneTimePassword.line_Separator4, ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout, ViewOneTimePassword.button_Quit);
		}
		else {
			// Show all the fields as there is a selected user (as opposed to the prompt)
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails,
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser,
					ViewOneTimePassword.combobox_SelectUser, 
					ViewOneTimePassword.label_CurrentRoles,
					ViewOneTimePassword.button_AddRole,
					ViewOneTimePassword.line_Separator4, 
					ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout,
					ViewOneTimePassword.button_Quit);
		}
		
		// Add the list of widgets to the stage and show it
		
		// Set the title for the window
		ViewOneTimePassword.theStage.setTitle("CSE 360 Foundation Code: Admin Opertaions Page");
		ViewOneTimePassword.theStage.setScene(ViewOneTimePassword.theOneTimePasswordScene);
		ViewOneTimePassword.theStage.show();
	}
	
	
	/**********
	 * <p> Method: setupSelectedUser() </p>
	 * 
	 * <p> Description: This method fetches the current values for the widgets whose values change
	 * based on which user has been selected and any actions that the admin takes. </p>
	 * 
	 */
	private static void setupSelectedUser() {
		System.out.println("*** Entering setupSelectedUser");
		
		// Create the list of roles that could be added for the currently selected user (e.g., Do
		// not show a role to add that the user already has!)
		ViewOneTimePassword.addList.clear();
		ViewOneTimePassword.addList.add("<Select a role>");
		if (!theDatabase.getCurrentAdminRole())
			ViewOneTimePassword.addList.add("Admin");
		if (!theDatabase.getCurrentNewStaff())
			ViewOneTimePassword.addList.add("Staff");
		if (!theDatabase.getCurrentNewStudent())
			ViewOneTimePassword.addList.add("Student");

		// Create the list of roles that could be removed for the currently selected user (e.g., Do
		// not show a role to remove that the user does not have!)
		ViewOneTimePassword.removeList.clear();
		ViewOneTimePassword.removeList.add("<Select a role>");
		if (theDatabase.getCurrentAdminRole())
			ViewOneTimePassword.removeList.add("Admin");
		if (theDatabase.getCurrentNewStaff())
			ViewOneTimePassword.removeList.add("Staff");
		if (theDatabase.getCurrentNewStudent())
			ViewOneTimePassword.removeList.add("Student");
		
		// Create the list or roles that the user currently has with proper use of a comma between
		// items
		boolean notTheFirst = false;
		String theCurrentRoles = "";
		
		// Admin role - It can only be at the head of a list
		if (theDatabase.getCurrentAdminRole()) {
			theCurrentRoles += "Admin";
			notTheFirst = true;
		}
		
		// Roles 1 - It could be at the head of the list or later in the list
		if (theDatabase.getCurrentNewStaff()) {
			if (notTheFirst)
				theCurrentRoles += ", Staff"; 
			else {
				theCurrentRoles += "Staff";
				notTheFirst = true;
			}
		}

		// Roles 2 - It could be at the head of the list or later in the list
		if (theDatabase.getCurrentNewStudent()) {
			if (notTheFirst)
				theCurrentRoles += ", Student"; 
			else {
				theCurrentRoles += "Student";
				notTheFirst = true;
			}
		}

		// Given the above actions, populate the related widgets with the new values
		ViewOneTimePassword.label_CurrentRoles.setText("This user's current roles: " + 
				theCurrentRoles);		
		ViewOneTimePassword.setupComboBoxUI(ViewOneTimePassword.combobox_SelectRoleToAdd, "Dialog",
				16, 150, 280, 205);
		ViewOneTimePassword.combobox_SelectRoleToAdd.setItems(FXCollections.
				observableArrayList(ViewOneTimePassword.addList));
		ViewOneTimePassword.combobox_SelectRoleToAdd.getSelectionModel().clearAndSelect(0);		
		ViewOneTimePassword.setupButtonUI(ViewOneTimePassword.button_AddRole, "Dialog", 16, 150, 
				Pos.CENTER, 460, 205);
		ViewOneTimePassword.setupComboBoxUI(ViewOneTimePassword.combobox_SelectRoleToRemove, "Dialog",
				16, 150, 280, 275);
		ViewOneTimePassword.combobox_SelectRoleToRemove.setItems(FXCollections.
				observableArrayList(ViewOneTimePassword.removeList));
		ViewOneTimePassword.combobox_SelectRoleToRemove.getSelectionModel().select(0);

		// Repaint the window showing this new values
		repaintTheWindow();

	}
	
	
	/**********
	 * <p> Method: performAddRole() </p>
	 * 
	 * <p> Description: This method adds a new role to the list of role in the ComboBox select
	 * list. </p>
	 * 
	 */
	protected static void performOneTimePassword() {
		
		// Create a 8 character random one time password.
		 String OneTimePassword = UUID.randomUUID().toString().substring(0, 8);
		 // update password in the database
		 theDatabase.updatePassword(ViewOneTimePassword.theSelectedUser, OneTimePassword);
		 System.out.println(OneTimePassword);
		 
		
	}
	
	
	
	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 * 
	 */
	protected static void performReturn() {
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewOneTimePassword.theStage,
				ViewOneTimePassword.theUser);
	}
	
	
	/**********
	 * <p> Method: performLogout() </p>
	 * 
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 * 
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewOneTimePassword.theStage);
	}
	
	
	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 * 
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}