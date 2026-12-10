package com.travel.travelPalette.domain.travelalert.client;

import com.travel.travelPalette.domain.travelalert.dto.MofaAlertApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 외교부_국가∙지역별 여행경보 조정 API 호출 (DB 없이 직접 호출)
 */
@Component
public class MofaApiClient {

    private static final Logger log = LoggerFactory.getLogger(MofaApiClient.class);

    private static final String ALERT_ADJUSTMENT_PATH = "/CountryHistoryService2/getCountryHistoryList2";
    private static final String SUCCESS_CODE = "0";

    private final RestClient mofaRestClient;
    private final String baseUrl;
    private final String serviceKey;

    public MofaApiClient(RestClient mofaRestClient,
                         @Value("${external.mofa.base-url}") String baseUrl,
                         @Value("${external.mofa.service-key}") String serviceKey) {
        this.mofaRestClient = mofaRestClient;
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
    }

    /**
     * 여행경보 조정 목록 한 페이지 조회
     *
     * @return 응답 body (실패하면 null)
     */
    public MofaAlertApiResponse.Body fetchAlertAdjustmentPage(int pageNo, int numOfRows) {
        if (serviceKey == null || serviceKey.isBlank()) {
            log.warn("MOFA_API_SERVICE_KEY가 설정되지 않아 외교부 API를 호출하지 않습니다.");
            return null;
        }

        URI uri = URI.create(baseUrl + ALERT_ADJUSTMENT_PATH
                + "?serviceKey=" + encodedServiceKey()
                + "&returnType=JSON"
                + "&numOfRows=" + numOfRows
                + "&pageNo=" + pageNo);

        try {
            MofaAlertApiResponse response = mofaRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(MofaAlertApiResponse.class);

            MofaAlertApiResponse.Header header = response == null ? null : response.header();
            if (header == null || !SUCCESS_CODE.equals(header.resultCode()) || response.body() == null) {
                // 인증키 오류 등은 OpenAPI_ServiceResponse 형식으로 와서 header가 비어 있게 됩니다.
                log.warn("외교부 여행경보조정 API 응답 이상. resultCode={}, resultMsg={}",
                        header == null ? null : header.resultCode(),
                        header == null ? null : header.resultMsg());
                return null;
            }
            return response.body();
        } catch (RestClientException e) {
            log.error("외교부 여행경보조정 API 호출 실패: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Decoding 키는 인코딩해서, Encoding 키(%가 들어간 키)는 그대로 씁니다. (이중 인코딩 방지)
     */
    private String encodedServiceKey() {
        return serviceKey.contains("%") ? serviceKey : URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);
    }
}