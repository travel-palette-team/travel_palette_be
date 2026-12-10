package com.travel.travelPalette.domain.travelalert.controller;

import com.travel.travelPalette.domain.travelalert.dto.AlertAdjustmentResponse;
import com.travel.travelPalette.domain.travelalert.service.TravelAlertService;
import com.travel.travelPalette.global.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/travel-alerts")
public class TravelAlertController {

    private final TravelAlertService travelAlertService;

    public TravelAlertController(TravelAlertService travelAlertService) {
        this.travelAlertService = travelAlertService;
    }

    /**
     * 1. 여행경보조정 최신 리스트
     * - 메인/국가 상세 화면: GET /api/travel-alerts/adjustments?countryCode=JP  (기본 3개)
     * - 전체 국가 최신순:     GET /api/travel-alerts/adjustments
     * - 나라별 게시글 리스트: GET /api/travel-alerts/adjustments?countryCode=JP&size=20
     * 응답에 items(목록)와 moreUrl(외교부 더보기 링크)이 함께 내려갑니다.
     */
    @GetMapping("/adjustments")
    public ResponseEntity<ApiResponse<AlertAdjustmentResponse.ListWrapper>> getLatestAlertAdjustments(
            @RequestParam(name = "countryCode", required = false) String countryCode,
            @RequestParam(name = "size", defaultValue = "" + TravelAlertService.DEFAULT_LIST_SIZE) int size
    ) {
        AlertAdjustmentResponse.ListWrapper response =
                travelAlertService.getLatestAlertAdjustments(countryCode, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    /**
     * 2. 여행경보조정 게시글 상세보기 팝업
     * - 리스트에서 받은 id로 호출: GET /api/travel-alerts/adjustments/HIST_000000000000106
     */
    @GetMapping("/adjustments/{alertId}")
    public ResponseEntity<ApiResponse<AlertAdjustmentResponse.DetailPopup>> getAlertAdjustmentDetail(
            @PathVariable("alertId") String alertId
    ) {
        AlertAdjustmentResponse.DetailPopup response =
                travelAlertService.getAlertAdjustmentDetail(alertId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}