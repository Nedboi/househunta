package com.househunt.dto.swipe;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwipeQueueResponse {

        private List<TenantSwipeCandidate> candidates;
        private List<PropertySwipeCandidate> propertyCandidates; // For tenant swipe queue
        private PaginationInfo pagination;
        private String message;
        private Boolean hasMore;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class PaginationInfo {
                private Integer page;
                private Integer pageSize;
                private Long totalItems;
                private Integer totalPages;
                private Boolean hasNext;
                private Boolean hasPrevious;
        }

        public static SwipeQueueResponse empty(String message) {
                return SwipeQueueResponse.builder()
                                .candidates(List.of())
                                .pagination(PaginationInfo.builder()
                                                .page(1)
                                                .pageSize(0)
                                                .totalItems(0L)
                                                .totalPages(0)
                                                .hasNext(false)
                                                .hasPrevious(false)
                                                .build())
                                .message(message)
                                .hasMore(false)
                                .build();
        }

        public static SwipeQueueResponse withFallback(List<TenantSwipeCandidate> candidates, Integer page,
                        Integer pageSize, Long totalItems) {
                int totalPages = (int) Math.ceil((double) totalItems / pageSize);

                return SwipeQueueResponse.builder()
                                .candidates(candidates)
                                .pagination(PaginationInfo.builder()
                                                .page(page)
                                                .pageSize(pageSize)
                                                .totalItems(totalItems)
                                                .totalPages(totalPages)
                                                .hasNext(page < totalPages)
                                                .hasPrevious(page > 1)
                                                .build())
                                .message("Showing fallback results (preferences may be too restrictive)")
                                .hasMore(page < totalPages)
                                .build();
        }
}