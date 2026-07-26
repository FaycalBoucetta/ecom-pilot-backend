package com.ecompilot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class EditOrderRequest {

    @NotBlank(message = "Client name is required")
    @Size(min = 3, message = "Client name must be at least 3 characters")
    private String clientName;

    @NotBlank(message = "Client phone is required")
    @Pattern(regexp = "^(05|06|07)[0-9]{8}$", message = "Phone must be in Algerian format (05XX, 06XX, 07XX followed by 8 digits)")
    private String clientPhone;

    @Size(max = 300, message = "Address must not exceed 300 characters")
    private String clientAddress;

    @NotBlank(message = "Wilaya is required")
    private String wilaya;

    private String commune;

    @NotBlank(message = "Delivery type is required (DOMICILE or STOP_DESK)")
    private String deliveryType;

    @NotNull(message = "Delivery price is required")
    @Min(value = 0, message = "Delivery price cannot be negative")
    private BigDecimal deliveryPrice;

    private String deliveryPartner;

    private String deliveryNotes;

    @Size(max = 500, message = "Internal note must not exceed 500 characters")
    private String internalNote;

    private Boolean forceConfirm; // if true, transition to CONFIRMED

    @NotNull(message = "Line items cannot be null")
    @Size(min = 1, message = "Order must have at least 1 line item")
    @Valid
    private List<EditLineItemDto> lineItems;

    @Data
    public static class EditLineItemDto {
        @NotNull(message = "Product ID is required")
        private Long productId;

        private Long variantId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        @NotNull(message = "Unit selling price is required")
        @Min(value = 0, message = "Unit selling price cannot be negative")
        private BigDecimal unitSellingPrice;
    }
}
