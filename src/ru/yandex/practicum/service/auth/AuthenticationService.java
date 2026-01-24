package ru.yandex.practicum.service.auth;

import ru.yandex.practicum.model.user.User;

import java.util.Map;

/**
 * Сервис аутентификации пользователей.
 * Отвечает за проверку логина и пароля пользователей.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class AuthenticationService {
    private final Map<String, User> users;

    /**
     * Создает сервис аутентификации.
     *
     * @param users карта пользователей для проверки
     */
    public AuthenticationService(Map<String, User> users) {
        this.users = users;
    }

    /**
     * Аутентифицирует пользователя по логину и паролю.
     *
     * @param login логин пользователя
     * @param password пароль пользователя
     * @return пользователь если аутентификация успешна, null в противном случае
     */
    public User authenticate(String login, String password) {
        User user = users.get(login);
        if (user != null && user.checkPassword(password)) {
            return user;
        }
        return null;
    }
}