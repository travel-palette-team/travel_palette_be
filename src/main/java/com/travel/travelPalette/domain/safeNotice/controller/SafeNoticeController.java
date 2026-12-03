package com.travel.travelPalette.domain.safeNotice.controller;

import com.travel.travelPalette.domain.safeNotice.dto.SafeNoticeResponseDto;
import com.travel.travelPalette.domain.safeNotice.service.SafeNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/safe-notices")
@RequiredArgsConstructor
public class SafeNoticeController {

    private final SafeNoticeService safeNoticeService;

    /**
     * 1. 안전공지 목록 조회 API
     * 호출 URL: GET /api/v1/safe-notices
     * @param pageNo 페이지 번호(default: 1)
     * @param numOfRows 페이지 결과 수(선택, default: application.yml 설정값에 따름)
     */
    @GetMapping
    public ResponseEntity<SafeNoticeResponseDto> getSafeNotices(
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(value = "numOfRows", required = false) Integer numOfRows) {

        SafeNoticeResponseDto response = safeNoticeService.getSafeNotices(pageNo, numOfRows);
        return ResponseEntity.ok(response);
    }

    /**
     * 2. 안전공지 상세 조회 API (향후 추가될 기능)
     * 호출 URL: GET /api/v1/safe-notices/{id}

    @GetMapping("/{id}")
    public ResponseEntity<Object> getSafeNoticeDetail(@PathVariable("id") String id) {
        // 상세 조회 로직...
        return ResponseEntity.ok().build();
    }*/
}