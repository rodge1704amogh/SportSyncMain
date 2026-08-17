package com.sport;

import com.sport.view.AdminView.AdminDashbordView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        AdminDashbordView adminDashbordView = new AdminDashbordView();
        
        Scene scene = new Scene(adminDashbordView, 1280, 720);
        primaryStage.setScene(scene);
        primaryStage.setTitle("SportSync Hub - Admin Console");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}