package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding meeting minutes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMeetingMinutesRequest {

    @NotBlank(message = "Text is required")
    private String text;
}
