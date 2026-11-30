package com.tarifplatformu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ShoppingListItemRequest(
        @NotBlank(message = "Ürün adı zorunludur") String itemName,
        @NotNull(message = "Miktar zorunludur") @Positive(message = "Miktar 0'dan büyük olmalıdır") Double amount,
        @NotBlank(message = "Birim zorunludur") String unit
) {}