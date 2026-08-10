package inventory.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import common.dto.ApiResponse;
import inventory.entity.Inventory;
import inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;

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