package com.example.split.expense.dtos;

import com.example.split.expense.enums.OperationStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
public class ResponseDTO<T> {

    private OperationStatus status;
    private String message;
    private Map<String, T> data = new HashMap<>();

    public static <T> ResponseDTOBuilder<T> builder() {

        return new ResponseDTOBuilder<T>();
    }

    public static class ResponseDTOBuilder<T> {

        private OperationStatus status;
        private String message;
        private Map<String, T> data = new HashMap<>();

        public ResponseDTOBuilder<T> status(OperationStatus status) {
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
