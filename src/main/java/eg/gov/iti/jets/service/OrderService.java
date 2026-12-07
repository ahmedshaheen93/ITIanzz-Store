package eg.gov.iti.jets.service;

import eg.gov.iti.jets.exception.ProductQuantityLimitExceeded;
import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Order;
import eg.gov.iti.jets.model.dto.UserDto;

import java.util.Map;

public interface OrderService {

    /**
     * @param quantities product id to requested quantity
     */
    Order createOrder(UserDto user, Map<Long, Integer> quantities) throws UserBalanceViolation
            , ProductQuantityLimitExceeded, UserNotFoundException;

    Order findById(Long id);
}
