package com.example.training.dto;


public class LoginResponse {
    private String jwtToken;
    private long expiresInSeconds;
    private UserDto user;
    private String message;

    public LoginResponse() {}

    public LoginResponse(String jwtToken, long expiresInSeconds, UserDto user, String message) {
        this.jwtToken = jwtToken;
        this.expiresInSeconds = expiresInSeconds;
        this.user = user;
        this.message = message;
    }

    // getters / setters
    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwtToken) { this.jwtToken = jwtToken; }
    public long getExpiresInSeconds() { return expiresInSeconds; }
    public void setExpiresInSeconds(long expiresInSeconds) { this.expiresInSeconds = expiresInSeconds; }
    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

