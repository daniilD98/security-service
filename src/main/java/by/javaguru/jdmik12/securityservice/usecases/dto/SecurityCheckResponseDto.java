package by.javaguru.jdmik12.securityservice.usecases.dto;

public record SecurityCheckResponseDto(
        Long id,
        Long requestId,
        Boolean passed
) {}
