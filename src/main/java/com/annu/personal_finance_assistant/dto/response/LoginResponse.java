package com.annu.personal_finance_assistant.dto.response;

public class LoginResponse {

    private Long id;
    private String fullName;
    private String email;
    private String message;
    private String accessToken;

    public LoginResponse(Long id, String fullName,
                         String email, String message,
                         String accessToken) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.message = message;
        this.accessToken = accessToken;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getAccessToken() {
        return accessToken;
    }
}