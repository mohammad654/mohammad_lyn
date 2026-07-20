package com.store.application.mapper;

import com.store.application.dto.response.ProductImageResponse;
import com.store.domain.entity.ProductImage;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductImageMapper {

    ProductImageResponse toResponse(ProductImage productImage);

    List<ProductImageResponse> toResponseList(List<ProductImage> images);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductImage createEntity(String imageUrl, String altText, Integer displayOrder, Boolean isPrimary);
}
