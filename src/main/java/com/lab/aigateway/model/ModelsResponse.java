package com.lab.aigateway.model;

import java.util.List;

/**
 * Response containing available model names
 */
public record ModelsResponse(List<String> models) {

    public static ModelsResponse of(List<String> models) {
        return new ModelsResponse(models);
    }
}
