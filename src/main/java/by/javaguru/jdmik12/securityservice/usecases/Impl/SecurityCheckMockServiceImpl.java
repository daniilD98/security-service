package by.javaguru.jdmik12.securityservice.usecases.Impl;

import by.javaguru.jdmik12.securityservice.service.SecurityCheckMockService;
import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckRequestDto;
import by.javaguru.jdmik12.securityservice.usecases.dto.SecurityCheckResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class SecurityCheckMockServiceImpl implements SecurityCheckMockService {

    @Override
    public SecurityCheckResponseDto mockSecurityCheck(SecurityCheckRequestDto request) {
        log.info("Processing security check for requestId: {}", request.requestId());

        try {

            Long mockId = ThreadLocalRandom.current().nextLong(1, 1000);

            return new SecurityCheckResponseDto(
                    mockId,
                    request.requestId(),
                    true
            );

        } catch (Exception e) {
            log.error("Security service 5xx error, returning failed response", e);

            return new SecurityCheckResponseDto(
                    -1L,
                    request.requestId(),
                    false
            );
        }
    }
}