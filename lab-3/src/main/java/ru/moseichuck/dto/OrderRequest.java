package ru.moseichuck.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotBlank @Size(max = 255) String customerName,
        @NotNull Double amount
) {
}
