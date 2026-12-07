package eg.gov.iti.jets.service.impl;

import eg.gov.iti.jets.exception.ProductQuantityLimitExceeded;
import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Order;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.repository.OrderRepository;
import eg.gov.iti.jets.repository.impl.OrderRepositoryImpl;
import eg.gov.iti.jets.service.OrderService;

import java.util.Map;
import java.util.Objects;

public class OrderServiceImpl implements OrderService {
    private static OrderServiceImpl instance;
    private OrderRepository orderRepository;

    protected OrderServiceImpl() {
        orderRepository = OrderRepositoryImpl.getInstance();
    }

    public static synchronized OrderServiceImpl getInstance() {
        return Objects.requireNonNullElseGet(instance,
                () -> {
                    instance = new OrderServiceImpl();
                    return instance;
                });
    }

    /**
     * Balance and stock are checked inside the repository against locked database
     * rows, never against the (possibly stale) session copy of the user.
     */
    @Override
    public Order createOrder(UserDto userDto, Map<Long, Integer> quantities)
            throws UserBalanceViolation, ProductQuantityLimitExceeded, UserNotFoundException {
        return orderRepository.createOrder(userDto.getUserId(), quantities);
    }

    @Override
    public Order findById(Long id) {
        return orderRepository.findById(id);
    }
}
