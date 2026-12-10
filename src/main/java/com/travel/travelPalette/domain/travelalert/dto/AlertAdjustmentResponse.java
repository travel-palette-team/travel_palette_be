package com.travel.travelPalette.domain.travelalert.dto;

import java.util.List;

/**
 * 프론트엔드로 내려주는 여행경보조정 응답 DTO 모음
 */
public final class AlertAdjustmentResponse {

    // 외교부 해외안전여행 '더보기' 이동 URL
    public static final String MOFA_MORE_URL = "https://www.0404.go.kr/dev/newest_list.mofa";

    private AlertAdjustmentResponse() {
    }

    /**
     * 리스트 응답 (최신 N개 + 더보기 링크)
     */
    public record ListWrapper(
            List<SummaryItem> items,
            String moreUrl
    ) {
        public static ListWrapper of(List<SummaryItem> items) {
            return new ListWrapper(items, MOFA_MORE_URL);
        }
    }

    /**
     * 리스트 각 항목 (id = 외교부 hist_id, 상세조회 때 그대로 넘기면 됩니다)
     */
    public record SummaryItem(
            String id,
            String title,
            String countryName,
            String countryIsoCode,
            String writtenDate
    ) {
        public static SummaryItem from(MofaAlertApiResponse.Item item) {
            return new SummaryItem(
                    item.histId(),
                    item.title(),
                    item.countryName(),
                    item.countryIsoCode(),
                    item.writtenDate()
            );
        }
    }

    /**
     * 게시글 상세보기 팝업
     */
    public record DetailPopup(
            String id,
            String title,
            String countryName,
            String countryEnglishName,
            String countryIsoCode,
            String continentName,
            String content,
            String htmlContent,
            String fileDownloadUrl,
            String writtenDate,
            String mofaSiteUrl
    ) {
        public static DetailPopup from(MofaAlertApiResponse.Item item) {
            return new DetailPopup(
                    item.histId(),
                    item.title(),
                    item.countryName(),
                    item.countryEnglishName(),
                    item.countryIsoCode(),
                    item.continentName(),
                    cleanText(item.content()),
                    item.htmlContent(),
                    item.fileDownloadUrl(),
                    item.writtenDate(),
                    MOFA_MORE_URL
            );
        }

        // 텍스트 본문에 섞여 오는 &nbsp; 와 연속 공백 정리
        private static String cleanText(String text) {
            if (text == null) {
                return null;
            }
            return text.replace("&nbsp;", " ")
                    .replaceAll("[ \\t]{2,}", " ")
                    .strip();
        }
    }
}