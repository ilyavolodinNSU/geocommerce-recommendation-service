package ru.geocommerce.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.geocommerce.api.dto.RentPointDto;
import ru.geocommerce.service.RentPointsService;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
@RequiredArgsConstructor
public class RentPointsController {
    private final RentPointsService rentPointsService;

    @GetMapping("/rent-points")
    public List<RentPointDto> getRetailPointsInBoundingBox(
        @RequestParam("minLon") double minLon, 
        @RequestParam("minLat") double minLat, 
        @RequestParam("maxLon") double maxLon, 
        @RequestParam("maxLat") double maxLat, 
        @RequestParam("category") String category
    ) {
        return this.rentPointsService.findRetailPointsInBoundaryBox(
            minLon, 
            minLat, 
            maxLon, 
            maxLat, 
            category
        );
    }
}
