package guiCrud;

import applicationMain.FoundationsMain;
import database.Database;
import entityClasses.Post;
import entityClasses.User;
import guiStaff.ViewStaffHome;
import guiStudent.ViewStudentHome;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.geometry.Insets;


/**
 * ViewCrud 
 * This class defines the GUI for Post (CRUD) management system
 * It allows users, Staffs or students, to Create, Read, Update, and Delete posts.
 * It also allows them to search and reply to posts
 * To reply or view replies, double click a post
 * It also has the basic functionalities to navigate back, loout or quit the application. 
 */
public class ViewCrud {

	/*-********************************************************************************************
	Attributes
	
	*/
	
	// These are the application values required by the user interface
	private static double width = FoundationsMain.WINDOW_WIDTH;
    private static double height = FoundationsMain.WINDOW_HEIGHT;

    private static Pane theRootPane;
    private static Scene theScene;

    // UI Elements
    private static Label label_PageTitle = new Label();
    private static Label label_UserDetails = new Label();

    private static Button button_Back = new Button("Back");
    private static Button button_Logout = new Button("Logout");
    private static Button button_Quit = new Button("Quit");

    private static ListView<Post> postListView = new ListView<>();
    private static TextField titleField = new TextField();
    private static TextArea contentArea = new TextArea();
    
    // Search UI
    private static TextField searchField = new TextField();
    private static Button clearSearchBtn = new Button("Clear");

    private static ViewCrud theView = null;
    private static Database theDatabase = FoundationsMain.database;
    static Stage theStage;
    private static User theUser;

    /**
     * Displays the CRUD page for the current logged in user
     * @param ps	Stage used to display 
     * @param user	The currently logged-in user
     */
    public static void displayCrud(Stage ps, User user) {
        theStage = ps;
        theUser = user;

        if (theView == null) theView = new ViewCrud();

        // Set user information and title
        label_UserDetails.setText("User: " + theUser.getUserName());
        theStage.setTitle("CSE 360 Foundations: Manage Posts");
        theStage.setScene(theScene);
        theStage.show();

        refreshPostList(ControllerCrud.getPosts());
    }

    /**
     * Constructor initialized and lays out all UI components.
     */
    private ViewCrud() {
        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);
        theScene.getStylesheets().add(getClass().getResource("Crud.css").toExternalForm());
        theRootPane.getStyleClass().add("root-pane");

        //Page Tutle and user info lables
        label_PageTitle.setText("Post Management");
        setupLabelUI(label_PageTitle, "Times New Roman", 28, width, Pos.CENTER, 0, 5);

        label_UserDetails.setText("User: (not set)");
        setupLabelUI(label_UserDetails, "Arial", 18, width, Pos.BASELINE_LEFT, 20, 55);
        
        // Search UI
        final double LEFT_X = 20;
        final double RIGHT_X = 400;
        final double SEARCH_Y = 80;
        
        Label searchLabel = new Label("Search:");
        searchLabel.setFont(Font.font("Arial", 14));
        searchLabel.setLayoutX(LEFT_X);
        searchLabel.setLayoutY(SEARCH_Y + 5);
        
        searchField.setPromptText("Search posts & replies...");
        searchField.setPrefWidth(260);
        searchField.setLayoutX(LEFT_X + 65);
        searchField.setLayoutY(SEARCH_Y);
        
        clearSearchBtn.getStyleClass().add("update-btn");
        clearSearchBtn.setAlignment(Pos.CENTER);
        clearSearchBtn.setPadding(new Insets(0, 12, 0, 12));
        clearSearchBtn.setStyle("-fx-background-insets: 0;");
        
        Platform.runLater(() -> {
        	var textNode = clearSearchBtn.lookup(".text");
        	if (textNode != null) {
        		textNode.setTranslateY(-1);
        	}
        });

        clearSearchBtn.prefHeightProperty().bind(searchField.heightProperty());
        clearSearchBtn.minHeightProperty().bind(searchField.heightProperty());
        clearSearchBtn.maxHeightProperty().bind(searchField.heightProperty());

        clearSearchBtn.layoutYProperty().bind(searchField.layoutYProperty());
        clearSearchBtn.layoutXProperty().bind(
            searchField.layoutXProperty()
                .add(searchField.widthProperty())
                .add(8) 
        );
   
