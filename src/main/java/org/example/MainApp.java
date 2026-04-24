package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.time.LocalTime;
import java.util.ArrayList;

public class MainApp extends Application {
    private ClockPane clockPane = new ClockPane();
    private ObservableList<Task> taskList = FXCollections.observableArrayList();
    private ApiService apiService = new ApiService(); // Khởi tạo Service API

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // Đồng hồ ở giữa
        root.setCenter(clockPane);

        // Bảng điều khiển bên phải
        VBox sidePanel = createCrudPanel();
        root.setRight(sidePanel);

        // Tự động load dữ liệu khi mở App (READ)
        loadDataFromApi();

        primaryStage.setScene(new Scene(root, 1150, 750));
        primaryStage.setTitle("Smart Clock CRUD API");
        primaryStage.show();


    }

    private void loadDataFromApi() {
        new Thread(() -> {
            try {
                var tasks = apiService.getAllTasks();
                Platform.runLater(() -> {
                    taskList.setAll(tasks);
                    clockPane.setTasks(new ArrayList<>(taskList));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private VBox createCrudPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #ddd; -fx-border-width: 0 0 0 1;");

        // Form fields
        TextField txtTitle = new TextField();
        txtTitle.setPromptText("Tên công việc");
        Spinner<Integer> hr = new Spinner<>(0, 23, 8);
        Spinner<Integer> min = new Spinner<>(0, 59, 0);
        Spinner<Double> dur = new Spinner<>(0.5, 12.0, 1.0, 0.5);
        ColorPicker cp = new ColorPicker(Color.web("#74b9ff"));

        // Nút THÊM (CREATE)
        Button btnAdd = new Button("THÊM VÀO API");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setStyle("-fx-background-color: #0984e3; -fx-text-fill: white;");

        btnAdd.setOnAction(e -> {
            Task t = new Task();
            t.setTitle(txtTitle.getText());
            t.setStartTime(LocalTime.of(hr.getValue(), min.getValue()));
            t.setEndTime(t.getStartTime().plusMinutes((long) (dur.getValue() * 60)));
            t.setColor(toHex(cp.getValue()));

            new Thread(() -> {
                try {
                    Task created = apiService.createTask(t); // Gửi lên Server
                    Platform.runLater(() -> {
                        taskList.add(created);
                        clockPane.setTasks(new ArrayList<>(taskList));
                        txtTitle.clear();
                    });
                } catch (Exception ex) { ex.printStackTrace(); }
            }).start();
        });

        // Danh sách hiển thị
        ListView<Task> listView = new ListView<>(taskList);
        listView.setPrefHeight(300);

        // Nút XÓA (DELETE)
        Button btnDelete = new Button("XÓA KHỎI API");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.setStyle("-fx-background-color: #d63031; -fx-text-fill: white;");

        btnDelete.setOnAction(e -> {
            Task selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                new Thread(() -> {
                    try {
                        apiService.deleteTask(selected.getId()); // Cần thuộc tính ID trong Task
                        Platform.runLater(() -> {
                            taskList.remove(selected);
                            clockPane.setTasks(new ArrayList<>(taskList));
                        });
                    } catch (Exception ex) { ex.printStackTrace(); }
                }).start();
            }
        });

        panel.getChildren().addAll(new Label("QUẢN LÝ"), txtTitle, new Label("Giờ bắt đầu:"),
                new HBox(5, hr, min), new Label("Thời lượng:"), dur,
                cp, btnAdd, new Separator(), listView, btnDelete);
        return panel;
    }

    private String toHex(javafx.scene.paint.Color c) {
        return String.format("#%02X%02X%02X", (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
    }
}