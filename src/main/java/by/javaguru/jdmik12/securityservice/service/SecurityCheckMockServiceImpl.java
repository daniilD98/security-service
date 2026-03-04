package by.javaguru.jdmik12.securityservice.service;

import by.javaguru.jdmik12.common.security.message.command.CheckSecurityCommand;
import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Random;

@Slf4j
@Service
public class SecurityCheckMockServiceImpl implements SecurityCheckMockService {

    private final Random random = new Random();

    @Override
    public CheckSecurityEvent mockSecurityCheck(CheckSecurityCommand command) {
        Long requestId = command.requestId();
        String name = command.name();
        String surname = command.surname();

        log.info("Processing security check for requestId: {}, name: {}, surname: {}",
                requestId, name, surname);

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while processing security check for requestId: {}", requestId, e);

            return CheckSecurityEvent.builder()
                    .withId(requestId)
                    .withRequestId(requestId)
                    .withIsPassed(false)
                    .build();
        }

        boolean passed = random.nextInt(10) < 5;
        Long mockId = random.nextLong(1000) + 1;

        log.info("Security check result for requestId {}: {}",
                requestId, passed ? "PASSED" : "FAILED");

        return CheckSecurityEvent.builder()
                .withId(mockId)
                .withRequestId(requestId)
                .withIsPassed(passed)
                .build();
    }
}