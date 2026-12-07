package eg.gov.iti.jets.service;

import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Role;
import eg.gov.iti.jets.model.User;
import eg.gov.iti.jets.model.dto.UserDto;

import javax.persistence.NoResultException;
import java.util.List;

public interface UserService {
    /**
     * login to system
     *
     * @param email    user email to login with
     * @param password user password to login with
     * @return user if exists on the system
     */
    UserDto login(String email, String password) throws UserNotFoundException;

    UserDto register(UserDto userDto, String password);

    UserDto update(UserDto userDto, String password);

    UserDto updateUserRole(String email, Role role);

    Double addUserBalance(UserDto user, Double amount) throws UserBalanceViolation;

    List<UserDto> findAllUsers();

    UserDto findUserById(Long userId) throws UserNotFoundException;

    void checkAdminExistence();

    UserDto findByEmail(String email) throws NoResultException;

    User findById(Long id) throws NoResultException;

    /**
     * Updates only the profile fields a user may edit (name, phone, birth date,
     * address, image). Balance, role, orders and email are never taken from the
     * caller. The password changes only when {@code newPassword} is not blank.
     *
     * @param imageId new profile image id, or null to keep the current one
     */
    UserDto updateProfile(Long userId, UserDto changes, Long imageId, String newPassword) throws UserNotFoundException;

    /**
     * @return a signed remember-me token for the user, or null if no such user
     */
    String createLoginToken(String email);

    /**
     * @return the user the token belongs to, or null if the token is forged,
     * expired, or the password changed since it was issued
     */
    UserDto findByLoginToken(String token);

    /**
     * @return a signed one-time password reset token, or null if no such user
     */
    String createPasswordResetToken(String email);

    /**
     * @return true if the token was valid and the password was changed
     */
    boolean resetPassword(String token, String newPassword);

}
