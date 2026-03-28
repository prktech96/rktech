package salary.portal.app.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import salary.portal.app.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ProductDao {
    
    Optional<Product> findById(Long id);
    
    Optional<Product> findBySku(String sku);
    
    boolean existsBySku(String sku);
    
    List<Product> findAll();
    
    Page<Product> findByFilters(String name, Product.ProductCategory category, Boolean active, Pageable pageable);
    
    List<Product> findByActiveTrue();
    
    List<Product> findByStockQuantityLessThanAndActiveTrue(Integer threshold);
    
    Product save(Product product);
    
    Product update(Product product);
    
    void deleteById(Long id);
    
    void delete(Product product);
}
