package com.travel.travelPalette.domain.safeNotice.client;

import com.travel.travelPalette.domain.safeNotice.dto.SafeNoticeResponseDto;
import com.travel.travelPalette.global.config.MofaProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class SafeNoticeApiClient {

    private final MofaProperties mofaProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public SafeNoticeResponseDto fetchNoticeList(Integer pageNo, Integer numOfRows) {
        int rowsPerPage = (numOfRows != null) ? numOfRows : mofaProperties.getNotice().getDefaultNumOfRows();
        int currentPage = (pageNo != null) ? pageNo : 1;

        try {
            // serviceKey 안전하게 URL 인코딩 처리
            String encodedServiceKey = URLEncoder.encode(mofaProperties.getNotice().getServiceKey(), StandardCharsets.UTF_8.name());

            String urlString = mofaProperties.getNotice().getBaseUrl()
                    + "?serviceKey=" + encodedServiceKey
                    + "&returnType=JSON"
                    + "&pageNo=" + currentPage
                    + "&numOfRows=" + rowsPerPage;

            URI uri = URI.create(urlString);

            // 1. 외교부 원본 응답 Raw JSON 확인 (디버깅용)
            String rawJson = restTemplate.getForObject(uri, String.class);
            System.out.println("=== 외교부 API Raw Response === : " + rawJson);

            // 2. DTO 객체로 바인딩
            SafeNoticeResponseDto response = restTemplate.getForObject(uri, SafeNoticeResponseDto.class);

            // 3. 응답 검증 (response가 null이거나 resultCode가 0이 아니거나 String "0"이 아닌 경우)
            if (response == null || response.getResultCode() == null || !"0".equals(String.valueOf(response.getResultCode()))) {
                String errorMsg = (response != null && response.getResultMsg() != null) ? response.getResultMsg() : "응답 파싱 실패 또는 데이터 없음";
                String code = (response != null) ? String.valueOf(response.getResultCode()) : "NULL";
                throw new RuntimeException("외교부 API 호출 실패 (코드: " + code + "): " + errorMsg);
            }

            return response;

        } catch (Exception e) {
            throw new RuntimeException("외교부 API 통신 중 네트워크 오류가 발생했습니다: " + e.getMessage(), e);
        }
    }
}