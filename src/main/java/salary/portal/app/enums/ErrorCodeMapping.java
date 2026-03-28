package salary.portal.app.enums;

import org.springframework.http.HttpStatus;
import salary.portal.app.constants.ErrorCodeConstant;

public enum ErrorCodeMapping {
    
    PRODUCT_NOT_FOUND(ErrorCodeConstant.PRODUCT_NOT_FOUND, HttpStatus.NOT_FOUND),
    PRODUCT_WITH_SKU_NOT_FOUND(ErrorCodeConstant.PRODUCT_WITH_SKU_NOT_FOUND, HttpStatus.NOT_FOUND),
    PRODUCT_ALREADY_EXISTS(ErrorCodeConstant.PRODUCT_ALREADY_EXISTS, HttpStatus.CONFLICT),
    INVALID_PRODUCT_DATA(ErrorCodeConstant.INVALID_PRODUCT_DATA, HttpStatus.BAD_REQUEST),
    INSUFFICIENT_STOCK(ErrorCodeConstant.INSUFFICIENT_STOCK, HttpStatus.BAD_REQUEST),
    INVALID_CATEGORY(ErrorCodeConstant.INVALID_CATEGORY, HttpStatus.BAD_REQUEST),
    PRODUCT_CREATION_FAILED(ErrorCodeConstant.PRODUCT_CREATION_FAILED, HttpStatus.INTERNAL_SERVER_ERROR),
    PRODUCT_UPDATE_FAILED(ErrorCodeConstant.PRODUCT_UPDATE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR),
    PRODUCT_DELETION_FAILED(ErrorCodeConstant.PRODUCT_DELETION_FAILED, HttpStatus.INTERNAL_SERVER_ERROR),
    STOCK_UPDATE_FAILED(ErrorCodeConstant.STOCK_UPDATE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
    
    private final String errorCode;
    private final HttpStatus httpStatus;
    
    ErrorCodeMapping(String errorCode, HttpStatus httpStatus) {
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
    
    public static HttpStatus getHttpStatusByErrorCode(String errorCode) {
        for (ErrorCodeMapping mapping : values()) {
            if (mapping.errorCode.equals(errorCode)) {
                return mapping.httpStatus;
            }
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
