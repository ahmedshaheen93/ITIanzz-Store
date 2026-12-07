package eg.gov.iti.jets.repository;

import eg.gov.iti.jets.exception.ProductQuantityLimitExceeded;
import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Order;

import java.util.Map;

public interface OrderRepository extends Crud<Order, Long> {

    /**
     * Creates an order atomically. The user row and every product row are locked,
     * the balance and stock are checked against the database (not a cached copy),
     * and the whole order is rolled back if any check fails.
     *
     * @param userId     the buyer
     * @param quantities product id to requested quantity (all quantities must be positive)
     */
    Order createOrder(Long userId, Map<Long, Integer> quantities)
            throws UserBalanceViolation, ProductQuantityLimitExceeded, UserNotFoundException;
}
