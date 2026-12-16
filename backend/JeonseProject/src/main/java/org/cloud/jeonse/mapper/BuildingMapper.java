package org.cloud.jeonse.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BuildingDTO;
import org.cloud.jeonse.dto.BuildingUnitDTO;

@Mapper
public interface BuildingMapper {

    // 건물 ID로 건물 조회
    BuildingDTO findBuildingById(
            @Param("buildingId") Long buildingId
    );

    // 호실 ID로 호실 조회
    BuildingUnitDTO findUnitById(
            @Param("buildingUnitId") Long buildingUnitId
    );

    // PNU 기준 건물 캐시 조회
    List<BuildingDTO> findBuildingsByPnu(

            @Param("pnu") String pnu,

            @Param("cutoff") LocalDateTime cutoff
    );

    // PNU 기준 호실 캐시 조회
    List<BuildingUnitDTO> findUnitsByPnu(

            @Param("pnu") String pnu,

            @Param("cutoff") LocalDateTime cutoff
    );

    // 건물 정보 저장 및 갱신
    int upsertBuilding(BuildingDTO dto);

    // 호실 정보 저장 및 갱신
    int upsertUnit(BuildingUnitDTO dto);

    // 건축물대장 관리번호로 건물 ID 조회
    Long findBuildingIdByMgmPk(
            @Param("mgmBldrgstPk") String mgmBldrgstPk
    );

}