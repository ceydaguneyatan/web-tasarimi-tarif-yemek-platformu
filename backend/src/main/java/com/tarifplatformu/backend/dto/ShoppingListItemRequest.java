package com.tarifplatformu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ShoppingListItemRequest(
        @NotBlank(message = "Ürün adı zorunludur")
        @Size(max = 120, message = "Ürün adı en fazla 120 karakter olabilir")
        String itemName,

        @NotNull(message = "Miktar zorunludur")
        @Positive(message = "Miktar 0'dan büyük olmalıdır")
        Double amount,

        @NotBlank(message = "Birim zorunludur")
        @Size(max = 30, message = "Birim en fazla 30 karakter olabilir")
        String unit
) {}