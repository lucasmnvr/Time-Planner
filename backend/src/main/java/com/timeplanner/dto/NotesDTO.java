package com.timeplanner.dto;

import jakarta.validation.constraints.Size;

public record NotesDTO (
        @Size(max=500)
        String notes
)
{ }
