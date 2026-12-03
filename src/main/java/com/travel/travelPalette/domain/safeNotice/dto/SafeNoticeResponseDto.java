package com.travel.travelPalette.domain.safeNotice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class SafeNoticeResponseDto {

    @JsonProperty("response")
    private Response response;

    // 편리한 접근을 위한 Helper 메서드들
    public String getResultCode() {
        return (response != null && response.getHeader() != null) ? response.getHeader().getResultCode() : null;
    }

    public String getResultMsg() {
        return (response != null && response.getHeader() != null) ? response.getHeader().getResultMsg() : null;
    }

    public List<NoticeItem> getData() {
        if (response != null && response.getBody() != null && response.getBody().getItems() != null) {
            return response.getBody().getItems().getItem();
        }
        return null;
    }

    public Integer getTotalCount() {
        return (response != null && response.getBody() != null) ? response.getBody().getTotalCount() : null;
    }

    // --- Inner Classes (JSON 계층 구조와 1:1 매핑) ---

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class Response {
        @JsonProperty("header")
        private Header header;

        @JsonProperty("body")
        private Body body;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class Header {
        @JsonProperty("resultCode")
        private String resultCode;

        @JsonProperty("resultMsg")
        private String resultMsg;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class Body {
        @JsonProperty("dataType")
        private String dataType;

        @JsonProperty("numOfRows")
        private Integer numOfRows;

        @JsonProperty("pageNo")
        private Integer pageNo;

        @JsonProperty("totalCount")
        private Integer totalCount;

        @JsonProperty("items")
        private Items items;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class Items {
        @JsonProperty("item")
        private List<NoticeItem> item;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class NoticeItem {
        @JsonProperty("id")
        private String id;

        @JsonProperty("title")
        private String title;

        @JsonProperty("txt_origin_cn")
        private String txtOriginCn;

        @JsonProperty("file_download_url")
        private String fileDownloadUrl;

        @JsonProperty("written_dt")
        private String writtenDt;
    }
}