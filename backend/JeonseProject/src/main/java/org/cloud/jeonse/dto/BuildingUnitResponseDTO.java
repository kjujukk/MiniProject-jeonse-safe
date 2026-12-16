package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class BuildingUnitResponseDTO {

    private Long unitId;

    private Long buildingId;

    private String dongName;

    private String hoName;

    private Integer floor;

    private BigDecimal exclusiveArea;

    private String houseType;

    private String houseSubType;

    private String mainPurpose;

}