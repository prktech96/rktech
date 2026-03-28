package salary.portal.app.constants;

public final class ErrorMessageConstant {
    
    private ErrorMessageConstant() {}
    
    public static final String PRODUCT_NOT_FOUND = "Product not found with id: %d";
    public static final String PRODUCT_WITH_SKU_NOT_FOUND = "Product not found with SKU: %s";
    public static final String PRODUCT_ALREADY_EXISTS = "Product already exists with SKU: %s";
    public static final String INVALID_PRODUCT_DATA = "Invalid product data provided";
    public static final String INSUFFICIENT_STOCK = "Insufficient stock for product id: %d. Available: %d, Requested: %d";
    public static final String INVALID_CATEGORY = "Invalid product category: %s";
    public static final String PRODUCT_CREATION_FAILED = "Failed to create product";
    public static final String PRODUCT_UPDATE_FAILED = "Failed to update product";
    public static final String PRODUCT_DELETION_FAILED = "Failed to delete product";
    public static final String STOCK_UPDATE_FAILED = "Failed to update stock for product id: %d";
}
