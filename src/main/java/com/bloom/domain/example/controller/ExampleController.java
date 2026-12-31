package com.bloom.domain.example.controller;

import com.bloom.domain.example.dto.req.ExampleRequestDTO;
import com.bloom.domain.example.dto.res.ExampleResponseDTO;
import com.bloom.domain.example.service.ExampleService;
import com.bloom.global.apiPayLoad.ApiResponse;
import com.bloom.global.apiPayLoad.code.CommonSuccessCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/example")
@RequiredArgsConstructor
public class ExampleController {

    private final ExampleService exampleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ExampleResponseDTO> create(@Valid @RequestBody ExampleRequestDTO request) {
        return ApiResponse.onSuccess(CommonSuccessCode.CREATED, exampleService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<ExampleResponseDTO> get(@PathVariable Long id) {
        return ApiResponse.onSuccess(exampleService.get(id));
    }
}
