package com.timeplanner.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalTime;

public record NewTaskDTO(
        LocalTime start,
        LocalTime end,
        @NotBlank(message="Description cannot be empty!")
        String description
) { }
