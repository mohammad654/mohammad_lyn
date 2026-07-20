package com.store.application.mapper;

import com.store.application.dto.response.WishlistResponse;
import com.store.domain.entity.Wishlist;
import org.mapstruct.*;

/**
 * MapStruct mapper for Wishlist entity <-> DTO conversions
 * Handles wishlist item mappings with product details
 */
@Mapper(componentModel = "spring", 
        uses = {ProductMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WishlistMapper {

    /**
     * Convert Wishlist entity to WishlistResponse DTO
     * @param wishlist Wishlist entity
     * @return WishlistResponse DTO
     */
    @Mapping(target = "addedAt", source = "createdAt")
    @Mapping(target = "isInStock", ignore = true)         // Computed in afterMapping
    @Mapping(target = "isPriceChanged", ignore = true)    // Future feature
    WishlistResponse toResponse(Wishlist wishlist);

    /**
     * Post-processing: Calculate computed fields
     * @param wishlist Source wishlist entity
     * @param response Target wishlist response DTO
     */
    @AfterMapping
    default void afterMapping(Wishlist wishlist, @MappingTarget WishlistResponse response) {
        // Check if product is in stock
        if (wishlist.getProduct() != null) {
            Integer stock = wishlist.getProduct().getStockQuantity();
            response.setIsInStock(stock != null && stock > 0);
        }
    }
}
