package com.timeplanner.dto;

import jakarta.validation.constraints.Size;

public record NotesDTO (
        @Size(max=1000)
        String notes
)
{ }
