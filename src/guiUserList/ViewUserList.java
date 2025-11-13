package guiUserList;  

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import guiAdminHome.ViewAdminHome;

import java.util.List;

public class ViewUserList {
    public static void show(Stage stage, List<String> users) {
    	//Create label 
        Label title = new Label("Registered Users");
        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(users);
        title.getStyleClass().add("title-label");
 
        //Create return button
        Button backBtn = new Button("Return");
        backBtn.getStyleClass().add("back-btn");	//adding css external file
        backBtn.setOnAction(e -> ViewAdminHome.displayAdminHome(stage, ViewAdminHome.theUser));; // back to AdminHome
       
        VBox layout = new VBox(15, title, listView, backBtn);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 800, 600); // bigger window size
        stage.setScene(scene);
        stage.setTitle("User List");
        
        scene.getStylesheets().add(
                ViewUserList.class.getResource("userlist.css").toExternalForm()
            );
    }
}
