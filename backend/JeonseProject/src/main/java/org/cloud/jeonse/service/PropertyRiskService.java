package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.PropertyRiskRequestDTO;
import org.cloud.jeonse.dto.PropertyRiskResultDTO;

public interface PropertyRiskService {

    PropertyRiskResultDTO calculate(
            PropertyRiskRequestDTO request
    );
}