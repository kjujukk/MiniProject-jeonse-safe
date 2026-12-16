package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.OfficialPriceMatchDTO;

import org.cloud.jeonse.service.OfficialPriceMatchService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/official-price")
@RequiredArgsConstructor
public class OfficialPriceMatchTestController {

    private final OfficialPriceMatchService
            officialPriceMatchService;


    @GetMapping("/match")
    public ApiResponse<OfficialPriceMatchDTO>
            matchOfficialPrice(

            @RequestParam("buildingUnitId")
            Long buildingUnitId) {

        OfficialPriceMatchDTO result =
                officialPriceMatchService
                        .matchByUnitId(buildingUnitId);

        return ApiResponse.success(
                result.getMatchMessage(),
                result
        );
    }

}