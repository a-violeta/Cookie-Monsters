package com.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// Simple id/name/label triple describing one image filter option returned by FilterController.

@Data
@AllArgsConstructor
public class FilterDto {
    private Integer id;
    private String name;
    private String label;
}
