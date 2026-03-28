package salary.portal.app.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import salary.portal.app.dto.ProductDTO;
import salary.portal.app.entities.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    
    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "category", source = "category", qualifiedByName = "dtoToEntityCategory")
    Product toEntity(ProductDTO productDTO);
    
    @Mapping(target = "category", source = "category", qualifiedByName = "entityToDtoCategory")
    ProductDTO toDTO(Product product);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "category", source = "category", qualifiedByName = "dtoToEntityCategory")
    void updateEntity(ProductDTO productDTO, @MappingTarget Product product);
    
    @Named("dtoToEntityCategory")
    default Product.ProductCategory dtoToEntityCategory(ProductDTO.ProductCategory category) {
        if (category == null) {
            return null;
        }
        return Product.ProductCategory.valueOf(category.name());
    }
    
    @Named("entityToDtoCategory")
    default ProductDTO.ProductCategory entityToDtoCategory(Product.ProductCategory category) {
        if (category == null) {
            return null;
        }
        return ProductDTO.ProductCategory.valueOf(category.name());
    }
}
