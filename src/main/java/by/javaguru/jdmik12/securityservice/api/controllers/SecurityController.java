package by.javaguru.jdmik12.securityservice.api.controllers;

import by.javaguru.jdmik12.securityservice.service.SecurityCheckMockService;
import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckRequestDto;
import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Контроллер проверки безопасности", description = "Mock-сервис для проверки сотрудников")
@RestController
@RequestMapping("/api/v1/security")
@RequiredArgsConstructor
@Slf4j
public class SecurityController {

    private final SecurityCheckMockService securityCheckMockService;

    @Operation(
            summary = "Проверить безопасность",
            description = "Проверить сотрудника на безопасность для релокации. Mock-сервис имитирует проверку."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Проверка безопасности завершена"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Невалидные данные запроса"
            )
    })
    @PostMapping("/check")
    public ResponseEntity<SecurityCheckResponseDto> createSecurityCheck(
            @Valid @RequestBody SecurityCheckRequestDto request) {

        log.debug("Получен запрос на проверку безопасности: {}", request);
        SecurityCheckResponseDto response = securityCheckMockService.mockSecurityCheck(request);
        log.debug("Сгенерирован ответ по проверке безопасности: {}", response);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}