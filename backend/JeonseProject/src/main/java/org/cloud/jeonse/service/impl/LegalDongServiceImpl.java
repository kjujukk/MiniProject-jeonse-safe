package org.cloud.jeonse.service.impl;

import java.util.List;

import org.cloud.jeonse.dto.LegalDongDTO;
import org.cloud.jeonse.mapper.LegalDongMapper;
import org.cloud.jeonse.service.LegalDongService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LegalDongServiceImpl implements LegalDongService {

    private final LegalDongMapper legalDongMapper;

    @Override
    public List<LegalDongDTO> findBySggCd(String sggCd) {
        return legalDongMapper.findBySggCd(sggCd);
    }

    @Override
    public int countAll() {
        return legalDongMapper.countAll();
    }

}