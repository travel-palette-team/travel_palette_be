package com.travel.travelPalette.domain.safeNotice.service;

import com.travel.travelPalette.domain.safeNotice.client.SafeNoticeApiClient;
import com.travel.travelPalette.domain.safeNotice.dto.SafeNoticeResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SafeNoticeService {

    private final SafeNoticeApiClient safeNoticeApiClient;

    /**
     * 1. 안전공지 목록 조회 API
     * 호출 URL: GET /api/v1/safe-notices
     * @param pageNo 페이지 번호(default: 1)
     * @param numOfRows 페이지 결과 수(선택, default: application.yml 설정값에 따름)
     */
    public SafeNoticeResponseDto getSafeNotices(Integer pageNo, Integer numOfRows) {
        return safeNoticeApiClient.fetchNoticeList(pageNo, numOfRows);
    }
}