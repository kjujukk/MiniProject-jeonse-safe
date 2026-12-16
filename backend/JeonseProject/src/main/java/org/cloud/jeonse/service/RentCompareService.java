package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.RentCompareRequestDTO;
import org.cloud.jeonse.dto.RentCompareResultDTO;

public interface RentCompareService {

    RentCompareResultDTO compareRent(
            RentCompareRequestDTO request
    );

}