package com.crimedb;

import com.crimedb.controllers.LoginController;
import com.crimedb.database.DatabaseInitializer;
import com.crimedb.database.SeedDataLoader;
import com.crimedb.utils.FileUtil;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FileUtil.ensureApplicationFolders();
        DatabaseInitializer.initialize();
        SeedDataLoader.seedIfEmpty();

        LoginController loginController = new LoginController(stage);
        Scene scene = new Scene(loginController.getView(), 1180, 760);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        stage.setTitle("Criminal Database Management System with Face Recognition");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
