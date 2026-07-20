package com.store.application.mapper;

import com.store.application.dto.response.OrderItemResponse;
import com.store.domain.entity.OrderItem;
import com.store.domain.entity.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {ProviderMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderItemMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productSlug", source = "product.slug")
    OrderItemResponse toResponse(OrderItem orderItem);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "provider", source = "product.provider")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productSku", source = "product.sku")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "totalPrice", expression = "java(product.getPrice().multiply(java.math.BigDecimal.valueOf(quantity)))")
    OrderItem createFromProduct(Product product, Integer quantity);
}
