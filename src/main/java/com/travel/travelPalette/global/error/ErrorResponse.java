package com.travel.travelPalette.global.error;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {
    private final int status;      // HTTP 상태 코드 (예: 400, 500)
    private final String code;     // 에러 구분 코드 (예: MOFA_API_ERROR)
    private final String message;  // 프론트에 전달할 에러 메시지
}