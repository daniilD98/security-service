package by.javaguru.jdmik12.securityservice.service;

import by.javaguru.jdmik12.common.security.message.command.CheckSecurityCommand;
import by.javaguru.jdmik12.common.security.message.event.CheckSecurityEvent;

public interface SecurityCheckMockService {
    CheckSecurityEvent mockSecurityCheck(CheckSecurityCommand command);
}
