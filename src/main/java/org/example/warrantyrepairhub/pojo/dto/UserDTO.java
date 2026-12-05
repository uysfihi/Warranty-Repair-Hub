package org.example.warrantyrepairhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDTO {

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 4, max = 20, message = "Username must be 4-20 characters long")
    @Pattern(regexp = "^[A-Za-z0-9_]+$",
            message = "Username must contain letters or '_' only")
    private String username;

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 16, message = "Password must be 8-16 characters long")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)[A-Za-z\\d!@#$%^&*(),.?\"/:{}|<>_\\[\\]\\\\-]+$",
            message = "Password must contain uppercase and lowercase letters and numbers, and use only allowed characters")
    private String password;

    @Size(max = 100, message = "Email must be less than 100 characters")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Invalid email format")
    private String email;
}
