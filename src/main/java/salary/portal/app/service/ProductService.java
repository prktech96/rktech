package salary.portal.app.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import salary.portal.app.dto.ProductDTO;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    
    Optional<ProductDTO> getProductById(Long id);
    
    Optional<ProductDTO> getProductBySku(String sku);
    
    Page<ProductDTO> getProductsByFilters(String name, ProductDTO.ProductCategory category, Boolean active, Pageable pageable);
    
    List<ProductDTO> getAllActiveProducts();
    
    List<ProductDTO> getLowStockProducts(Integer threshold);
    
    ProductDTO createProduct(ProductDTO productDTO);
    
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    
    ProductDTO updateStock(Long id, Integer quantity);
    
    void deleteProduct(Long id);
}
