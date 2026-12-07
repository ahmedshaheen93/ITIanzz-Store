package eg.gov.iti.jets.config;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Holds the application wide {@link EntityManagerFactory} and hands out one
 * {@link EntityManager} per thread. An EntityManager is not thread safe, so each
 * request thread gets its own instance, which {@link EntityManagerFilter} closes
 * when the request finishes.
 */
public class ConnectionToDB {
    private static final Logger logger = Logger.getLogger(ConnectionToDB.class.getName());
    private static ConnectionToDB instance;
    private static EntityManagerFactory entityManagerFactory;
    private static final ThreadLocal<EntityManager> CURRENT = new ThreadLocal<>();

    private ConnectionToDB() {
        entityManagerFactory = createWithRetry();
    }

    /**
     * The database may still be starting (e.g. in Docker), so retry instead of
     * failing the whole deployment on the first refused connection.
     * ITI_STORE_DB_RETRIES sets the number of attempts (default 12, 5s apart).
     */
    private static EntityManagerFactory createWithRetry() {
        int attempts = parsePositiveInt(System.getenv("ITI_STORE_DB_RETRIES"), 12);
        for (int attempt = 1; ; attempt++) {
            try {
                return Persistence.createEntityManagerFactory("iti.store", overridesFromEnvironment());
            } catch (RuntimeException e) {
                if (attempt >= attempts) {
                    throw e;
                }
                logger.warning("Database not reachable (attempt " + attempt + "/" + attempts + "): "
                        + rootMessage(e) + " - retrying in 5s");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private static String rootMessage(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getClass().getSimpleName() + ": " + root.getMessage();
    }

    private static int parsePositiveInt(String value, int defaultValue) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Lets deployments (e.g. Docker) override persistence.xml without rebuilding:
     * ITI_STORE_DB_URL, ITI_STORE_DB_USER, ITI_STORE_DB_PASSWORD and
     * ITI_STORE_DDL_AUTO (hibernate.hbm2ddl.auto). Unset variables keep the
     * values from persistence.xml.
     */
    private static Map<String, String> overridesFromEnvironment() {
        Map<String, String> overrides = new HashMap<>();
        putIfSet(overrides, "javax.persistence.jdbc.url", "ITI_STORE_DB_URL");
        putIfSet(overrides, "javax.persistence.jdbc.user", "ITI_STORE_DB_USER");
        putIfSet(overrides, "javax.persistence.jdbc.password", "ITI_STORE_DB_PASSWORD");
        putIfSet(overrides, "hibernate.hbm2ddl.auto", "ITI_STORE_DDL_AUTO");
        return overrides;
    }

    private static void putIfSet(Map<String, String> overrides, String property, String variable) {
        String value = System.getenv(variable);
        if (value != null && !value.isBlank()) {
            overrides.put(property, value);
        }
    }

    public static synchronized ConnectionToDB getInstance() {
        return instance = Objects.requireNonNullElseGet(instance, ConnectionToDB::new);
    }

    public static synchronized void close() {
        closeCurrentEntityManager();
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
        instance = null;
    }

    /**
     * Closes the EntityManager bound to the calling thread, rolling back any
     * transaction left open by a failed operation.
     */
    public static void closeCurrentEntityManager() {
        EntityManager entityManager = CURRENT.get();
        CURRENT.remove();
        if (entityManager != null && entityManager.isOpen()) {
            EntityTransaction transaction = entityManager.getTransaction();
            if (transaction.isActive()) {
                transaction.rollback();
            }
            entityManager.close();
        }
    }

    public EntityManager getEntityManager() {
        EntityManager entityManager = CURRENT.get();
        if (entityManager == null || !entityManager.isOpen()) {
            entityManager = entityManagerFactory.createEntityManager();
            CURRENT.set(entityManager);
        }
        return entityManager;
    }

    /**
     * Runs the given work inside a transaction on the current thread's
     * EntityManager. The transaction is rolled back if the work throws.
     */
    public <T> T inTransaction(Supplier<T> work) {
        EntityTransaction transaction = getEntityManager().getTransaction();
        transaction.begin();
        try {
            T result = work.get();
            transaction.commit();
            return result;
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }
}
