package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for submitting a timesheet
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitTimesheetRequest {

    @NotNull(message = "Hours is required")
    @Positive(message = "Hours must be positive")
    private Integer hours;

    @NotBlank(message = "Note is required")
    private String note;
}
