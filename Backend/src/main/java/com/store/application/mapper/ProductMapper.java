package com.store.application.mapper;

import com.store.application.dto.request.ProductRequest;
import com.store.application.dto.response.ProductResponse;
import com.store.domain.entity.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring", 
        uses = {CategoryMapper.class, ProviderMapper.class, ProductImageMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "category", source = "category")
    @Mapping(target = "provider", source = "provider")
    @Mapping(target = "primaryImageUrl", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "inStock", expression = "java(product.getStockQuantity() != null && product.getStockQuantity() > 0)")
    @Mapping(target = "isLowStock", expression = "java(product.getStockQuantity() != null && product.getLowStockThreshold() != null && product.getStockQuantity() <= product.getLowStockThreshold())")
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "wishlistCount", ignore = true)
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "isDeleted", constant = "false")
    Product toEntity(ProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);
}
