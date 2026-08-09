package controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dto.ApiResponse;
import entity.Inventory;
import lombok.RequiredArgsConstructor;
import service.InventoryService;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {
	private final InventoryService inventoryService;

	@GetMapping("/product/{productId}")
	public ApiResponse<Inventory> getStock(@PathVariable Long productId) {
		return ApiResponse.success(inventoryService.getInventoryByProductId(productId));
	}
}