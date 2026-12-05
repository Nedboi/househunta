package com.househunt.dto.matching;

import lombok.*;

/**
 * Response returned after a swipe / like / skip action.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwipeResult {

    private boolean liked;
    private boolean matched;
    private Long matchId;
    private String status;
    private Boolean eligible;
    private String message;
}