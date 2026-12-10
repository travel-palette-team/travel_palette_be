package com.travel.travelPalette.domain.travelalert.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 외교부_국가∙지역별 여행경보 조정 (CountryHistoryService2/getCountryHistoryList2) 응답
 *
 * 실제 응답 구조:
 * { "response": { "header": { "resultCode": "0", "resultMsg": "정상" },
 *                 "body": { "items": { "item": [ {...}, {...} ] }, "totalCount": 503, ... } } }
 *
 * 주의: 목록은 최신순이 아니라 국가명 가나다순으로 내려옵니다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MofaAlertApiResponse(
        @JsonProperty("response") Response response
) {

    public Header header() {
        return response == null ? null : response.header();
    }

    public Body body() {
        return response == null ? null : response.body();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(
            @JsonProperty("header") Header header,
            @JsonProperty("body") Body body
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Header(
            @JsonProperty("resultCode") String resultCode,
            @JsonProperty("resultMsg") String resultMsg
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Body(
            @JsonProperty("items") Items items,
            @JsonProperty("numOfRows") Integer numOfRows,
            @JsonProperty("pageNo") Integer pageNo,
            @JsonProperty("totalCount") Integer totalCount
    ) {
        public List<Item> itemList() {
            if (items == null || items.item() == null) {
                return List.of();
            }
            return items.item();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Items(
            // 결과가 1건이면 배열이 아니라 객체 하나로 오는 경우가 있어서 둘 다 받도록 설정
            @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
            @JsonProperty("item") List<Item> item
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            @JsonProperty("hist_id") String histId,                         // 게시글 고유 ID (예: HIST_000000000000106)
            @JsonProperty("title") String title,                            // 제목
            @JsonProperty("country_nm") String countryName,                 // 한글 국가명
            @JsonProperty("country_eng_nm") String countryEnglishName,      // 영문 국가명
            @JsonProperty("country_iso_alp2") String countryIsoCode,        // ISO 2자리 국가코드
            @JsonProperty("other_country_iso_alp2") String otherCountryIsoCodes, // 같이 조정된 다른 국가 코드 (없으면 null)
            @JsonProperty("continent_nm") String continentName,             // 한글 대륙명
            @JsonProperty("txt_origin_cn") String content,                  // 본문 (텍스트)
            @JsonProperty("html_origin_cn") String htmlContent,             // 본문 (HTML)
            @JsonProperty("file_download_url") String fileDownloadUrl,      // 첨부파일 URL
            @JsonProperty("wrt_dt") String writtenDate                      // 작성일 (yyyy-MM-dd)
    ) {
    }
}