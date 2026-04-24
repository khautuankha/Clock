package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class ApiService {
    private final String BASE_URL = "http://localhost:8080/api/tasks"; // Thay bằng URL thật
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    // READ (Lấy danh sách)
    public List<Task> getAllTasks() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL)).GET().build();
        String response = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        return Arrays.asList(mapper.readValue(response, Task[].class));
    }

    // CREATE (Thêm mới)
    public Task createTask(Task task) throws Exception {
        String json = mapper.writeValueAsString(task);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        String response = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        return mapper.readValue(response, Task.class);
    }

    // DELETE (Xóa)
    public void deleteTask(Long id) throws Exception {
        String finalUrl = "http://localhost:8080/api/tasks/" + id;
        System.out.println("Gửi yêu cầu xóa tới: " + finalUrl); // Kiểm tra log JavaFX

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(finalUrl))
                .DELETE() // Chắc chắn là phương thức DELETE
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 204) {
            throw new RuntimeException("Xoá thất bại. Mã lỗi: " + response.statusCode());
        }
    }
}