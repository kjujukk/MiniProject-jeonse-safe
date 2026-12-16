package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class LegalDongDTO {

    private String fullCd;
    private String sggCd;
    private String umdCd;
    private String fullNm;
    private String sidoNm;
    private String sigunguNm;
    private String umdNm;
    private String riNm;
    private String regionLevel;
    private Boolean isActive;
    private Boolean isCollectTarget;

}