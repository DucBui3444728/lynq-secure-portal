package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for roster shift
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RosterShiftRequest {

    @NotBlank(message = "Shift is required")
    private String shift;
}
