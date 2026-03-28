package salary.portal.app.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import salary.portal.app.entities.Product;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Optional<Product> findBySku(String sku);
    
    boolean existsBySku(String sku);
    
    List<Product> findByActiveTrue();
    
    List<Product> findByStockQuantityLessThanAndActiveTrue(Integer threshold);
    
    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR p.name LIKE :name) AND " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:active IS NULL OR p.active = :active)")
    Page<Product> findByFilters(@Param("name") String name,
                             @Param("category") Product.ProductCategory category,
                             @Param("active") Boolean active,
                             Pageable pageable);
}
