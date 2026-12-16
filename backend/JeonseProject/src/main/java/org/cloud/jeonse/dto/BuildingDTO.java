package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BuildingDTO {

    private Long buildingId;

    private String mgmBldrgstPk;
    private String bdMgtSn;

    // 주소 정보
    private String fullCd;
    private String sggCd;
    private String umdCd;

    private String platGbCd;
    private String landType;

    private String jibunMain;
    private String jibunSub;
    private String pnu;

    private String addressRoad;
    private String addressJibun;

    // 건물 정보
    private String buildingNm;
    private String buildingDong;

    private String regstrGbCd;
    private String regstrKindCd;
    private String mainAtchGbCd;

    private String mainPurposeCd;
    private String mainPurposeNm;
    private String etcPurpose;

    private String structureNm;

    private LocalDate approvalDate;

    // 층수 및 세대 정보
    private Integer groundFloorCnt;
    private Integer undergroundFloorCnt;
    private Integer householdCnt;

    // 면적 정보
    private BigDecimal landArea;
    private BigDecimal buildingArea;
    private BigDecimal totalArea;

    // 위반건축물 여부
    private Boolean isViolation;

    // 캐시 관리
    private LocalDate registryCreatedDate;
    private LocalDateTime fetchedAt;

}