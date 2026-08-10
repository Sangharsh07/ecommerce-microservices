package order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import order.dto.OrderRequest;
import order.dto.OrderResponse;
import order.entity.Order;


@Mapper(componentModel = "spring") // Create a Spring Bean at compile time
//   unmappedTargetPolicy = ReportingPolicy.IGNORE // 👈 Silences all unmapped target warnings
public interface OrderMapper {
	
	OrderResponse toResponse(Order order); // order to response	
	
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
	Order toEntity(OrderRequest request); // Request to order
	
	// For partial updates: copies non-null fields from request onto existing entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromRequest(OrderRequest request, @MappingTarget Order product);
}
