package salary.portal.app.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import salary.portal.app.dao.ProductDao;
import salary.portal.app.dto.ProductDTO;
import salary.portal.app.entities.Product;
import salary.portal.app.exceptions.ProductException;
import salary.portal.app.mappers.ProductMapper;
import salary.portal.app.service.ProductService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {
    
    private final ProductDao productDao;
    private final ProductMapper productMapper;
    
    @Override
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductById(Long id) {
        log.info("Fetching product by id: {}", id);
        return productDao.findById(id)
                .map(productMapper::toDTO);
    }
    
    @Override
    @Cacheable(value = "products", key = "#sku")
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductBySku(String sku) {
        log.info("Fetching product by SKU: {}", sku);
        return productDao.findBySku(sku)
                .map(productMapper::toDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByFilters(String name, ProductDTO.ProductCategory category, 
                                                 Boolean active, Pageable pageable) {
        log.info("Fetching products with filters - name: {}, category: {}, active: {}", name, category, active);
        Product.ProductCategory entityCategory = category != null ? 
                Product.ProductCategory.valueOf(category.name()) : null;
        
        // Add wildcards to name parameter for LIKE operation
        String searchName = name != null && !name.trim().isEmpty() ? "%" + name + "%" : null;
        
        return productDao.findByFilters(searchName, entityCategory, active, pageable)
                .map(productMapper::toDTO);
    }
    
    @Override
    @Cacheable(value = "allProducts")
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllActiveProducts() {
        log.info("Fetching all active products");
        return productDao.findByActiveTrue().stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts(Integer threshold) {
        log.info("Fetching low stock products with threshold: {}", threshold);
        return productDao.findByStockQuantityLessThanAndActiveTrue(threshold).stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @CacheEvict(value = {"products", "allProducts"}, allEntries = true)
    public ProductDTO createProduct(ProductDTO productDTO) {
        log.info("Creating new product with SKU: {}", productDTO.getSku());
        
        try {
            if (productDao.existsBySku(productDTO.getSku())) {
                throw ProductException.alreadyExists(productDTO.getSku());
            }
            
            Product product = productMapper.toEntity(productDTO);
            Product savedProduct = productDao.save(product);
            log.info("Successfully created product with id: {}", savedProduct.getId());
            return productMapper.toDTO(savedProduct);
            
        } catch (ProductException e) {
            throw e;
        } catch (Exception e) {
            throw ProductException.creationFailed(e);
        }
    }
    
    @Override
    @CachePut(value = "products", key = "#id")
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        log.info("Updating product with id: {}", id);
        
        try {
            Product existingProduct = productDao.findById(id)
                    .orElseThrow(() -> ProductException.notFound(id));
            
            if (!existingProduct.getSku().equals(productDTO.getSku()) && 
                productDao.existsBySku(productDTO.getSku())) {
                throw ProductException.alreadyExists(productDTO.getSku());
            }
            
            productMapper.updateEntity(productDTO, existingProduct);
            Product updatedProduct = productDao.update(existingProduct);
            log.info("Successfully updated product with id: {}", updatedProduct.getId());
            return productMapper.toDTO(updatedProduct);
            
        } catch (ProductException e) {
            throw e;
        } catch (Exception e) {
            throw ProductException.updateFailed(id, e);
        }
    }
    
    @Override
    @CachePut(value = "products", key = "#id")
    public ProductDTO updateStock(Long id, Integer quantity) {
        log.info("Updating stock for product id: {} with quantity: {}", id, quantity);
        
        try {
            Product product = productDao.findById(id)
                    .orElseThrow(() -> ProductException.notFound(id));
            
            if (quantity < 0) {
                throw ProductException.insufficientStock(id, product.getStockQuantity(), quantity);
            }
            
            product.setStockQuantity(quantity);
            Product updatedProduct = productDao.update(product);
            log.info("Successfully updated stock for product id: {}", id);
            return productMapper.toDTO(updatedProduct);
            
        } catch (ProductException e) {
            throw e;
        } catch (Exception e) {
            throw ProductException.stockUpdateFailed(id, e);
        }
    }
    
    @Override
    @CacheEvict(value = {"products", "allProducts"}, allEntries = true)
    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        
        try {
            Product product = productDao.findById(id)
                    .orElseThrow(() -> ProductException.notFound(id));
            
            productDao.delete(product);
            log.info("Successfully deleted product with id: {}", id);
            
        } catch (ProductException e) {
            throw e;
        } catch (Exception e) {
            throw ProductException.deletionFailed(id, e);
        }
    }
}
