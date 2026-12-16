package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.TradeInitResultDTO;

public interface TradeInitService {

    TradeInitResultDTO collectRecentMonths(
            String sggCd,
            int months
    );
}