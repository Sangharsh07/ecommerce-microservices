package product.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import product.dto.ProductRequest;
import product.dto.ProductResponse;
import product.entity.Product;


@Mapper(componentModel = "spring") // Create a Spring Bean at compile time
//   unmappedTargetPolicy = ReportingPolicy.IGNORE // 👈 Silences all unmapped target warnings
public interface ProductMapper {
	
	ProductResponse toResponse(Product product); // product to response	
	
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
	Product toEntity(ProductRequest request); // Request to product
	
	// For partial updates: copies non-null fields from request onto existing entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);
}
