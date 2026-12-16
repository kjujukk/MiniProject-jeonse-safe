package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.BuildingPriceEstimateRequestDTO;
import org.cloud.jeonse.dto.BuildingPriceEstimateResultDTO;

public interface BuildingPriceEstimateService {

    BuildingPriceEstimateResultDTO estimatePrice(
            BuildingPriceEstimateRequestDTO request
    );

}