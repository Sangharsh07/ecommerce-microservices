package repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Derived query: Spring generates "SELECT * FROM products WHERE category = ?"
    List<Product> findByCategory(String category);

    // Derived query: case-insensitive partial match on name
    List<Product> findByNameContainingIgnoreCase(String keyword);
}