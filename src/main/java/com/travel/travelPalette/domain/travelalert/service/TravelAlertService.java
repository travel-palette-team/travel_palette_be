package com.travel.travelPalette.domain.travelalert.service;

import com.travel.travelPalette.domain.travelalert.client.MofaApiClient;
import com.travel.travelPalette.domain.travelalert.dto.AlertAdjustmentResponse;
import com.travel.travelPalette.domain.travelalert.dto.MofaAlertApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 여행경보조정 리스트/상세 (DB 없이 외교부 API 직접 호출)
 *
 * - 외교부 API는 최신순이 아니라 국가명 가나다순으로 내려줍니다 (전체 약 500건).
 *   그래서 전체를 한 번에 받아서 작성일 최신순으로 정렬한 뒤 메모리에 10분 동안 캐싱합니다.
 * - 국가별 조회도 캐싱된 전체 목록에서 걸러내서, 외교부 API 호출은 10분에 최대 1번입니다.
 */
@Service
public class TravelAlertService {

    public static final int DEFAULT_LIST_SIZE = 3;
    private static final int MAX_LIST_SIZE = 50;
    private static final int PAGE_SIZE = 1000;
    private static final int MAX_PAGES = 5;
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final Pattern ISO_ALPHA2 = Pattern.compile("^[A-Za-z]{2}$");

    // 작성일 최신순 → 같은 날이면 hist_id 큰 순
    private static final Comparator<MofaAlertApiResponse.Item> LATEST_FIRST =
            Comparator.comparing(MofaAlertApiResponse.Item::writtenDate,
                            Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(MofaAlertApiResponse.Item::histId,
                            Comparator.nullsLast(Comparator.reverseOrder()));

    private final MofaApiClient mofaApiClient;
    private volatile CachedItems cache;

    public TravelAlertService(MofaApiClient mofaApiClient) {
        this.mofaApiClient = mofaApiClient;
    }

    /**
     * 최신 여행경보조정 리스트
     *
     * @param countryCode ISO 2자리 국가코드 (null이면 전체 국가)
     * @param size        가져올 개수 (메인/상세 화면은 3)
     */
    public AlertAdjustmentResponse.ListWrapper getLatestAlertAdjustments(String countryCode, int size) {
        String code = normalizeCountryCode(countryCode);
        int limit = Math.max(1, Math.min(size, MAX_LIST_SIZE));

        List<AlertAdjustmentResponse.SummaryItem> items = getAllItemsLatestFirst().stream()
                .filter(item -> code == null || matchesCountry(item, code))
                .limit(limit)
                .map(AlertAdjustmentResponse.SummaryItem::from)
                .toList();

        return AlertAdjustmentResponse.ListWrapper.of(items);
    }

    /**
     * 게시글 상세보기 팝업
     *
     * @param alertId 리스트에서 받은 id (외교부 hist_id)
     */
    public AlertAdjustmentResponse.DetailPopup getAlertAdjustmentDetail(String alertId) {
        return getAllItemsLatestFirst().stream()
                .filter(item -> alertId.equals(item.histId()))
                .findFirst()
                .map(AlertAdjustmentResponse.DetailPopup::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "해당 여행경보 조정 내역을 찾을 수 없습니다. id=" + alertId));
    }

    private List<MofaAlertApiResponse.Item> getAllItemsLatestFirst() {
        CachedItems current = cache;
        if (current != null && !current.isExpired()) {
            return current.items();
        }

        List<MofaAlertApiResponse.Item> all = new ArrayList<>();
        for (int page = 1; page <= MAX_PAGES; page++) {
            MofaAlertApiResponse.Body body = mofaApiClient.fetchAlertAdjustmentPage(page, PAGE_SIZE);
            if (body == null) {
                // 호출 실패: 예전 캐시가 있으면 그거라도 보여주고, 없으면 빈 목록 (캐싱 안 함 → 다음 요청 때 재시도)
                return current != null ? current.items() : List.of();
            }

            List<MofaAlertApiResponse.Item> pageItems = body.itemList();
            all.addAll(pageItems);

            Integer total = body.totalCount();
            if (pageItems.isEmpty() || total == null || all.size() >= total) {
                break;
            }
        }

        List<MofaAlertApiResponse.Item> sorted = all.stream().sorted(LATEST_FIRST).toList();
        cache = new CachedItems(sorted, Instant.now());
        return sorted;
    }

    // 대표 국가코드 또는 같이 조정된 다른 국가코드에 포함되면 해당 국가 글로 봅니다.
    private static boolean matchesCountry(MofaAlertApiResponse.Item item, String code) {
        if (code.equalsIgnoreCase(item.countryIsoCode())) {
            return true;
        }
        String others = item.otherCountryIsoCodes();
        return others != null && Arrays.stream(others.split("[,\\s]+"))
                .anyMatch(code::equalsIgnoreCase);
    }

    private static String normalizeCountryCode(String countryCode) {
        if (countryCode == null || countryCode.isBlank()) {
            return null;
        }
        if (!ISO_ALPHA2.matcher(countryCode).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "countryCode는 ISO 2자리 국가코드여야 합니다. (예: JP, US)");
        }
        return countryCode.toUpperCase(Locale.ROOT);
    }

    private record CachedItems(List<MofaAlertApiResponse.Item> items, Instant fetchedAt) {
        boolean isExpired() {
            return fetchedAt.plus(CACHE_TTL).isBefore(Instant.now());
        }
    }
}