package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.BuildingUnitDTO;
import org.cloud.jeonse.dto.BuildingResponseDTO;
import org.cloud.jeonse.dto.BuildingUnitResponseDTO;

public interface BuildingService {

    // 외부 API 호실 정보 통합 조회
    List<BuildingUnitDTO> getUnitsByPnu(String pnu);

    // 정식 건물 정보 조회
    List<BuildingResponseDTO> getBuildings(String pnu);

    // 정식 건물별 호실 조회
    List<BuildingUnitResponseDTO> getBuildingUnits(
            Long buildingId);

}