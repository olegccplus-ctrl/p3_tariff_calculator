package ru.fastdelivery.presentation.api.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "Данные для расчета стоимости доставки")
public record CalculatePackagesRequest(
    @NotEmpty List<@Valid @NotNull CargoPackage> packages,
    @Schema(description = "Трехбуквенный код валюты", example = "RUB")
        @NotBlank
        @JsonAlias({"currencyName", "currancyName"})
        String currencyCode,
    @Valid @NotNull DeliveryPoint departure,
    @Valid @NotNull DeliveryPoint destination) {}
