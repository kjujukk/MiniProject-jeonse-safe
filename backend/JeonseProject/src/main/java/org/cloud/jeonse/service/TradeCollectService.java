package org.cloud.jeonse.service;

import java.util.Map;

public interface TradeCollectService {

    // 아파트 매매 수집 및 저장
    Map<String, Object> collectAptSales(
            String sggCd,
            String dealYm
    );

    // 아파트 전월세 수집 및 저장
    Map<String, Object> collectAptRents(
            String sggCd,
            String dealYm
    );

    // 연립·다세대 매매 수집 및 저장
    Map<String, Object> collectRhSales(
            String sggCd,
            String dealYm
    );

    // 연립·다세대 전월세 수집 및 저장
    Map<String, Object> collectRhRents(
            String sggCd,
            String dealYm
    );
}