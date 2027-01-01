package com.bloom.domain.example.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExampleRequestDTO(
        @NotBlank @Size(max = 255) String name
) {
}
