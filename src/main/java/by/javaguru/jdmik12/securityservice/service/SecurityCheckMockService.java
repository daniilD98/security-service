package by.javaguru.jdmik12.securityservice.service;

import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckRequestDto;
import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckResponseDto;

public interface SecurityCheckMockService {
    SecurityCheckResponseDto mockSecurityCheck(SecurityCheckRequestDto request);
}
