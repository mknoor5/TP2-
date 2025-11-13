package guiUserUpdate;

import java.util.Optional;
import java.util.regex.Pattern;

import database.Database;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.User;

import passwordEvaluationTestbedMain.PasswordEvaluationTestingAutomation;


/*******
 * <p> Title: ViewUserUpdate Class. </p>
 * 
 * <p> Description: The Java/FX-based User Update Page.  This page enables the user to update the
 * attributes about the user held by the system.  Currently, this page does not provide a mechanism
 * to change the Username and not all of the functions on this page are implemented.
 * 
 * Currently the following attributes can be updated:
 * 		- First Name
 * 		- Middle Name
 * 		- Last Name
 * 		- Preferred First Name
 * 		- Email Address
 * The page uses dialog boxes for updating these items.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.01		2025-08-19 Initial version plus new internal documentation
 *  
 */

public class ViewUserUpdate {

	/*-********************************************************************************************

	Attributes

	 */

	// These are the application values required by the user interface
	
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	private static TextInputDialog dialogUpdatePassword;

	
	
	
	// These are the widget attributes for the GUI. There are 3 areas for this GUI.
	
	// Unlike may of the other pages, the GUI on this page is not organized into areas and the user
	// is not able to logout, return, or quit from this page
	
	// These widgets display the purpose of the page and guide the user.
	private static Label label_ApplicationTitle = new Label("Update a User's Account Details");
    private static Label label_Purpose = 
    		new Label(" Use this page to define or update your account information."); 
    
    // These are static output labels and do not change during execution
	private static Label label_Username = new Label("Username:");
	private static Label label_Password = new Label("Password:");
	private static Label label_FirstName = new Label("First Name:");
	private static Label label_MiddleName = new Label("Middle Name:");
	private static Label label_LastName = new Label("Last Name:");
	private static Label label_PreferredFirstName = new Label("Preferred First Name:");
	private static Label label_EmailAddress = new Label("Email Address:");
	
	// These are dynamic labels and they change based on the user and user interactions.
	private static Label label_CurrentUsername = new Label();
	private static Label label_CurrentPassword = new Label();
	private static Label label_CurrentFirstName = new Label();
	private static Label label_CurrentMiddleName = new Label();
	private static Label label_CurrentLastName = new Label();
	private static Label label_CurrentPreferredFirstName = new Label();
	private static Label label_CurrentEmailAddress = new Label();
	
	// These buttons enable the user to edit the various dynamic fields.  The username and the
	// passwords for a user are currently not editable.
	private static Button button_UpdateUsername = new Button("Update Username");
	private static Button button_UpdatePassword = new Button("Update Password");
	private static Button button_UpdateFirstName = new Button("Update First Name");
	private static Button button_UpdateMiddleName = new Button("Update Middle Name");
	private static Button button_UpdateLastName = new Button("Update Last Name");
	private static Button button_UpdatePreferredFirstName = new Button("Update Preferred First Name");
	private static Button button_UpdateEmailAddress = new Button("Update Email Address");

	// This button enables the user to finish working on this page and proceed to the user's home
	// page determined by the user's role at the time of log in.
	private static Button button_ProceedToUserHomePage = new Button("Proceed to the User Home Page");
	
	// This is the end of the GUI widgets for this page.
	
	// These are the set of pop-up dialog boxes that are used to enable the user to change the
	// the values of the various account detail items.
	private static TextInputDialog dialogUpdateFirstName;
	private static TextInputDialog dialogUpdateMiddleName;
	private static TextInputDialog dialogUpdateLastName;
	private static TextInputDialog dialogUpdatePreferredFirstName;
	private static TextInputDialog dialogUpdateEmailAddresss;
	
	
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewUserUpdate theView;	// Used to determine if instantiation of the class
											// is needed

	// This enables access to the application's database
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	private static Stage theStage;				// The Stage that JavaFX has established for us	
	private static Pane theRootPane;			// The Pane that holds all the GUI widgets
	private static User theUser;				// The current user of the application

	public static Scene theUserUpdateScene = null;	// The Scene each invocation populates

	private static Optional<String> result;		// The result from a pop-up dialog

	/*-********************************************************************************************

	Constructors
	
	 */


