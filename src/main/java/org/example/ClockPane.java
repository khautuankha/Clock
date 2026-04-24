package org.example;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.VPos;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClockPane extends StackPane {
    // Màu sắc hiện đại (Palette: Material Design / Soft UI)
    private final String COLOR_FACE = "#F8F9FA";
    private final String COLOR_HANDS = "#2D3436";
    private final String COLOR_TEXT = "#2D3436";
    private final String COLOR_SECOND_HAND = "#D63031";

    private Circle face = new Circle();
    private Pane tickLayer = new Pane();
    private Pane arcLayer = new Pane();
    private Line hourHand = new Line();
    private Line minuteHand = new Line();
    private Line secondHand = new Line();
    private Circle centerDot = new Circle(4, Color.web(COLOR_HANDS));

    private List<Task> currentTasks = new ArrayList<>();

    public ClockPane() {
        setupNodes();
        this.getChildren().addAll(face, tickLayer, arcLayer, hourHand, minuteHand, secondHand, centerDot);

        this.widthProperty().addListener(ov -> updateClock());
        this.heightProperty().addListener(ov -> updateClock());

        startRealTime();
    }

    private void setupNodes() {
        // Kim giờ & phút tối giản
        hourHand.setStroke(Color.web(COLOR_HANDS));
        hourHand.setStrokeWidth(5);
        hourHand.setStrokeLineCap(StrokeLineCap.ROUND);

        minuteHand.setStroke(Color.web(COLOR_HANDS));
        minuteHand.setStrokeWidth(3);
        minuteHand.setStrokeLineCap(StrokeLineCap.ROUND);

        // Kim giây thanh mảnh
        secondHand.setStroke(Color.web(COLOR_SECOND_HAND));
        secondHand.setStrokeWidth(1.5);
        secondHand.setStrokeLineCap(StrokeLineCap.ROUND);

        face.setFill(Color.web(COLOR_FACE));
        face.setStroke(Color.web("#DFE6E9"));
        face.setStrokeWidth(1.5);

        // Hiệu ứng đổ bóng nhẹ cho mặt đồng hồ (Glassmorphism nhẹ)
        face.setEffect(new DropShadow(15, Color.rgb(0, 0, 0, 0.1)));

        // Vô hiệu hóa quản lý layout tự động
        tickLayer.setManaged(false);
        arcLayer.setManaged(false);
        hourHand.setManaged(false);
        minuteHand.setManaged(false);
        secondHand.setManaged(false);
        centerDot.setManaged(false);
    }

    private void startRealTime() {
        // Tần số 50ms giúp kim trôi mượt (sweep effect)
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(10), e -> updateHandPositions()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void updateHandPositions() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) return;

        double centerX = width / 2;
        double centerY = height / 2;
        double radius = Math.min(width, height) * 0.9 / 2;

        LocalTime now = LocalTime.now();
        double sec = now.getSecond() + (System.currentTimeMillis() % 1000) / 1000.0;
        double min = now.getMinute() + sec / 60.0;
        double hour = (now.getHour() % 12) + min / 60.0;

        drawHand(secondHand, centerX, centerY, radius * 0.88, sec * 6);
        drawHand(minuteHand, centerX, centerY, radius * 0.75, min * 6);
        drawHand(hourHand, centerX, centerY, radius * 0.50, hour * 30);
    }

    private void drawHand(Line hand, double cx, double cy, double length, double angleDegree) {
        hand.setStartX(cx);
        hand.setStartY(cy);
        double angleRad = Math.toRadians(90 - angleDegree);
        hand.setEndX(cx + length * Math.cos(angleRad));
        hand.setEndY(cy - length * Math.sin(angleRad));
    }

    private void drawTicks(double cx, double cy, double r) {
        tickLayer.getChildren().clear();
        for (int i = 0; i < 60; i++) {
            double angle = Math.toRadians(i * 6);
            boolean isHour = (i % 5 == 0);

            double startR = isHour ? r * 0.88 : r * 0.92;
            double endR = r * 0.96;

            Line tick = new Line(cx + startR * Math.cos(angle), cy - startR * Math.sin(angle), cx + endR * Math.cos(angle), cy - endR * Math.sin(angle));

            tick.setStroke(isHour ? Color.web(COLOR_HANDS) : Color.web("#B2BEC3"));
            tick.setStrokeWidth(isHour ? 2.5 : 1);
            tickLayer.getChildren().add(tick);
        }
    }

    private void updateClock() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) return;

        double centerX = width / 2;
        double centerY = height / 2;
        double radius = Math.min(width, height) * 0.9 / 2;

        face.setCenterX(centerX);
        face.setCenterY(centerY);
        face.setRadius(radius);
        centerDot.setCenterX(centerX);
        centerDot.setCenterY(centerY);

        drawTicks(centerX, centerY, radius);
        arcLayer.getChildren().clear();

        int currentHour = LocalTime.now().getHour();
        boolean isMorning = (currentHour < 12);

        for (Task t : currentTasks) {

            double startHour = t.getStartHourAsDouble();
            if ((startHour < 12) != isMorning) continue;

            double displayStart = startHour % 12;
            double duration = t.getDurationAsDouble();

            // Vẽ Arc với viền trắng tinh tế (Donut style nhẹ)
            // 1. Tạo miếng bánh (Arc)
            Arc arc = new Arc(centerX, centerY, radius * 0.81, radius * 0.81, 90 - (displayStart * 30), -(duration * 30));

// 2. Chế độ ROUND sẽ nối 2 đầu cung về tâm, tạo thành hình tam giác/hình quạt
            arc.setType(ArcType.ROUND);

// 3. Thiết lập màu sắc: Không tô ruột, chỉ tô viền
            arc.setFill(Color.TRANSPARENT); // Hoặc Color.web(t.getColor(), 0.1) nếu muốn màu nền cực nhạt
            arc.setStroke(Color.web(t.getColor(), 1.0)); // Viền đậm 100%
            arc.setStrokeWidth(2.0); // Độ dày viền tam giác

// 4. (Tùy chọn) Làm mượt các góc nối tại tâm
            arc.setStrokeLineJoin(StrokeLineJoin.ROUND);


            arcLayer.getChildren().add(arc);

            // Vẽ chữ song song
            Text label = new Text(t.getTitle().toUpperCase());
            double fontSize = radius * 0.045;
            label.setFont(Font.font("Segoe UI", FontWeight.BOLD, fontSize));
            label.setFill(Color.web(t.getColor()).darker());
            label.setTextOrigin(VPos.CENTER);
            label.setManaged(false);

            double midAngleDegree = 90 - (displayStart + duration / 2) * 30;
            double rad = Math.toRadians(midAngleDegree);
            double rotation = -midAngleDegree;

            double normAngle = ((midAngleDegree % 360) + 360) % 360;
            boolean isLeft = (normAngle > 90 && normAngle < 270);

            if (isLeft) rotation += 180;
            label.setRotate(rotation);

            label.applyCss();
            double tW = label.getLayoutBounds().getWidth();

            // Tính toán vị trí chữ không bị lệch
            double textR = radius * 0.58;
            double tx = centerX + textR * Math.cos(rad);
            double ty = centerY - textR * Math.sin(rad);

            // Dùng thuật toán dịch chuyển dựa trên chiều dài thực tế
            label.setLayoutX(tx - tW / 2);
            label.setLayoutY(ty);

            arcLayer.getChildren().add(label);
        }
        updateHandPositions();
    }

    public void setTasks(List<Task> tasks) {
        this.currentTasks = tasks;
        updateClock();
    }
}