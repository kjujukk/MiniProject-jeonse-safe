package org.cloud.jeonse.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class BuildingResponseDTO {

    private Long buildingId;

    private String mgmBldrgstPk;

    private String buildingName;

    private String pnu;

    private String mainPurpose;

    private LocalDate useApprovalDate;

    private Integer householdCount;

}