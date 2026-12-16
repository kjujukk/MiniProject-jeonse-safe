package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.LegalDongDTO;

public interface LegalDongService {

    List<LegalDongDTO> findBySggCd(String sggCd);

    int countAll();

}