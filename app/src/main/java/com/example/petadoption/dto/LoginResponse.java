package com.example.petadoption.dto;

public class LoginResponse {
    private boolean success;
    private String message;
    private Data data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Data getData() { return data; }

    public static class Data {
        private String email;
        private String role;
        private Integer userId;
        
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public Integer getUserId() { return userId; }
    }
}
