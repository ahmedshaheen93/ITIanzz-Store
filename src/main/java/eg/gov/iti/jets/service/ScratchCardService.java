package eg.gov.iti.jets.service;

import eg.gov.iti.jets.model.ScratchCard;

public interface ScratchCardService {
    ScratchCard checkScratchCardWithNumber(String cardNumber);

    ScratchCard updateScratchCard(ScratchCard scratchCard);

    ScratchCard create(Double amount);

    /**
     * @return the user's new balance, or null if the card cannot be redeemed by this user
     */
    Double redeem(String cardNumber, Long userId);
}
