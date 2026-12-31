package com.bloom.domain.example.dto.res;

import com.bloom.domain.example.entity.Example;

public record ExampleResponseDTO(Long id, String name) {

    public static ExampleResponseDTO from(Example example) {
        return new ExampleResponseDTO(example.getId(), example.getName());
    }
}
