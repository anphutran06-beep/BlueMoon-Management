package vn.bluemoon;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/fxml/LoginView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 920, 620);
        stage.setTitle("BlueMoon - Đăng nhập hệ thống");
        stage.setMinWidth(420);
        stage.setMinHeight(580);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
