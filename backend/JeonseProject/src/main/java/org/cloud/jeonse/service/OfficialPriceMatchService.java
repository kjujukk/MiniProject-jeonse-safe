package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.OfficialPriceMatchDTO;

public interface OfficialPriceMatchService {

    // 건축물대장 호실 ID 기준 공시가격 매칭
    OfficialPriceMatchDTO matchByUnitId(
            Long buildingUnitId
    );

}