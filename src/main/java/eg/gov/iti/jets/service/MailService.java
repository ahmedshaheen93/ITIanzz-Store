package eg.gov.iti.jets.service;

import eg.gov.iti.jets.model.ScratchCard;
import eg.gov.iti.jets.model.dto.UserDto;

public interface MailService {

    /**
     * @param baseUrl the application's base URL, e.g. {@code https://host/iti-store}
     */
    boolean sendScratchCardMail(UserDto user, ScratchCard scratchCard, String baseUrl);

    /**
     * Sends a one-time link the user opens to choose a new password.
     */
    boolean sendPasswordResetMail(UserDto user, String resetLink);
}
