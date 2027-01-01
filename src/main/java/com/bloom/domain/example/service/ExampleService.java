package com.bloom.domain.example.service;

import com.bloom.domain.example.entity.Example;
import com.bloom.domain.example.dto.req.ExampleRequestDTO;
import com.bloom.domain.example.dto.res.ExampleResponseDTO;
import com.bloom.domain.example.exception.ExampleErrorCode;
import com.bloom.domain.example.repository.ExampleRepository;
import com.bloom.global.apiPayLoad.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExampleService {

    private final ExampleRepository exampleRepository;

    @Transactional
    public ExampleResponseDTO create(ExampleRequestDTO request) {
        Example example = Example.builder()
                .name(request.name())
                .build();
        return ExampleResponseDTO.from(exampleRepository.save(example));
    }

    @Transactional(readOnly = true)
    public ExampleResponseDTO get(Long id) {
        return exampleRepository.findById(id)
                .map(ExampleResponseDTO::from)
                .orElseThrow(() -> new GeneralException(ExampleErrorCode.EXAMPLE_NOT_FOUND));
    }
}
