package salary.portal.app.dao.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import salary.portal.app.dao.ProductDao;
import salary.portal.app.entities.Product;
import salary.portal.app.repositories.ProductRepository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class ProductDaoImpl implements ProductDao {
    
    private final ProductRepository productRepository;
    
    @Override
    public Optional<Product> findById(Long id) {
        log.debug("Finding product by id: {}", id);
        return productRepository.findById(id);
    }
    
    @Override
    public Optional<Product> findBySku(String sku) {
        log.debug("Finding product by SKU: {}", sku);
        return productRepository.findBySku(sku);
    }
    
    @Override
    public boolean existsBySku(String sku) {
        log.debug("Checking if product exists by SKU: {}", sku);
        return productRepository.existsBySku(sku);
    }
    
    @Override
    public List<Product> findAll() {
        log.debug("Finding all products");
        return productRepository.findAll();
    }
    
    @Override
    public Page<Product> findByFilters(String name, Product.ProductCategory category, Boolean active, Pageable pageable) {
        log.debug("Finding products by filters - name: {}, category: {}, active: {}", name, category, active);
        return productRepository.findByFilters(name, category, active, pageable);
    }
    
    @Override
    public List<Product> findByActiveTrue() {
        log.debug("Finding all active products");
        return productRepository.findByActiveTrue();
    }
    
    @Override
    public List<Product> findByStockQuantityLessThanAndActiveTrue(Integer threshold) {
        log.debug("Finding products with stock less than {} and active", threshold);
        return productRepository.findByStockQuantityLessThanAndActiveTrue(threshold);
    }
    
    @Override
    public Product save(Product product) {
        log.debug("Saving product: {}", product.getSku());
        return productRepository.save(product);
    }
    
    @Override
    public Product update(Product product) {
        log.debug("Updating product: {}", product.getSku());
        return productRepository.save(product);
    }
    
    @Override
    public void deleteById(Long id) {
        log.debug("Deleting product by id: {}", id);
        productRepository.deleteById(id);
    }
    
    @Override
    public void delete(Product product) {
        log.debug("Deleting product: {}", product.getSku());
        productRepository.delete(product);
    }
}
