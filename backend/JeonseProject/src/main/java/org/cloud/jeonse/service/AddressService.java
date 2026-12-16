package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.AddressDTO;
import org.cloud.jeonse.dto.PageResponse;

public interface AddressService {

    PageResponse<AddressDTO> search(
            String keyword, int page, int size);

}