package com.example.split.expense.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
public class ResponseDTO<T> {

    private HttpStatus status;
    private String message;
    private Map<String, T> data = new HashMap<>();

    public static <T> ResponseDTOBuilder<T> builder() {

        return new ResponseDTOBuilder<T>();
    }

    public static <T> ResponseDTO<T> success(String message, HttpStatus status) {
        return ResponseDTO.<T>builder()
                .status(status)
                .message(message)
                .build();
    }

    public static <T> ResponseDTO<T> success(String message, String dataKey, T dataValue, HttpStatus status) {
        return ResponseDTO.<T>builder()
                .status(status)
                .message(message)
                .data(dataKey, dataValue)
                .build();
    }

    public static <T> ResponseDTO<T> error(String message, HttpStatus status) {
        return ResponseDTO.<T>builder()
                .status(status)
                .message(message)
                .build();
    }

    public static <T> ResponseDTO<T> error(String message, String dataKey, T dataValue, HttpStatus status) {
        return ResponseDTO.<T>builder()
                .status(status)
                .message(message)
                .data(dataKey, dataValue)
                .build();
    }

    public static class ResponseDTOBuilder<T> {

        private HttpStatus status;
        private String message;
        private Map<String, T> data = new HashMap<>();

        public ResponseDTOBuilder<T> status(HttpStatus status) {
            this.status = status;
            return this;
        }

        public ResponseDTOBuilder<T> message(String message) {
            this.message = message;
            return this;
        }

        public ResponseDTOBuilder<T> data(String key, T value) {
            this.data.put(key, value);
            return this;
        }

        public ResponseDTO<T> build() {
            ResponseDTO<T> response = new ResponseDTO<>();
            response.setStatus(this.status);
            response.setMessage(this.message);
            response.setData(this.data);
            return response;
        }
    }
}