	/**********
	 * <p> Method: displayUserUpdate(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the UserUpdate page to be displayed.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state.  It then sets the Scene onto the stage, and makes it visible
	 * to the user.
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User whose roles will be updated
	 *
	 */
	public static void displayUserUpdate(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theUser = user;
		theStage = ps;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewUserUpdate();
		
		// Set the widget values that change from use of page to another use of the page.
		String s = "";
		
		// Set the dynamic aspects of the window based on the user logged in and the current state
		// of the various account elements.
		s = theUser.getUserName();
		System.out.println("*** Fetching account data for user: " + s);
    	if (s == null || s.length() < 1)label_CurrentUsername.setText("<none>");
    	else label_CurrentUsername.setText(s);
		
		s = theUser.getPassword();
    	if (s == null || s.length() < 1)label_CurrentPassword.setText("<none>");
    	else label_CurrentPassword.setText(s);
    	
		s = theUser.getFirstName();
    	if (s == null || s.length() < 1)label_CurrentFirstName.setText("<none>");
    	else label_CurrentFirstName.setText(s);
       
        s = theUser.getMiddleName();
    	if (s == null || s.length() < 1)label_CurrentMiddleName.setText("<none>");
    	else label_CurrentMiddleName.setText(s);
        
        s = theUser.getLastName();
    	if (s == null || s.length() < 1)label_CurrentLastName.setText("<none>");
    	else label_CurrentLastName.setText(s);
        
		s = theUser.getPreferredFirstName();
    	if (s == null || s.length() < 1)label_CurrentPreferredFirstName.setText("<none>");
    	else label_CurrentPreferredFirstName.setText(s);
        
		s = theUser.getEmailAddress();
    	if (s == null || s.length() < 1)label_CurrentEmailAddress.setText("<none>");
    	else label_CurrentEmailAddress.setText(s);

		// Set the title for the window, display the page, and wait for the Admin to do something
    	theStage.setTitle("CSE 360 Foundation Code: Update User Account Details");
        theStage.setScene(theUserUpdateScene);
		theStage.show();
	}

	
	/**********
	 * <p> Method: ViewUserUpdate() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object.</p>
	 * 
	 * This is a singleton and is only performed once.  Subsequent uses fill in the changeable
	 * fields using the displayUserUpdate method.</p>
	 * 
	 */
	
