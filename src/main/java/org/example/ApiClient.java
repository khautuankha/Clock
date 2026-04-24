package org.example;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; // Cần dependency jsr310 trong pom

import java.net.URI;
import java.net.http.*;
import java.util.List;

public class ApiClient {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public ApiClient() {
        // 1. Đăng ký module để hiểu kiểu LocalTime (HH:mm:ss)
        mapper.registerModule(new JavaTimeModule());

        // 2. Cực kỳ quan trọng: Nếu JSON có trường "id" mà Class Task không có,
        // app sẽ bỏ qua thay vì báo lỗi như lúc nãy.
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public List<Task> fetchTasks() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/tasks"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Kiểm tra nếu phản hồi trống
        if (response.body() == null || response.body().isEmpty()) {
            return List.of();
        }

        return mapper.readValue(response.body(),
                mapper.getTypeFactory().constructCollectionType(List.class, Task.class));
    }
}