package product.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import product.dto.ProductRequest;
import product.dto.ProductResponse;
import product.entity.Product;
import product.mapper.ProductMapper;
import product.repository.ProductRepository;


@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
	private final ProductRepository productRepository;
	private final ProductMapper productMapper;
	
    @Transactional(readOnly = true)  // Optimizes: no dirty checking needed for reads
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll().stream()
                .map(productMapper::toResponse)
                .toList();
    }

	@Transactional(readOnly = true)
	public ProductResponse getProductById(Long id) {
		log.info("Fetching product with id : {}", id);
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: "+ id));
		return productMapper.toResponse(product);
	}
	
	@Transactional // open a transation; auto-commit on success, roll back on exception
	public ProductResponse createProduct(ProductRequest request) {
		log.info("Creating new Product: {}", request.getName());
		Product product = productMapper.toEntity(request);
		Product saved = productRepository.save(product);
		log.info("Product created with id: {}", saved.getId());
		return productMapper.toResponse(saved);
	}
	
	@Transactional
	public ProductResponse updateProduct(Long id, ProductRequest request) {
		log.info("Updating product with id : {}", id);
		Product existing = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id : " + id));
		
		// update mutable fields only (id and timestamp are managed by JPA)
		existing.setName(request.getName());
		existing.setDescription(request.getDescription());
		existing.setPrice(request.getPrice());
		existing.setCategory(request.getCategory());
		Product saved = productRepository.save(existing);
		return productMapper.toResponse(saved);			
	}
	
	@Transactional
	public void deleteProduct(Long id) {
		log.info("Deleting product with id : {]", id);
		if(!productRepository.existsById(id)) {
			throw new ResourceNotFoundException("Product not found with id: " + id);
		}
		productRepository.deleteById(id);
		log.info("Product deleted with id: {}", id);
	}
}
