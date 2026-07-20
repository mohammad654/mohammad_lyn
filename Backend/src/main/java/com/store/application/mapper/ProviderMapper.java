package com.store.application.mapper;

import com.store.application.dto.request.ProviderRegistrationRequest;
import com.store.application.dto.response.ProviderSummaryResponse;
import com.store.domain.entity.Provider;
import com.store.domain.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProviderMapper {

    ProviderSummaryResponse toSummaryResponse(Provider provider);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "commissionRate", constant = "10.00")
    @Mapping(target = "isVerified", constant = "false")
    @Mapping(target = "verificationDate", ignore = true)
    Provider toEntity(ProviderRegistrationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", constant = "PROVIDER")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "emailVerified", constant = "false")
    User toUserEntity(ProviderRegistrationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "commissionRate", ignore = true)
    @Mapping(target = "isVerified", ignore = true)
    @Mapping(target = "verificationDate", ignore = true)
    void updateEntityFromRequest(ProviderRegistrationRequest request, @MappingTarget Provider provider);
}
