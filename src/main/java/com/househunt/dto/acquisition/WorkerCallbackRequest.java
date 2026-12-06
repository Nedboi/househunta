package com.househunt.dto.acquisition;

import lombok.*;

import java.util.List;
import java.util.Map;

/** Callback payload sent by the Playwright worker after processing a job. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkerCallbackRequest {
    private Long jobId;
    private String status;
    private Integer recordsFound;
    private Integer recordsSaved;
    private Integer duplicates;
    private String message;
    private List<Map<String, Object>> records;
}