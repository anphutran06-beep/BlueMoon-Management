
package vn.bluemoon;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Main extends Application {

    private BorderPane root;

    @Override
    public void start(Stage stage) {

        root = new BorderPane();

        // Thanh menu ben trai
        root.setLeft(createSidebar());

        // Thanh phia tren
        root.setTop(createHeader());

        // Trang tong quan mac dinh
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("BlueMoon - Quan ly chung cu");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    // Tao thanh menu
    private VBox createSidebar() {

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(25, 15, 20, 15));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: #172B4D;");

        Label logo = new Label("BLUEMOON");
        logo.setFont(Font.font("Arial", 24));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("QUAN LY CHUNG CU");
        subtitle.setTextFill(Color.LIGHTGRAY);

        Region space = new Region();
        VBox.setVgrow(space, Priority.NEVER);

        sidebar.getChildren().addAll(
                logo,
                subtitle,
                new Label(" "),
                createMenuButton("Tổng quan", "dashboard"),
                createMenuButton("Quản lý phòng", "rooms"),
                createMenuButton("Quản lý cư dân", "residents"),
                createMenuButton("Khoản thu", "fees"),
                createMenuButton("Hóa đơn", "invoices"),
                createMenuButton("Thanh toán", "payments"),
                createMenuButton("Báo cáo doanh thu", "reports"),
                createMenuButton("Tài khoản", "accounts")
        );

        return sidebar;
    }

    // Tao tung nut menu
    private Button createMenuButton(String text, String page) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12, 10, 12, 15));

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-cursor: hand;"
        );

        button.setOnAction(event -> {

            if (page.equals("dashboard")) {
                root.setCenter(createDashboard());
            } else {
                root.setCenter(createPlaceholder(text));
            }

        });

        return button;
    }

    // Tao thanh tren
    private HBox createHeader() {

        HBox header = new HBox();

        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white;");

        Label title = new Label("Hệ thống quản lý chung cư BlueMoon");
        title.setFont(Font.font("Arial", 20));

        header.getChildren().add(title);

        return header;
    }

    // Tao trang tong quan
    private VBox createDashboard() {

        VBox dashboard = new VBox(25);

        dashboard.setPadding(new Insets(30));
        dashboard.setStyle("-fx-background-color: #F3F6FA;");

        Label title = new Label("Tổng quan");
        title.setFont(Font.font("Arial", 26));

        Label description = new Label(
                "Chào mừng ông đến với hệ thống quản lý chung cư BlueMoon!"
        );

        description.setFont(Font.font("Arial", 14));

        HBox cards = new HBox(20);

        cards.getChildren().addAll(
                createCard("Tổng số phòng", "0"),
                createCard("Cư dân", "0"),
                createCard("Hóa đơn tháng này", "0"),
                createCard("Doanh thu tháng này", "0 VNĐ")
        );

        dashboard.getChildren().addAll(
                title,
                description,
                cards
        );

        return dashboard;
    }

    // Tao the thong ke
    private VBox createCard(String title, String value) {

        VBox card = new VBox(15);

        card.setPadding(new Insets(20));
        card.setPrefWidth(250);
        card.setMinHeight(120);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", 14));
        titleLabel.setTextFill(Color.GRAY);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", 23));
        valueLabel.setTextFill(Color.web("#2457A7"));

        card.getChildren().addAll(titleLabel, valueLabel);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // Trang tam cho cac chuc nang chua xay dung
    private VBox createPlaceholder(String pageName) {

        VBox content = new VBox(15);

        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #F3F6FA;");

        Label title = new Label(pageName);
        title.setFont(Font.font("Arial", 26));

        Label message = new Label(
                "Chức năng này sẽ được xây dựng ở bước tiếp theo."
        );

        content.getChildren().addAll(title, message);

        return content;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

