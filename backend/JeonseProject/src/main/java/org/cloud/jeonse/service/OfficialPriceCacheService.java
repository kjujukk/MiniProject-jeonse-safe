package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.OfficialPriceCacheDTO;

public interface OfficialPriceCacheService {

    OfficialPriceCacheDTO getOfficialPriceCache(
            String pnu
    );

}