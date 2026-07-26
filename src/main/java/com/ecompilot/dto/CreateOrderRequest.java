package com.ecompilot.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {

    @NotBlank(message = "Le nom est requis (minimum 3 caractères)")
    @Size(min = 3, message = "Le nom est requis (minimum 3 caractères)")
    private String clientName;

    @NotBlank(message = "Numéro invalide — format attendu: 05XX XX XX XX")
    @Pattern(regexp = "^(05|06|07)[0-9]{8}$", message = "Numéro invalide — format attendu: 05XX XX XX XX")
    private String clientPhone;

    @NotBlank(message = "Veuillez sélectionner une wilaya")
    private String wilaya;

    private String commune;
    
    @Size(max = 300)
    private String clientAddress;

    private String deliveryType; // DOMICILE, STOP_DESK
    
    private String deliveryPartner;

    @Min(value = 0, message = "Le prix de livraison ne peut pas être négatif")
    private BigDecimal deliveryPrice;

    @Size(max = 200)
    private String deliveryNotes;

    private String sourceChannel;

    private Long assignedAgentId;

    @Size(max = 500)
    private String internalNote;

    private String initialSubStatus; // new, confirmed, etc.

    @NotEmpty(message = "Ajoutez au moins un produit à la commande")
    private List<CreateLineItemDto> lineItems;

    @Data
    public static class CreateLineItemDto {
        @NotNull(message = "Sélectionnez un produit pour cette ligne")
        private Long productId;

        private Long variantId;

        @Min(value = 1, message = "La quantité doit être au moins 1")
        private int quantity;

        @Min(value = 0, message = "Le prix ne peut pas être négatif")
        private BigDecimal unitSellingPrice;

        private BigDecimal unitPurchasePrice;
    }
}
