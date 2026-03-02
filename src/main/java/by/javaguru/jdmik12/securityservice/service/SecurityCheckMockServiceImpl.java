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
        log.info("Processing security check for requestId: {}, name: {}, surname: {}",
                command.requestId(), command.name(), command.surname());

        try {
            Thread.sleep(100);

            boolean passed = random.nextInt(10) < 5;

            Long mockId = random.nextLong(1000) + 1;

            log.info("Security check result for requestId {}: {}",
                    command.requestId(), passed ? "PASSED" : "FAILED");

            return CheckSecurityEvent.builder()
                    .withId(mockId)
                    .withRequestId(command.requestId())
                    .withIsPassed(passed)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while processing security check for requestId: {}",
                    command.requestId(), e);

            return CheckSecurityEvent.builder()
                    .withId(command.requestId())
                    .withRequestId(command.requestId())
                    .withIsPassed(false)
                    .build();

        } catch (Exception e) {
            log.error("Error processing security check for requestId: {}",
                    command.requestId(), e);

            return CheckSecurityEvent.builder()
                    .withId(command.requestId())
                    .withRequestId(command.requestId())
                    .withIsPassed(false)
                    .build();
        }
    }
}