package ru.geocommerce.api.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;

import lombok.Value;

@Value
public class RetailPointDto {
    private Long id;
    private String name;
    private String category;
    @JsonRawValue
    private String location;
    @JsonRawValue
    private String building;
    @JsonRawValue
    private String isochrone;
}