	private ViewUserUpdate() {

		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theUserUpdateScene = new Scene(theRootPane, width, height);

		// Initialize the pop-up dialogs to an empty text filed.
		dialogUpdateFirstName = new TextInputDialog("");
		dialogUpdateMiddleName = new TextInputDialog("");
		dialogUpdateLastName = new TextInputDialog("");
		dialogUpdatePreferredFirstName = new TextInputDialog("");
		dialogUpdateEmailAddresss = new TextInputDialog("");

		// Establish the label for each of the dialogs.
		dialogUpdateFirstName.setTitle("Update First Name");
		dialogUpdateFirstName.setHeaderText("Update your First Name");
		
		dialogUpdateMiddleName.setTitle("Update Middle Name");
		dialogUpdateMiddleName.setHeaderText("Update your Middle Name");
		
		dialogUpdateLastName.setTitle("Update Last Name");
		dialogUpdateLastName.setHeaderText("Update your Last Name");
		
		dialogUpdatePreferredFirstName.setTitle("Update Preferred First Name");
		dialogUpdatePreferredFirstName.setHeaderText("Update your Preferred First Name");
		
		dialogUpdateEmailAddresss.setTitle("Update Email Address");
		dialogUpdateEmailAddresss.setHeaderText("Update your Email Address");
		
		
		theRootPane.getStyleClass().add("root-pane");
		theUserUpdateScene.getStylesheets().add(
		    getClass().getResource("userUpdate.css").toExternalForm()
		);

		// Titles
		label_ApplicationTitle.getStyleClass().add("title-label");
		label_Purpose.getStyleClass().add("subtitle-label");

		// Static labels
		Label[] staticLabels = {
		    label_Username, label_Password, label_FirstName,
		    label_MiddleName, label_LastName,
		    label_PreferredFirstName, label_EmailAddress
		};
		for (Label l : staticLabels) {
		    l.getStyleClass().add("static-label");
		}

		// Dynamic labels
		Label[] dynamicLabels = {
		    label_CurrentUsername, label_CurrentPassword,
		    label_CurrentFirstName, label_CurrentMiddleName,
		    label_CurrentLastName, label_CurrentPreferredFirstName,
		    label_CurrentEmailAddress
		};
		for (Label l : dynamicLabels) {
		    l.getStyleClass().add("dynamic-label");
		}

		// Buttons
		Button[] updateButtons = {
		    button_UpdateUsername, button_UpdatePassword,
		    button_UpdateFirstName, button_UpdateMiddleName,
		    button_UpdateLastName, button_UpdatePreferredFirstName,
		    button_UpdateEmailAddress
		};
		for (Button b : updateButtons) {
		    b.getStyleClass().add("btn-green");
		}

		button_ProceedToUserHomePage.getStyleClass().add("btn-yellow");

		

		// Label theScene with the name of the startup screen, centered at the top of the pane
		setupLabelUI(label_ApplicationTitle, "Times New Roman", 28, width, Pos.CENTER, 0, 5);

        // Label to display the welcome message for the first theUser
        setupLabelUI(label_Purpose, "Times New Roman", 20, width, Pos.CENTER, 0, 50);
        
        // Display the titles, values, and update buttons for the various admin account attributes.
        // If the attributes is null or empty, display "<none>".
        
        // Username
        setupLabelUI(label_Username, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 100);
        setupLabelUI(label_CurrentUsername, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 100);
        setupButtonUI(button_UpdateUsername, "Dialog", 18, 275, Pos.CENTER, 500, 93);
       
        // password
        setupLabelUI(label_Password, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 150);
        setupLabelUI(label_CurrentPassword, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 150);
        setupButtonUI(button_UpdatePassword, "Dialog", 18, 275, Pos.CENTER, 500, 143);
        
        button_UpdatePassword.setOnAction((event) -> {
            // create dialog if needed
            if (dialogUpdatePassword == null) {
                dialogUpdatePassword = new TextInputDialog("");
                dialogUpdatePassword.setTitle("Update Password");
                dialogUpdatePassword.setHeaderText("Enter your new password");
                dialogUpdatePassword.setContentText("Password:");
            } else {
                dialogUpdatePassword.getEditor().setText("");
            }

            result = dialogUpdatePassword.showAndWait();
            result.ifPresent(newPass -> {
                // run password validator
                String evalResult = PasswordEvaluationTestingAutomation.evaluatePassword(newPass);

                // console output to see what the evaluator returned
                System.out.println("Password evaluation result: '" + evalResult + "'");

                // evaluator returns empty string when password is valid
                if (evalResult.isEmpty()) {
                    try {
                        // make changes to database
                        String query = "UPDATE userDB SET password = ? WHERE username = ?";
                        java.sql.PreparedStatement stmt = theDatabase.connection.prepareStatement(query);
                        stmt.setString(1, newPass);
                        stmt.setString(2, theUser.getUserName());
                        stmt.executeUpdate();
                        stmt.close();

                        // update memory object and UI
                        theUser.setPassword(newPass);
                        label_CurrentPassword.setText(newPass);

                        javafx.scene.control.Alert info = new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.INFORMATION);
                        info.setTitle("Password Updated");
                        info.setHeaderText(null);
                        info.setContentText("Password updated successfully!");
                        info.showAndWait();

                    } catch (Exception e) {
                        e.printStackTrace();
                        javafx.scene.control.Alert err = new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.ERROR);
                        err.setTitle("Database Error");
                        err.setHeaderText("Could not update password");
                        err.setContentText(e.getMessage());
                        err.showAndWait();
                    }
                } else {
                    // show the error message produced by the evaluator
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR);
                    alert.setTitle("Invalid Password");
                    alert.setHeaderText("Password does not meet requirements");
                    alert.setContentText(evalResult);
                    alert.showAndWait();
                }
            });
        });
        
        
        
        
        

        
        
        // First Name
        setupLabelUI(label_FirstName, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 200);
        setupLabelUI(label_CurrentFirstName, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 200);
        setupButtonUI(button_UpdateFirstName, "Dialog", 18, 275, Pos.CENTER, 500, 193);
        button_UpdateFirstName.setOnAction((event) -> {
           	result = dialogUpdateFirstName.showAndWait();
           	result.ifPresent(input -> {
           		String candidate = input.trim();
           		if (!isValidName(candidate)) {
           			showNameError("First Name");
           			return;
           		}
           		theDatabase.updateFirstName(theUser.getUserName(), candidate);
           		theDatabase.getUserAccountDetails(theUser.getUserName());
           		String newName = theDatabase.getCurrentFirstName();
           		theUser.setFirstName(newName);
           		if (newName == null || newName.length() < 1) label_CurrentFirstName.setText("<none>");
           		else label_CurrentFirstName.setText(newName);
           	});
           });

     // Middle Name
        setupLabelUI(label_MiddleName, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 250);
        setupLabelUI(label_CurrentMiddleName, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 250);
        setupButtonUI(button_UpdateMiddleName, "Dialog", 18, 275, Pos.CENTER, 500, 243);
        button_UpdateMiddleName.setOnAction((event) -> {
        	result = dialogUpdateMiddleName.showAndWait();
        	result.ifPresent(input -> {
        		String candidate = input.trim();
        		if (!isValidName(candidate)) {
        			showNameError("Middle Name");
        			return;
        		}
        		theDatabase.updateMiddleName(theUser.getUserName(), candidate);
        		theDatabase.getUserAccountDetails(theUser.getUserName());
        		String newName = theDatabase.getCurrentMiddleName();
        		theUser.setMiddleName(newName);
        		if (newName == null || newName.length() < 1) label_CurrentMiddleName.setText("<none>");
        		else label_CurrentMiddleName.setText(newName);
        	});
        });

        // Last Name
        setupLabelUI(label_LastName, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 300);
        setupLabelUI(label_CurrentLastName, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 300);
        setupButtonUI(button_UpdateLastName, "Dialog", 18, 275, Pos.CENTER, 500, 293);
        button_UpdateLastName.setOnAction((event) -> {
           	result = dialogUpdateLastName.showAndWait();
           	result.ifPresent(input -> {
           		String candidate = input.trim();
           		if (!isValidName(candidate)) {
           			showNameError("Last Name");
           			return;
           		}
           		theDatabase.updateLastName(theUser.getUserName(), candidate);
           		theDatabase.getUserAccountDetails(theUser.getUserName());
           		String newName = theDatabase.getCurrentLastName();
           		theUser.setLastName(newName);
           		if (newName == null || newName.length() < 1) label_CurrentLastName.setText("<none>");
           		else label_CurrentLastName.setText(newName);
           	});
           });

        
        // Preferred First Name
        setupLabelUI(label_PreferredFirstName, "Arial", 18, 190, Pos.BASELINE_RIGHT, 
        		5, 350);
        setupLabelUI(label_CurrentPreferredFirstName, "Arial", 18, 260, Pos.BASELINE_LEFT, 
        		200, 350);
        setupButtonUI(button_UpdatePreferredFirstName, "Dialog", 18, 275, Pos.CENTER, 500, 343);
        button_UpdatePreferredFirstName.setOnAction((event) -> {
           	result = dialogUpdatePreferredFirstName.showAndWait();
           	result.ifPresent(input -> {
           		String candidate = input.trim();
           		if (!isValidName(candidate)) {
           			showNameError("Preferred First Name");
           			return;
           		}
           		theDatabase.updatePreferredFirstName(theUser.getUserName(), candidate);
           		theDatabase.getUserAccountDetails(theUser.getUserName());
           		String newName = theDatabase.getCurrentPreferredFirstName();
           		theUser.setPreferredFirstName(newName);
           		if (newName == null || newName.length() < 1) label_CurrentPreferredFirstName.setText("<none>");
           		else label_CurrentPreferredFirstName.setText(newName);
           	});
           });

        
        // Email Address
        setupLabelUI(label_EmailAddress, "Arial", 18, 190, Pos.BASELINE_RIGHT, 5, 400);
        setupLabelUI(label_CurrentEmailAddress, "Arial", 18, 260, Pos.BASELINE_LEFT, 200, 400);
        setupButtonUI(button_UpdateEmailAddress, "Dialog", 18, 275, Pos.CENTER, 500, 393);
        button_UpdateEmailAddress.setOnAction((event) -> {
           	result = dialogUpdateEmailAddresss.showAndWait();
           	result.ifPresent(input -> {
           		String candidate = input.trim();
                   if(!isValidEmail(candidate)) {
                   	showError(
                       		"Please enter a valid email address.\n\n" +
           						    "Rules:\n" +
           						    "• Local part: letters, digits, ., _, %, +, -\n" +
           						    "- Cannot start/end with '.' and cannot contain '..'\n" +
           						    "- Cannot be just numbers\n" +
           						    "• Domain: letters, digits, hyphens (no leading trailing '-')\n" +
           						    "- Must have a dot \n" +
           						    "- TLD must be only letters (at least 2 letters and no hyphens)"
           			);
                       return;
                   }
                   theDatabase.updateEmailAddress(theUser.getUserName(), candidate);
                   theDatabase.getUserAccountDetails(theUser.getUserName());
                  
                   String newEmail = theDatabase.getCurrentEmailAddress();
                   theUser.setEmailAddress(newEmail);
                   if(newEmail == null || newEmail.length() < 1) label_CurrentEmailAddress.setText("<none>");
                   else label_CurrentEmailAddress.setText(newEmail);
               });
           });

        
        // Set up the button to proceed to this user's home page
        setupButtonUI(button_ProceedToUserHomePage, "Dialog", 18, 300, 
        		Pos.CENTER, width/2-150, 500);
        button_ProceedToUserHomePage.setOnAction((event) -> 
        	{ControllerUserUpdate.goToUserHomePage(theStage, theUser);});
    	
        // Populate the Pane's list of children widgets
        theRootPane.getChildren().addAll(
        		label_ApplicationTitle, label_Purpose, label_Username,
        		label_CurrentUsername, 
        		label_Password, label_CurrentPassword, 
        		button_UpdatePassword, 
        		label_FirstName, label_CurrentFirstName, button_UpdateFirstName,
        		label_MiddleName, label_CurrentMiddleName, button_UpdateMiddleName,
        		label_LastName, label_CurrentLastName, button_UpdateLastName,
        		label_PreferredFirstName, label_CurrentPreferredFirstName,
        		button_UpdatePreferredFirstName, button_UpdateEmailAddress,
        		label_EmailAddress, label_CurrentEmailAddress, 
        		button_ProceedToUserHomePage);
	}
	
	
	/*-********************************************************************************************

	Helper methods to reduce code length

	 */
	
	/**********
	 * Private local method to initialize the standard fields for a label
	 * 
	 * @param l		The Label object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}
	
	
	/**********
	 * Private local method to initialize the standard fields for a button
	 * 
	 * @param b		The Button object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}
	
	// Name validation
	
		/* Rules:
		 Must start with a letter
		 Can include letters, spaces, apostrophe (') or hyphen (-)
		 Max length 50
		 */
		private static  final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z\\s'-]{0,49}$");
		
		// Check if name is valid
		private static boolean isValidName(String name) {
			if (name == null) return false;
			name = name.trim();
			return NAME_PATTERN.matcher(name).matches();
		}
		
		// Error popup for invalid name
		private static void showNameError(String field) {
			Alert alert = new Alert(AlertType.ERROR);
			alert.setTitle("Invalid " + field);
			alert.setHeaderText(field + " is not valid");
			alert.setContentText(
					field + " must:\n" +
							"• Start with a letter\n" +
							"• Can only contain letters, spaces, - or '\n" +
							"• Be 50 characters or fewer"
			);
			alert.showAndWait();
		}
		
		// Email validation
		
		/* Rules for the local part (the part before the @)
		 Cannot start or end with dot (.)
		 No consecutive dots ".."
		 Only letters, numbers, ., _, %, +, -
		 Length 1 – 64
		 Can't be only numbers, e.g. 123@...  */
		private static final Pattern LOCAL_PART_PATTERN = Pattern.compile(
		        "^(?![.])(?!.*[.]{2})(?!\\d+$)[A-Za-z0-9._%+-]{1,64}(?<![.])$"
				);
		
		
		/* Rules for the domain (the part after the @)
		 There must be letters, numbers, or hyphens between dots
		 Cannot start or end with a hyphen
		 TLD can have only letters
		 Max length 63
		 */
		private static final Pattern DOMAIN_LABEL_PATTERN = Pattern.compile(
		        "^(?!-)[A-Za-z0-9-]{1,63}(?<!-)$"
		);
		// Check if email is valid
		private static boolean isValidEmail(String email) {
			if(email == null) return false;
			email = email.trim();
			
			if(email.length() < 3 || email.length() > 254) return false;
			
			// Should have one @, split into two parts
			String[] parts = email.split("@", -1);
			if(parts.length != 2) return false;
			
			String local = parts[0];
			String domain = parts[1];
			
			// Local part check
			if (!LOCAL_PART_PATTERN.matcher(local).matches()) return false;
			
			// At least one dot in domain
			String[] labels = domain.split("\\.");
			if(labels.length < 2) return false;
			
			for(String label : labels) {
				if(!DOMAIN_LABEL_PATTERN.matcher(label).matches()) return false;
			}
			
			// Last part (com/edu) must be letters only
			String tld = labels[labels.length - 1];
			if (!tld.matches("^[A-Za-z]{2,}$")) return false;
			
			return true;
		}
		
		// Error popup for invalid email
		private static void showError(String message) {
			Alert alert = new Alert(AlertType.ERROR);
			alert.setTitle("Invalid Email");
			alert.setHeaderText("Email address is not  valid");
			alert.setContentText(message);
			alert.showAndWait();
		}


}
