package by.javaguru.jdmik12.securityservice.usecases.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record SecurityCheckRequestDto(
        @NotNull @Positive Long requestId,
        @NotBlank String type,
        @NotBlank String name,
        @NotBlank String surname,
        @NotNull UUID cvUuid
) {}
