package eg.gov.iti.jets.service.impl;

import eg.gov.iti.jets.model.ScratchCard;
import eg.gov.iti.jets.repository.ScratchCardRepository;
import eg.gov.iti.jets.repository.impl.ScratchCardRepositoryImpl;
import eg.gov.iti.jets.service.ScratchCardService;

import java.security.SecureRandom;
import java.util.Objects;

public class ScratchCardServiceImpl implements ScratchCardService {
    ScratchCardRepository scratchCardRepository = ScratchCardRepositoryImpl.getInstance();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static ScratchCardServiceImpl instance;

    @Override
    public ScratchCard checkScratchCardWithNumber(String cardNumber) {
        ScratchCard card = scratchCardRepository.findByNumberAndValid(cardNumber, true);
        return card;
    }

    @Override
    public ScratchCard updateScratchCard(ScratchCard scratchCard) {
        return scratchCardRepository.update(scratchCard);
    }

    @Override
    public ScratchCard create(Double amount) {
        ScratchCard card = new ScratchCard();
        card.setValid(true);
        card.setCardAmount(amount);
        card.setCardNumber(createRandomNumber());
        card = scratchCardRepository.save(card);
        return card;
    }

    public static synchronized ScratchCardServiceImpl getInstance() {
        return instance = Objects.requireNonNullElseGet(instance, ScratchCardServiceImpl::new);
    }

    @Override
    public Double redeem(String cardNumber, Long userId) {
        return scratchCardRepository.redeem(cardNumber, userId);
    }

    /**
     * 128 random bits, hex encoded. Card numbers act as bearer secrets in the
     * emailed link, so they must not be guessable.
     */
    private String createRandomNumber() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        StringBuilder number = new StringBuilder(32);
        for (byte b : bytes) {
            number.append(String.format("%02x", b));
        }
        return number.toString();
    }
}
