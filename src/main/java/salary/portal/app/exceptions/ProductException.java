package salary.portal.app.exceptions;

import salary.portal.app.constants.ErrorCodeConstant;
import salary.portal.app.constants.ErrorMessageConstant;

public class ProductException extends RuntimeException {
    
    private final String statusCode;
    private final String statusMessage;
    
    public ProductException(String statusCode, String statusMessage) {
        super(statusMessage);
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }
    
    public ProductException(String statusCode, String statusMessage, Throwable cause) {
        super(statusMessage, cause);
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }
    
    public static ProductException notFound(Long id) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_NOT_FOUND,
            String.format(ErrorMessageConstant.PRODUCT_NOT_FOUND, id)
        );
    }
    
    public static ProductException notFoundBySku(String sku) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_WITH_SKU_NOT_FOUND,
            String.format(ErrorMessageConstant.PRODUCT_WITH_SKU_NOT_FOUND, sku)
        );
    }
    
    public static ProductException alreadyExists(String sku) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_ALREADY_EXISTS,
            String.format(ErrorMessageConstant.PRODUCT_ALREADY_EXISTS, sku)
        );
    }
    
    public static ProductException invalidData() {
        return new ProductException(
            ErrorCodeConstant.INVALID_PRODUCT_DATA,
            ErrorMessageConstant.INVALID_PRODUCT_DATA
        );
    }
    
    public static ProductException insufficientStock(Long id, Integer available, Integer requested) {
        return new ProductException(
            ErrorCodeConstant.INSUFFICIENT_STOCK,
            String.format(ErrorMessageConstant.INSUFFICIENT_STOCK, id, available, requested)
        );
    }
    
    public static ProductException invalidCategory(String category) {
        return new ProductException(
            ErrorCodeConstant.INVALID_CATEGORY,
            String.format(ErrorMessageConstant.INVALID_CATEGORY, category)
        );
    }
    
    public static ProductException creationFailed(Throwable cause) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_CREATION_FAILED,
            ErrorMessageConstant.PRODUCT_CREATION_FAILED,
            cause
        );
    }
    
    public static ProductException updateFailed(Long id, Throwable cause) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_UPDATE_FAILED,
            String.format(ErrorMessageConstant.PRODUCT_UPDATE_FAILED),
            cause
        );
    }
    
    public static ProductException deletionFailed(Long id, Throwable cause) {
        return new ProductException(
            ErrorCodeConstant.PRODUCT_DELETION_FAILED,
            String.format(ErrorMessageConstant.PRODUCT_DELETION_FAILED),
            cause
        );
    }
    
    public static ProductException stockUpdateFailed(Long id, Throwable cause) {
        return new ProductException(
            ErrorCodeConstant.STOCK_UPDATE_FAILED,
            String.format(ErrorMessageConstant.STOCK_UPDATE_FAILED, id),
            cause
        );
    }
    
    public String getStatusCode() {
        return statusCode;
    }
    
    public String getStatusMessage() {
        return statusMessage;
    }
}
