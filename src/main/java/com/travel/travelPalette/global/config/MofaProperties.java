package com.travel.travelPalette.global.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

/*
* 공공데이터 포털 설정 조회
* application.yml
* */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mofa.api")
public class MofaProperties {
    // mofa.api.notice 하위 설정들 매핑
    private Notice notice = new Notice();
    // mofa.api.notice-detail 하위 설정들 매핑
    private NoticeDetail noticeDetail = new NoticeDetail();

    /**
     * 공지사항 목록 조회 관련 설정
     */
    @Getter
    @Setter
    public static class Notice {
        private String serviceKey;
        private String baseUrl;
        private int defaultNumOfRows;
    }

    /**
     * 공지사항 상세 조회 관련 설정 (향후 사용)
     */
    @Getter
    @Setter
    public static class NoticeDetail {
        private String baseUrl;
    }
}