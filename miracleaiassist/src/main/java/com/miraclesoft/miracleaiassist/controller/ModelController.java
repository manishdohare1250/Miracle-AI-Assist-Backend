
package com.miraclesoft.miracleaiassist.controller;

import com.miraclesoft.miracleaiassist.dto.response.ModelResponse;
import com.miraclesoft.miracleaiassist.service.ModelService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public ResponseEntity<List<ModelResponse>> getAvailableModels() {

        return ResponseEntity.ok(
                modelService.getAvailableModels());
    }
}