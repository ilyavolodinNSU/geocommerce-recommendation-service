package ru.geocommerce.api.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.geocommerce.api.dto.RetailPointDto;
import ru.geocommerce.dto.Category;
import ru.geocommerce.service.RetailPointsService;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
public class RetailPointsController {
    private final Map<String, String> categories;
    private final RetailPointsService retailPointsService;

    public RetailPointsController(@Qualifier("tagToName") Map<String, String> categories,
                                RetailPointsService retailPointsService) {
        this.categories = categories;
        this.retailPointsService = retailPointsService;
    }

    @GetMapping("/categories")
    public Map<String, String> getAllCategories() {
        return this.categories;
    }
    
    @GetMapping("/retail-points")
    public List<RetailPointDto> getRetailPointsInBoundingBox(
        @RequestParam("minLon") double minLon, 
        @RequestParam("minLat") double minLat, 
        @RequestParam("maxLon") double maxLon, 
        @RequestParam("maxLat") double maxLat, 
        @RequestParam("category") String category
    ) {
        return this.retailPointsService.findRetailPointsInBoundaryBoxByCategory(
            minLon, 
            minLat, 
            maxLon, 
            maxLat, 
            category
        );
    }
}
