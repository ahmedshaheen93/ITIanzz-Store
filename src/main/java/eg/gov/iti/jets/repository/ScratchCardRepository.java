package eg.gov.iti.jets.repository;

import eg.gov.iti.jets.model.ScratchCard;

public interface ScratchCardRepository extends Crud<ScratchCard, Long> {
    ScratchCard findByNumberAndValid(String cardNumber, Boolean valid);

    /**
     * Atomically redeems a valid card for the user who requested it: locks the card
     * and the user, adds the amount to the balance and invalidates the card.
     *
     * @return the user's new balance, or null if the card is unknown, already used,
     * or was requested by a different user
     */
    Double redeem(String cardNumber, Long userId);
}
