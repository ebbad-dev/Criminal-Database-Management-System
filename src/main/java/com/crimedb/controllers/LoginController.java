package com.crimedb.controllers;

import com.crimedb.models.User;
import com.crimedb.services.AuthService;
import com.crimedb.utils.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {
    private final Stage stage;
    private final AuthService authService = new AuthService();
    private final BorderPane view = new BorderPane();

    public LoginController(Stage stage) {
        this.stage = stage;
        build();
    }

    public Parent getView() {
        return view;
    }

    private void build() {
        view.getStyleClass().add("login-root");
        VBox card = new VBox(14);
        card.getStyleClass().add("panel");
        card.setMaxWidth(420);
        card.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Criminal Database Management System");
        title.getStyleClass().add("heading");
        Label subtitle = new Label("Educational demo with role-based access and image similarity matching");
        subtitle.getStyleClass().add("subtle");
        TextField username = new TextField("admin");
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setText("Admin@123");
        Button login = new Button("Login");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);
        Label help = new Label("Demo accounts: admin/Admin@123, officer/Officer@123, guest/Guest@123");
        help.getStyleClass().add("footer-note");

        login.setOnAction(event -> {
            try {
                User user = authService.login(username.getText().trim(), password.getText());
                AppController appController = new AppController(stage, authService, user);
                Scene scene = new Scene(appController.getView(), 1180, 760);
                scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
                stage.setScene(scene);
            } catch (Exception ex) {
                AlertUtil.error("Login failed", ex.getMessage());
            }
        });

        card.getChildren().addAll(title, subtitle, username, password, login, help);
        view.setCenter(card);
        BorderPane.setAlignment(card, Pos.CENTER);
        BorderPane.setMargin(card, new Insets(40));
    }
}
