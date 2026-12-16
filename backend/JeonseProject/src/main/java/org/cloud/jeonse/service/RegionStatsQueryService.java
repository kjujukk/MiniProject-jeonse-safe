package org.cloud.jeonse.service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.cloud.jeonse.dto.RegionStatsOptionDTO;
import org.cloud.jeonse.dto.RegionStatsMonthViewDTO;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.mapper.RegionStatsQueryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionStatsQueryService {

    private static final DateTimeFormatter YM =
        DateTimeFormatter.ofPattern("uuuuMM");

    private final RegionStatsQueryMapper mapper;

    public List<RegionStatsOptionDTO> getRegions() {
        return mapper.findRegions();
    }

    public List<RegionStatsMonthViewDTO> getMonthlyStats(
            String fullCd, String houseType, int months) {

        if (fullCd == null || !fullCd.matches("[0-9]{10}")) {
            throw new BusinessException(ErrorCode.INVALID_INPUT,
                "올바른 법정동코드를 입력해 주세요.");
        }

        if (!"APT".equals(houseType) && !"ROW_HOUSE".equals(houseType)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT,
                "올바른 주택 유형을 선택해 주세요.");
        }

        if (months != 6 && months != 12 && months != 24) {
            throw new BusinessException(ErrorCode.INVALID_INPUT,
                "조회 기간은 6개월, 12개월, 24개월 중 선택해 주세요.");
        }

        String latest = mapper.findLatestMonth(fullCd, houseType);

        if (latest == null) {
            return List.of();
        }

        YearMonth end = YearMonth.parse(latest, YM);
        String start = end.minusMonths(months - 1L).format(YM);

        return mapper.findMonthlyStats(fullCd, houseType, start, latest);
    }
}
