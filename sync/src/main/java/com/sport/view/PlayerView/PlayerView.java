package com.sport.view.PlayerView;
/* 

import com.sport.view.Homepage.Navbar; 
import com.sport.view.Homepage.Footer; 
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane; 
import javafx.scene.layout.VBox; 
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import com.sport.view.Homepage.Homepage;
public class PlayerView implements Runnable { @Override
public void run() {
VBox center = new VBox(); center.setAlignment(Pos.CENTER); center.setPadding(new Insets(50)); Label label = new Label("Player View"); label.setFont(Font.font("Arial", 30)); center.getChildren().add(label);
BorderPane root = new BorderPane(); root.setTop(Navbar.getNavbar()); root.setCenter(center); root.setBottom(Footer.getFooter());

Scene scene = new Scene(root, 1280, 800);
Homepage.mystage.setScene(scene); }
}
*/

/*import com.sport.view.Homepage.Homepage;
import com.sport.controller.PlayerController.PlayerController;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

public class PlayerView {

    private final PlayerController controller = new PlayerController();
    private final ListView<String> venueList = new ListView<>();

    public void show() {
        Label title = new Label("Player Dashboard");
        Button explore = new Button("Explore Venues");
        Button bookings = new Button("My Bookings");
        Button coaches = new Button("Find Coaches");
        Button back = new Button("Back");

        explore.setOnAction(e -> loadVenues());
        bookings.setOnAction(e -> new BookingView().show());
        coaches.setOnAction(e -> new CoachBookingView().show());
        back.setOnAction(e -> Homepage.show());

        VBox root = new VBox(10, title, explore, bookings, coaches, venueList, back);
        Homepage.setScene(new Scene(root, 900, 600));
    }

    private void loadVenues() {
        venueList.getItems().setAll(controller.getVenueNames());
    }
}
*/



/*import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.CENTER);

        Label title = new Label("Player View");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label desc = new Label("Manage player activities, bookings, and preferences.");
        desc.setFont(Font.font("System", 16));
        desc.setStyle("-fx-text-fill: #555555;");

        content.getChildren().addAll(title, desc);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }
}*/

public class PlayerView implements Runnable {
    @Override
    public void run() {
        new PlayerLoginView().run();
    }
}