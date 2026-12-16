package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.AddressDTO;
import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.PageResponse;
import org.cloud.jeonse.service.AddressService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ApiResponse<PageResponse<AddressDTO>> search(

            @RequestParam("keyword") String keyword,

            @RequestParam(
                value = "page",
                defaultValue = "0") int page,

            @RequestParam(
                value = "size",
                defaultValue = "10") int size) {

        return ApiResponse.success(
                "주소 검색이 완료되었습니다.",
                addressService.search(keyword, page, size)
        );
    }
}