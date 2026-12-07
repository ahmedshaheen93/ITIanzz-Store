package eg.gov.iti.jets.repository.impl;

import eg.gov.iti.jets.model.ScratchCard;
import eg.gov.iti.jets.model.ScratchCardRequest;
import eg.gov.iti.jets.model.User;
import eg.gov.iti.jets.repository.ScratchCardRepository;

import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.NoResultException;
import java.util.List;
import java.util.Objects;

public class ScratchCardRepositoryImpl extends CrudImpl<ScratchCard, Long> implements ScratchCardRepository {
    private static ScratchCardRepositoryImpl instance;

    private ScratchCardRepositoryImpl() {
    }

    public static synchronized ScratchCardRepositoryImpl getInstance() {
        return instance = Objects.requireNonNullElseGet(instance, ScratchCardRepositoryImpl::new);
    }

    @Override
    public ScratchCard findByNumberAndValid(String cardNumber, Boolean valid) {
        ScratchCard card = null;
        try {
            card = (ScratchCard) getEntityManager()
                    .createNamedQuery("ScratchCard.findByNumberAndValid")
                    .setParameter("cardNumber", cardNumber)
                    .setParameter("valid", valid).getSingleResult();
        } catch (NoResultException e) {
            e.printStackTrace();
        }
        return card;
    }

    @Override
    public Double redeem(String cardNumber, Long userId) {
        if (cardNumber == null || userId == null) {
            return null;
        }
        return inTransaction(() -> {
            EntityManager entityManager = getEntityManager();
            List<ScratchCard> cards = entityManager
                    .createNamedQuery("ScratchCard.findByNumberAndValid", ScratchCard.class)
                    .setParameter("cardNumber", cardNumber)
                    .setParameter("valid", true)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getResultList();
            if (cards.size() != 1) {
                return null;
            }
            ScratchCard card = cards.get(0);
            List<ScratchCardRequest> requests = entityManager
                    .createNamedQuery("ScratchCardRequest.findByScratchCard", ScratchCardRequest.class)
                    .setParameter("scratchCard", card)
                    .getResultList();
            if (requests.size() != 1 || !userId.equals(requests.get(0).getUser().getUserId())) {
                return null;
            }
            User user = entityManager.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null) {
                return null;
            }
            user.setBalance(user.getBalance() + card.getCardAmount());
            card.setValid(false);
            return user.getBalance();
        });
    }
}