        // Live filter which searches posts and replies
        searchField.textProperty().addListener((obs, oldText, newText) -> {
        	refreshPostList(ControllerCrud.searchPosts(newText));
        });
        
        // Clear field next to Search box 
        clearSearchBtn.setOnAction(e -> {
        	searchField.clear();
        	refreshPostList(ControllerCrud.getPosts());
        });

        // Buttons and post list
        button_Back.getStyleClass().add("update-btn");
        button_Logout.getStyleClass().add("logout-btn");
        button_Quit.getStyleClass().add("quit-btn");

        setupButtonUI(button_Back, "Dialog", 16, 180, Pos.CENTER, 20, 540);
        setupButtonUI(button_Logout, "Dialog", 16, 180, Pos.CENTER, 220, 540);
        setupButtonUI(button_Quit, "Dialog", 16, 180, Pos.CENTER, 420, 540);

        // Displays the post list
        Label postsLabel = new Label("Posts:");
        postsLabel.setFont(Font.font("Arial", 14));
        postsLabel.setLayoutX(20);
        postsLabel.setLayoutY(120);
        
        postListView.setLayoutX(20);
        postListView.setLayoutY(145);
        postListView.setPrefSize(360, 360);

        // Section to add inputs for title and content
        Label subjectLabel = new Label("Subject:");
        subjectLabel.setFont(Font.font("Arial", 14));
        subjectLabel.setLayoutX(RIGHT_X);
        subjectLabel.setLayoutY(115);
        
        titleField.setLayoutX(RIGHT_X);
        titleField.setLayoutY(140);
        titleField.setPrefWidth(360);
        
        Label contentLabel = new Label("Content:");
        contentLabel.setFont(Font.font("Arial", 14));
        contentLabel.setLayoutX(RIGHT_X);
        contentLabel.setLayoutY(170);
        
        contentArea.setLayoutX(RIGHT_X);
        contentArea.setLayoutY(195);
        contentArea.setPrefSize(360, 270);

        // Create, Update, Delete Buttons 
        Button addBtn = new Button("Add Post");
        addBtn.getStyleClass().add("add-btn");
        setupButtonUI(addBtn, "Dialog", 14, 50, Pos.CENTER, 400, 475);

        Button updateBtn = new Button("Update Post");
        updateBtn.getStyleClass().add("update-btn");
        setupButtonUI(updateBtn, "Dialog", 14, 50, Pos.CENTER, 515, 475);

        Button deleteBtn = new Button("Delete Post");
        deleteBtn.getStyleClass().add("delete-btn");
        setupButtonUI(deleteBtn, "Dialog", 14, 50, Pos.CENTER, 650, 475);

        // Handles the CRUD functions for users to see
        // Add a new posts
        addBtn.setOnAction(e -> {
            if (!titleField.getText().isEmpty() && !contentArea.getText().isEmpty()) {
                ControllerCrud.addPost(titleField.getText(), contentArea.getText(), theUser.getUserName());
                refreshPostList(ControllerCrud.getPosts());
                titleField.clear();
                contentArea.clear();
            } else {
                showAlert("Missing Info", "Please fill in both title and content.");
            }
        });

