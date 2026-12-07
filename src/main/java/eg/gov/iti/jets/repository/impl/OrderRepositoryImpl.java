package eg.gov.iti.jets.repository.impl;

import eg.gov.iti.jets.exception.ProductQuantityLimitExceeded;
import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.*;
import eg.gov.iti.jets.repository.OrderRepository;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class OrderRepositoryImpl extends CrudImpl<Order, Long> implements OrderRepository {
    private static OrderRepositoryImpl instance;

    private OrderRepositoryImpl() {
    }

    public static synchronized OrderRepositoryImpl getInstance() {
        return Objects.requireNonNullElseGet(instance, () -> {
            instance = new OrderRepositoryImpl();
            return instance;
        });
    }

    @Override
    public Order createOrder(Long userId, Map<Long, Integer> quantities)
            throws UserBalanceViolation, ProductQuantityLimitExceeded, UserNotFoundException {
        EntityManager entityManager = getEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try {
            User user = entityManager.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null) {
                throw new UserNotFoundException("user not found");
            }
            // lock products in a stable order (sorted by id) to avoid deadlocks
            List<Purchase> purchases = new ArrayList<>();
            double orderTotal = 0;
            for (Map.Entry<Long, Integer> entry : new TreeMap<>(quantities).entrySet()) {
                int quantity = entry.getValue();
                if (quantity <= 0) {
                    throw new ProductQuantityLimitExceeded("quantity must be greater than zero");
                }
                Product product = entityManager.find(Product.class, entry.getKey(), LockModeType.PESSIMISTIC_WRITE);
                if (product == null || product.isDeleted()) {
                    throw new ProductQuantityLimitExceeded("product " + entry.getKey() + " is not available");
                }
                if (product.getQuantity() < quantity) {
                    throw new ProductQuantityLimitExceeded();
                }
                Purchase purchase = new Purchase();
                purchase.setProduct(product);
                purchase.setQuantity(quantity);
                purchase.setProductBuyPrice(product.getSellPrice());
                purchases.add(purchase);
                orderTotal += product.getSellPrice() * quantity;
            }
            if (purchases.isEmpty()) {
                throw new ProductQuantityLimitExceeded("the order is empty");
            }
            if (user.getBalance() < orderTotal) {
                throw new UserBalanceViolation();
            }

            Order order = new Order();
            order.setOrderTimestamp(LocalDateTime.now());
            user.addOrder(order);
            user.setBalance(user.getBalance() - orderTotal);
            entityManager.persist(order);
            for (Purchase purchase : purchases) {
                Product product = purchase.getProduct();
                product.setQuantity(product.getQuantity() - purchase.getQuantity());
                purchase.setOrderProductId(createOrderProductId(order, product));
                entityManager.persist(purchase);
                order.getPurchases().add(purchase);
            }
            transaction.commit();
            return order;
        } catch (UserBalanceViolation | ProductQuantityLimitExceeded | UserNotFoundException | RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }

    private OrderProductId createOrderProductId(Order order, Product product) {
        OrderProductId orderProductId = new OrderProductId();
        orderProductId.setOrderId(order.getOrderId());
        orderProductId.setProductId(product.getProductId());
        return orderProductId;
    }
}
