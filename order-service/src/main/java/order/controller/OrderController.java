package order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import order.dto.OrderRequest;
import order.dto.OrderResponse;
import order.service.OrderService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
	
	private final OrderService orderService;
	
	@GetMapping("/user/{userId}")
	public ApiResponse<List<OrderResponse>> getOrderByUser(@PathVariable Long userId){
		return ApiResponse.success(orderService.getOrdersByUserId(userId));
	}
	
	@GetMapping("/{orderId}")
	public ApiResponse<OrderResponse> getOrderByOrderId(@PathVariable Long orderId){
		return ApiResponse.success(orderService.getOrderById(orderId));
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request){
		return ApiResponse.success(orderService.createOrder(request));
	}
	
}