        // Only owner of the post can UPDATE a post's title or its content 
        updateBtn.setOnAction(e -> {
            Post selected = postListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getauthor_username().equals(theUser.getUserName())) {
                ControllerCrud.updatePost(selected, titleField.getText(), contentArea.getText());
                refreshPostList(ControllerCrud.getPosts());
                postListView.refresh();
            } else {
                showAlert("Permission Denied", "You can only update your own posts!");
            }
        });
        
        // Delete post with confirmation window pop up
        deleteBtn.setOnAction(e -> {
        	Post selectedPost = postListView.getSelectionModel().getSelectedItem();
        	if (selectedPost == null) {
        		Alert noSelection = new Alert(Alert.AlertType.WARNING);
        		noSelection.setTitle("No Post Selected");
        		noSelection.setHeaderText(null);
        		noSelection.setContentText("Please select a post to delete");
        		noSelection.showAndWait();
        		return;
        	}
        	
        	// If not author, show permission denied
        	if (!selectedPost.getauthor_username().equals(theUser.getUserName())) {
        		Alert denied = new Alert(Alert.AlertType.WARNING);
        		denied.setTitle("Permission Denied");
        		denied.setHeaderText(null);
        		denied.setContentText("You can only delete your own posts!");
        		denied.showAndWait();
        		return;
        	}
        	
        	// If author, show confirmation window pop up to delete
        	Alert confirmDelete = new Alert(Alert.AlertType.CONFIRMATION);
        	confirmDelete.setTitle("Confirm Delete");
        	confirmDelete.setHeaderText("Delete Post");
        	confirmDelete.setContentText("Are you sure you want to delete this post?");
        	
        	ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        	ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        	confirmDelete.getButtonTypes().setAll(yesButton, noButton);
        	
        	confirmDelete.showAndWait().ifPresent(response -> {
        		if (response == yesButton) {
        			boolean deleted = ControllerCrud.deletePostIfOwner(selectedPost, theUser.getUserName());
        			if (deleted) {
        				refreshPostList(ControllerCrud.getPosts());
        			}
        		}
        	});
        });

        // Open Reply page if double clicked on a post in display list
        postListView.setOnMouseClicked(e -> {
            Post selected = postListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                titleField.setText(selected.getTitle());
                contentArea.setText(selected.getContent());

                if (e.getClickCount() == 2) { // double-click to open reply view
                    openPostDetail(selected);
                }
            }
        });

        // Display each posts Titles with their author's username 
        postListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Post p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) setText(null);
                else setText(p.getTitle() + " (by " + p.getauthor_username() + ")");
            }
        });

        // Back navigation button
        button_Back.setOnAction(event -> {
            try {
                if (theUser.getAdminRole()) {
                    ViewStaffHome.displayStaffHome(theStage, theUser);
                } else {
                    ViewStudentHome.displayStudentHome(theStage, theUser);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Error navigating back to home.", null);
            }
        });

        button_Logout.setOnAction(e -> ControllerCrud.performLogout());
        button_Quit.setOnAction(e -> ControllerCrud.performQuit());
        
        // Now add everything ot the root pane
        theRootPane.getChildren().addAll(
                label_PageTitle, label_UserDetails,
                searchLabel, searchField, clearSearchBtn,
                postsLabel, postListView, 
                subjectLabel, contentLabel,
                titleField, contentArea,
                addBtn, updateBtn, deleteBtn,
                button_Back, button_Logout, button_Quit
        );
    }
    
    /**
     * Opens the detailed post view for replies
     * @param post User can view, add or delete replies
     */
    private static void openPostDetail(Post post) {
    	VBox root = new VBox(10);
    	root.setStyle("-fx-padding: 20;");
    	
    	Label titleLabel = new Label("Title: " + post.getTitle());
    	titleLabel.setFont(Font.font("Arial", 20));
    	
    	Label contentLabel = new Label("Content: " + post.getContent());
    	contentLabel.setWrapText(true);
    	
    	// Display title for unread replies
    	Label unreadLabel = new Label("Unread Replies: " + post.countUnreadReplies());
    	unreadLabel.setFont(Font.font("Arial", 14));
    	unreadLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2E86C1;");
    	
    	Button markReadButton = new Button("Mark all as read");
    	markReadButton.setOnAction(e -> {
    	    post.markAllRepliesAsRead();
    	    unreadLabel.setText("Unread Replies: " + post.countUnreadReplies());
    	});
    	
    	// List of replies
    	ListView<Reply> replyList = new ListView<>();
    	replyList.setPrefHeight(260);
    	
    	// once clicked on reply, the unread count goes down 
    	replyList.setOnMouseClicked(e -> {
    	    Reply selectedReply = replyList.getSelectionModel().getSelectedItem();
    	    if (selectedReply != null && !selectedReply.isRead()) {
    	        selectedReply.markAsRead();
    	        unreadLabel.setText("Unread Replies: " + post.countUnreadReplies());
    	    }
    	});
    	
    	replyList.setCellFactory(lv -> new ListCell<>() {
    		@Override
    		protected void updateItem(Reply r, boolean empty) {
    			super.updateItem(r, empty);
    			if (empty || r == null) {
    				setText(null);
    			} else {
    				setText(r.getAuthor() + ": " + r.getContent());
    			}
    		}
    	});
    	
    	// load replies
    	showReplies(post, replyList);
    	
    	
    	
    	
    	
    	// Input area for reply
    	TextArea replyArea = new TextArea();
    	replyArea.setPromptText("Write your reply here...");
    	replyArea.setPrefRowCount(3);
    	
    	Button replyBtn = new Button("Add Reply");
    	replyBtn.getStyleClass().add("add-btn");
    	
    	Button deleteReplyBtn = new Button("Delete Selected Reply");
    	deleteReplyBtn.getStyleClass().add("delete-btn");
    	
    	Button backBtn = new Button("Back");
    	backBtn.getStyleClass().add("update-btn");
    	
    	// add reply
    	replyBtn.setOnAction(e -> {
    		String txt = replyArea.getText();
    		if (txt == null || txt.trim().isEmpty()) {
    			Alert a = new Alert(Alert.AlertType.WARNING);
    			a.setTitle("Empty Reply");
    			a.setHeaderText(null);
    			a.setContentText("Please enter some text for your reply.");
    			a.showAndWait();
    			return;
    		}
    		ControllerCrud.addReply(post,  theUser.getUserName(), txt.trim());
    		replyArea.clear();
    		showReplies(post, replyList);
    	});
    	
    	// based on the ownership and selection enable or disable delete button
    	replyList.getSelectionModel().selectedItemProperty().addListener((obs, oldR, newR) -> {
    		boolean canDelete = (newR != null) && theUser.getUserName().equals(newR.getAuthor());
    		deleteReplyBtn.setDisable(!canDelete);
    	});
    	
    	deleteReplyBtn.setDisable(true);
    	
    	// A post's author can only delete selected reply
    	deleteReplyBtn.setOnAction(e -> {
    		Reply selected = replyList.getSelectionModel().getSelectedItem();
    		if (selected == null) {
    			Alert noSelect = new Alert(Alert.AlertType.WARNING);
    			noSelect.setTitle("No Reply Selected");
    			noSelect.setHeaderText(null);
    			noSelect.setContentText("Please select a reply to delete.");
    			noSelect.showAndWait();
    			return;
    		}
    		
    		if (!theUser.getUserName().equals(selected.getAuthor())) {
    			Alert denied = new Alert(Alert.AlertType.WARNING);
    			denied.setTitle("Permission Denied");
    			denied.setHeaderText(null);
    			denied.setContentText("You can only delete your own replies!");
    			denied.showAndWait();
    			return;
    		}
    		
    		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    		confirm.setTitle("Confirm Delete");
    		confirm.setHeaderText("Delete Reply");
    		confirm.setContentText("Are you sure you want to delete this reply?");
    		ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
    		ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);
    		confirm.getButtonTypes().setAll(yes, no);
    		
    		confirm.showAndWait().ifPresent(resp -> {
    			if (resp == yes) {
    				boolean ok = ControllerCrud.deleteReplyIfOwner(post, selected, theUser.getUserName());
    				if (ok) {
    					showReplies(post, replyList);
    				}
    			}
    		});
    	});
    	
    	backBtn.setOnAction(e -> displayCrud(theStage, theUser));
    	
    	root.getChildren().addAll(
    			titleLabel, contentLabel, unreadLabel, markReadButton,
    			new Label("Replies:"), replyList,
    			deleteReplyBtn,
    			new Label("Add Reply:"), replyArea,
    			replyBtn, backBtn
    	);
    	
    	Scene replyScene = new Scene(root, width, height);
    	replyScene.getStylesheets().add(ViewCrud.class.getResource("Crud.css").toExternalForm());
    	theStage.setScene(replyScene);
    }



    // Utility helper methods
    
    /**
     * Refreshes post list display
     * @param posts The observable list of Post list display
     */
    private static void refreshPostList(ObservableList<Post> posts) {
        postListView.setItems(posts);
    }

    /**
     * Reloads replies for a post into ListView
     * @param post 		The Post object whose replies should be shown
     * @param replyList Displays the list of replies for a post
     */
    private static void showReplies(Post post, ListView<Reply> replyList) {
        replyList.getItems().setAll(post.getReplies());
        }

	/**********
	 * Private local method to initialize the standard fields for a label.
	 * 
	 * @param l		The Label object to be initialized
	 * @param ff	The font family to be used
	 * @param f		The size of the font to be used
	 * @param w		The minimum width of the Label
	 * @param p		The alignment (e.g., left, centered, or right)
	 * @param x		The X-axis layout position
	 * @param y		The Y-axis layout position
	 */
    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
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
    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }


	/**********
	 * Private local method to display a standard information alert dialog.
	 * 
	 * @param title	The title of the alert window
	 * @param msg	The message text to be displayed in the alert
	 */
    private static void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}