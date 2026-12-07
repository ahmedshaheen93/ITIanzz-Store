package eg.gov.iti.jets.service.impl;

import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Address;
import eg.gov.iti.jets.model.Role;
import eg.gov.iti.jets.model.User;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.repository.UserRepository;
import eg.gov.iti.jets.repository.impl.ImageRepositoryImpl;
import eg.gov.iti.jets.repository.impl.UserRepositoryImpl;
import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.utilty.RandomPassword;
import eg.gov.iti.jets.utilty.SignedToken;
import eg.gov.iti.jets.utilty.UserMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;

import javax.persistence.NoResultException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class UserServiceImpl implements UserService {

    private static final Logger logger = Logger.getLogger(UserServiceImpl.class.getName());
    public static final int LOGIN_TOKEN_SECONDS = 60 * 60 * 24 * 60;
    private static final int RESET_TOKEN_SECONDS = 60 * 60;
    private static UserServiceImpl instance;
    private UserRepository userRepository;

    protected UserServiceImpl() {
        userRepository = UserRepositoryImpl.getInstance();
    }

    public static synchronized UserServiceImpl getInstance() {
        return instance = Objects.requireNonNullElseGet(instance, UserServiceImpl::new);
    }

    @Override
    public UserDto register(UserDto userDto, String password) {
        String hashpw = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = UserMapper.mapUser(userDto, hashpw);
        user = userRepository.update(user);
        return UserMapper.mapUser(user);
    }

    /**
     * Writes the whole DTO (including balance and role) to the database. Only for
     * trusted internal callers such as creating the default admin; user facing
     * profile edits must go through {@link #updateProfile}.
     */
    @Override
    public UserDto update(UserDto userDto, String password) {
        //hashing the password before store it in db
        String hashpw = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = UserMapper.mapUser(userDto, hashpw);
        user = userRepository.update(user);
        return UserMapper.mapUser(user);
    }

    @Override
    public UserDto updateUserRole(String email, Role role) {
        UserDto userDto = null;
        User user = userRepository.updateUserRole(email, role);
        if (user != null) {
            userDto = UserMapper.mapUser(user);
        }
        return userDto;
    }

    @Override
    public UserDto login(String email, String password) throws UserNotFoundException {
        UserDto userDto = null;
        try {
            User user = userRepository.findByEmail(email);
            boolean validPass = password != null && user.getPassword() != null
                    && user.getPassword().startsWith("$2")
                    && BCrypt.checkpw(password, user.getPassword());
            if (validPass) {
                userDto = UserMapper.mapUser(user);
            }

        } catch (NoResultException e) {
            e.printStackTrace();
            throw new UserNotFoundException(String.format("%s not found on the database or " +
                    "incorrect password", email));
        }
        return userDto;
    }

    @Override
    public Double addUserBalance(UserDto userDto, Double amount) throws UserBalanceViolation {
        // use the balance stored in the database, not the possibly stale session copy
        User user = userRepository.findById(userDto.getUserId());
        if (user == null) {
            throw new UserBalanceViolation("user not found");
        }
        Double newBalance = user.getBalance() + amount;
        if (newBalance < 0) {
            throw new UserBalanceViolation();
        }
        return userRepository.addUserBalance(user, newBalance);
    }

    @Override
    public List<UserDto> findAllUsers() {
        List<UserDto> collect = userRepository.findAll().stream().map(UserMapper::mapUser).collect(Collectors.toList());
        return collect;
    }

    @Override
    public UserDto findUserById(Long userId) throws UserNotFoundException {

        UserDto userDto = null;
        try {
            User user = userRepository.findById(userId);
            System.out.println("from repo" + user);
            if (user == null) {
                throw new NoResultException();
            }
            userDto = UserMapper.mapUser(user);
        } catch (NoResultException e) {
            throw new UserNotFoundException(String.format("%s not found on the database or " +
                    "incorrect id ", userId));
        }
        return userDto;
    }

    @Override
    public void checkAdminExistence() {
        List<User> allAdmins = userRepository.findALlAdminUsers();
        if (allAdmins.size() < 1) {
            String password = System.getenv("ITI_STORE_ADMIN_PASSWORD");
            if (password == null || password.isBlank()) {
                password = RandomPassword.getRandomPassword(16);
                logger.warning("No admin user found. Created admin@store.com with generated password: "
                        + password + " (set ITI_STORE_ADMIN_PASSWORD to choose it). Change it after first login.");
            }
            User user = new User();
            user.setFirstName("Default");
            user.setLastName("Admin");
            user.setEmail("admin@store.com");
            user.setPassword(password);
            user.setRole(Role.ADMIN_ROLE);
            user.setBirthDate(LocalDate.now());
            user.setBalance(0.0);
            user.setPhone("+ 02 353 556 56");
            user.setUserImage(null);

            Address address = new Address();
            address.setCountry("Egypt");
            address.setState("Cairo");
            address.setCity("6 October");
            address.setStreet("1st Street");
            address.setZipCode("12345");
            user.setAddress(address);
            UserDto userDto = UserMapper.mapUser(user);
            update(userDto, password);
        }
    }

    @Override
    public UserDto findByEmail(String email) throws NoResultException {
        UserDto userDto = null;
        try {
            User user = userRepository.findByEmail(email);
            if (user != null) {
                userDto = UserMapper.mapUser(user);
            }
        } catch (NoResultException e) {
            // no user with this email: a normal outcome (e.g. registration), not an error
        }
        return userDto;
    }

    @Override
    public User findById(Long id) throws NoResultException {
        return userRepository.findById(id);
    }


    @Override
    public UserDto updateProfile(Long userId, UserDto changes, Long imageId, String newPassword)
            throws UserNotFoundException {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new UserNotFoundException(String.format("%s not found on the database", userId));
        }
        user.setFirstName(changes.getFirstName());
        user.setLastName(changes.getLastName());
        user.setPhone(changes.getPhone());
        user.setAddress(changes.getAddress());
        if (changes.getBirthDate() != null) {
            user.setBirthDate(LocalDate.parse(changes.getBirthDate()));
        }
        if (imageId != null) {
            user.setUserImage(ImageRepositoryImpl.getInstance().findById(imageId));
        }
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        }
        return UserMapper.mapUser(userRepository.update(user));
    }

    @Override
    public String createLoginToken(String email) {
        User user = findUserEntityByEmail(email);
        if (user == null) {
            return null;
        }
        return SignedToken.create(SignedToken.PURPOSE_LOGIN, user.getEmail(), user.getPassword(), LOGIN_TOKEN_SECONDS);
    }

    @Override
    public UserDto findByLoginToken(String token) {
        User user = SignedToken.readEmail(token).map(this::findUserEntityByEmail).orElse(null);
        if (user != null && SignedToken.verify(token, SignedToken.PURPOSE_LOGIN, user.getEmail(), user.getPassword())) {
            return UserMapper.mapUser(user);
        }
        return null;
    }

    @Override
    public String createPasswordResetToken(String email) {
        User user = findUserEntityByEmail(email);
        if (user == null) {
            return null;
        }
        return SignedToken.create(SignedToken.PURPOSE_PASSWORD_RESET, user.getEmail(), user.getPassword(),
                RESET_TOKEN_SECONDS);
    }

    @Override
    public boolean resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            return false;
        }
        User user = SignedToken.readEmail(token).map(this::findUserEntityByEmail).orElse(null);
        if (user == null
                || !SignedToken.verify(token, SignedToken.PURPOSE_PASSWORD_RESET, user.getEmail(), user.getPassword())) {
            return false;
        }
        // the new hash invalidates this reset token and all remember-me cookies
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        userRepository.update(user);
        return true;
    }

    private User findUserEntityByEmail(String email) {
        if (email == null) {
            return null;
        }
        try {
            return userRepository.findByEmail(email);
        } catch (NoResultException e) {
            return null;
        }
    }
}
