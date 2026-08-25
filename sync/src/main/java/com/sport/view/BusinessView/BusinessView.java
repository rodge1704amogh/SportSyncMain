package com.sport.view.BusinessView;

/*import com.sport.view.Homepage.Navbar; 
import com.sport.view.Homepage.Footer; 
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane; 
import javafx.scene.layout.VBox; 
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import com.sport.view.Homepage.Homepage;
public class BusinessView implements Runnable { @Override
public void run() {
VBox center = new VBox(); center.setAlignment(Pos.CENTER); center.setPadding(new Insets(50));
Label label = new Label("Business View"); label.setFont(Font.font("Arial", 30)); center.getChildren().add(label);
BorderPane root = new BorderPane(); root.setTop(Navbar.getNavbar()); root.setCenter(center); root.setBottom(Footer.getFooter());
Scene scene = new Scene(root, 1280, 800);
Homepage.mystage.setScene(scene); }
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

public class BusinessView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.CENTER);

        Label title = new Label("Business View");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label desc = new Label("Manage business venues, courts, pricing, and slots.");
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


public class BusinessView implements Runnable {
    @Override
    public void run() {
        new PartnerLoginView().run();
    }
}