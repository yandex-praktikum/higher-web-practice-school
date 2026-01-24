package ru.yandex.practicum.service.auth;

import ru.yandex.practicum.model.condition.Condition;
import ru.yandex.practicum.model.permission.Permission;
import ru.yandex.practicum.model.user.UserInterface;
import ru.yandex.practicum.service.state.SchoolState;

/**
 * Сервис авторизации пользователей.
 * Проверяет права пользователя на выполнение действий.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class AuthorizationService {

    /**
     * Авторизует действие пользователя.
     *
     * @param user пользователь, пытающийся выполнить действие
     * @param permission разрешение, необходимое для действия
     * @param resource ресурс, к которому применяется действие
     * @param context контекст выполнения (состояние школы)
     * @return true если действие разрешено, false в противном случае
     */
    public boolean authorize(UserInterface user, Permission permission, Object resource, SchoolState context) {
        if (!user.getRole().hasPermission(permission)) {
            return false;
        }

        if (permission.isConditional()) {
            for (Condition condition : permission.getConditions()) {
                if (!condition.check(user, resource, context)) {
                    return false;
                }
            }
        }

        return true;
    }
}