package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.DiagnosisRequestDTO;
import org.cloud.jeonse.dto.DiagnosisResultDTO;

public interface DiagnosisService {

    DiagnosisResultDTO analyze(
            DiagnosisRequestDTO request
    );
}