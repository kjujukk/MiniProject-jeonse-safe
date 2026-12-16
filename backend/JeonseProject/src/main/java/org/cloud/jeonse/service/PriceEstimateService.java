package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.PriceEstimateRequestDTO;
import org.cloud.jeonse.dto.PriceEstimateResultDTO;

public interface PriceEstimateService {

    PriceEstimateResultDTO estimatePrice(
            PriceEstimateRequestDTO request
    );
}