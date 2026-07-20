package com.store.application.dto.response;

import lombok.*;

/**
 * DTO for provider summary (lightweight version)
 * Used in nested responses (e.g., ProductResponse)
 * Excludes sensitive business information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderSummaryResponse {

    private Long id;
    private String businessName;
    private Boolean isVerified;
    private String website;
}
