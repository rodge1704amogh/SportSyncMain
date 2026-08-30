package com.sport.view.Homepage;

/*import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

 Holds the single Stage and is the only place that swaps scenes. 
public class Homepage {

    private static Stage stage;

    public static void setStage(Stage s) {
        stage = s;
        stage.setTitle("SportSync");
    }

    public static Stage getStage() {
        return stage;
    }

    /** Any view calls this to take over the stage. 
    public static void setScene(Scene scene) {
        stage.setScene(scene);
        stage.show();
    }

    public static void show() {
        Label title = new Label("SportSync");
        Button player = new Button("Player");
        Button business = new Button("Business / Partner");
        Button coach = new Button("Coach");
        Button admin = new Button("Admin");

        player.setOnAction(e -> new PlayerView().show());
        business.setOnAction(e -> new BusinessView().show());
        coach.setOnAction(e -> new CoachView().show());
        admin.setOnAction(e -> new AdminView().show());

        VBox root = new VBox(12, title, player, business, coach, admin);
        root.setAlignment(Pos.CENTER);

        setScene(new Scene(root, 900, 600));
    }
}*/



import javafx.application.Application;
import javafx.stage.Stage;

public class Homepage extends Application {
    public static Stage mystage;

    @Override
    public void start(Stage stage) {
        mystage = stage;
        mystage.setTitle("SportSync — Find Your Game. Book Your Place. Play Your Best.");
        new IntroView().run();
        mystage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
