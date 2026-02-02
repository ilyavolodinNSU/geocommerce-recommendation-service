package ru.geocommerce.service;

import lombok.RequiredArgsConstructor;
import ru.geocommerce.api.dto.RentPointDto;
import ru.geocommerce.api.dto.RetailPointDto;
import ru.geocommerce.api.mapper.RentPointsMapper;
import ru.geocommerce.entity.RentPoint;
import ru.geocommerce.entity.RetailPoint;
import ru.geocommerce.repository.RentPointsRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentPointsService {
    private final RentPointsRepository rentPointsRepo;
    private final RentPointsMapper mapper;

    @Transactional
    public List<RentPointDto> findRetailPointsInBoundaryBox(double minLon, double minLat, double maxLon, double maxLat, String category) {
        this.rentPointsRepo.updateRecommendByCategory(category);
        List<RentPoint> entities = this.rentPointsRepo.findAllInBox(minLon, minLat, maxLon, maxLat);
        List<RentPointDto> dtos = new ArrayList<>(entities.size());

        for (RentPoint rp : entities) dtos.add(mapper.toDto(rp));

        return dtos;
    }
}
