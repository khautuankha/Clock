package org.example;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalTime;

public class Task {
    private Long id;
    private String title;
    private String color;

    @JsonProperty("startTime") // Khớp với "startTime" trong JSON
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime startTime;

    @JsonProperty("endTime")   // Khớp với "endTime" trong JSON
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime endTime;

    public Task() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // Hàm tính toán để vẽ (Không thay đổi)
    public double getStartHourAsDouble() {
        if (startTime == null) return 0;
        return startTime.getHour() + (startTime.getMinute() / 60.0);
    }

    public double getDurationAsDouble() {
        if (startTime == null || endTime == null) return 0;
        double start = getStartHourAsDouble();
        double end = endTime.getHour() + (endTime.getMinute() / 60.0);
        return (end < start) ? (24 - start) + end : end - start;
    }

    // Getter và Setter quan trọng cho Jackson
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}