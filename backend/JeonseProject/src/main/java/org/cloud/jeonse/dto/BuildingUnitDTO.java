package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BuildingUnitDTO {

    private Long buildingUnitId;
    private Long buildingId;

    private String mgmBldrgstPk;

    // 주소 정보
    private String pnu;
    private String fullCd;
    private String platGbCd;
    private String jibunMain;
    private String jibunSub;

    // 건물 및 호실 정보
    private String buildingNm;
    private String buildingDong;
    private String unitHo;

    // 층 정보
    private String floorTypeCd;
    private String floorTypeNm;
    private Integer floor;

    // 전용면적 및 용도
    private BigDecimal excluUseAr;

    private String purposeCd;
    private String purposeNm;
    private String etcPurpose;

    // 주택 유형
    private String houseType;
    private String houseSubType;

    // 캐시 관리
    private LocalDate registryCreatedDate;
    private LocalDateTime fetchedAt;
    
    private String sggCd;
    private String umdCd;
    private String landType;

}