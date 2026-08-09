package mapper;

import dto.ProductRequest;
import dto.ProductResponse;
import entity.Product;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-08-02T23:13:36+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260528-0407, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class ProductMapperImpl implements ProductMapper {

    @Override
    public ProductResponse toResponse(Product product) {
        if ( product == null ) {
            return null;
        }

        ProductResponse.ProductResponseBuilder productResponse = ProductResponse.builder();

        productResponse.category( product.getCategory() );
        productResponse.description( product.getDescription() );
        productResponse.id( product.getId() );
        productResponse.name( product.getName() );
        productResponse.price( product.getPrice() );
        productResponse.quantity( product.getQuantity() );

        return productResponse.build();
    }

    @Override
    public Product toEntity(ProductRequest request) {
        if ( request == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        product.category( request.getCategory() );
        product.description( request.getDescription() );
        product.name( request.getName() );
        product.price( request.getPrice() );
        product.quantity( request.getQuantity() );

        return product.build();
    }

    @Override
    public void updateEntityFromRequest(ProductRequest request, Product product) {
        if ( request == null ) {
            return;
        }

        product.setCategory( request.getCategory() );
        product.setDescription( request.getDescription() );
        product.setName( request.getName() );
        product.setPrice( request.getPrice() );
        product.setQuantity( request.getQuantity() );
    }
}
