package mapper;

import dto.OrderRequest;
import dto.OrderResponse;
import entity.Order;
import entity.OrderItem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-08-03T00:11:00+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260528-0407, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderResponse.OrderResponseBuilder orderResponse = OrderResponse.builder();

        orderResponse.id( order.getId() );
        orderResponse.userId( order.getUserId() );
        if ( order.getStatus() != null ) {
            orderResponse.status( order.getStatus().name() );
        }
        orderResponse.totalAmount( order.getTotalAmount() );
        orderResponse.createdAt( order.getCreatedAt() );
        orderResponse.items( orderItemListToOrderItemResponseList( order.getItems() ) );

        return orderResponse.build();
    }

    @Override
    public Order toEntity(OrderRequest request) {
        if ( request == null ) {
            return null;
        }

        Order.OrderBuilder order = Order.builder();

        order.userId( request.getUserId() );
        order.items( orderItemRequestListToOrderItemList( request.getItems() ) );

        return order.build();
    }

    @Override
    public void updateEntityFromRequest(OrderRequest request, Order product) {
        if ( request == null ) {
            return;
        }

        product.setUserId( request.getUserId() );
        if ( product.getItems() != null ) {
            List<OrderItem> list = orderItemRequestListToOrderItemList( request.getItems() );
            if ( list != null ) {
                product.getItems().clear();
                product.getItems().addAll( list );
            }
            else {
                product.setItems( null );
            }
        }
        else {
            List<OrderItem> list = orderItemRequestListToOrderItemList( request.getItems() );
            if ( list != null ) {
                product.setItems( list );
            }
        }
    }

    protected OrderResponse.OrderItemResponse orderItemToOrderItemResponse(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }

        OrderResponse.OrderItemResponse.OrderItemResponseBuilder orderItemResponse = OrderResponse.OrderItemResponse.builder();

        orderItemResponse.productId( orderItem.getProductId() );
        orderItemResponse.productName( orderItem.getProductName() );
        orderItemResponse.productPrice( orderItem.getProductPrice() );
        orderItemResponse.quantity( orderItem.getQuantity() );
        orderItemResponse.totalPrice( orderItem.getTotalPrice() );

        return orderItemResponse.build();
    }

    protected List<OrderResponse.OrderItemResponse> orderItemListToOrderItemResponseList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderResponse.OrderItemResponse> list1 = new ArrayList<OrderResponse.OrderItemResponse>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( orderItemToOrderItemResponse( orderItem ) );
        }

        return list1;
    }

    protected OrderItem orderItemRequestToOrderItem(OrderRequest.OrderItemRequest orderItemRequest) {
        if ( orderItemRequest == null ) {
            return null;
        }

        OrderItem.OrderItemBuilder orderItem = OrderItem.builder();

        orderItem.productId( orderItemRequest.getProductId() );
        orderItem.productName( orderItemRequest.getProductName() );
        orderItem.productPrice( orderItemRequest.getProductPrice() );
        orderItem.quantity( orderItemRequest.getQuantity() );

        return orderItem.build();
    }

    protected List<OrderItem> orderItemRequestListToOrderItemList(List<OrderRequest.OrderItemRequest> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderItem> list1 = new ArrayList<OrderItem>( list.size() );
        for ( OrderRequest.OrderItemRequest orderItemRequest : list ) {
            list1.add( orderItemRequestToOrderItem( orderItemRequest ) );
        }

        return list1;
    }
}
