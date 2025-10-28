package com.example.demo.dto;

import com.example.demo.entity.User;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ModifyUserRequest {
    @NotNull(message = "User group is required")
    private User.UserGroup userGroup;
}
