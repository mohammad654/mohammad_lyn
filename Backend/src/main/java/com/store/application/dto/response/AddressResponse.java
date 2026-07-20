package com.store.application.dto.response;

import com.store.domain.enums.AddressType;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for address response
 * Used in: user profile, order details, address book
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {

    private Long id;
    private AddressType addressType;
    private String fullName;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;
    private Boolean isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper method for formatted address (single line)
    public String getFormattedAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(addressLine1);
        if (addressLine2 != null && !addressLine2.isEmpty()) {
            sb.append(", ").append(addressLine2);
        }
        sb.append(", ").append(city).append(", ").append(stateProvince);
        sb.append(" ").append(postalCode).append(", ").append(country);
        return sb.toString();
    }
}
