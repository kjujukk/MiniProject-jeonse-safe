package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.DiagnosisScoreRequestDTO;
import org.cloud.jeonse.dto.DiagnosisScoreResultDTO;

public interface DiagnosisScoreService {

    DiagnosisScoreResultDTO calculate(
            DiagnosisScoreRequestDTO request
    );
}