package com.graduationwork.back_end.user.dto;

public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String message;

    public UserResponseDTO(Long id, String username, String email, String message) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.message = message;
    }

    // Getter 추가
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }
}
