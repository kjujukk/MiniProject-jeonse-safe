package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class OfficialPriceMatchDTO {

    private Long buildingUnitId;

    private String pnu;

    private String buildingDong;

    private String unitHo;

    private boolean matched;

    private String matchStatus;

    private String matchMessage;

    private String source;

    private Integer candidateCount;

    private OfficialPriceDTO officialPrice;

}