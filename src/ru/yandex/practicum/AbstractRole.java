package ru.yandex.practicum;

import java.util.Set;

public abstract class AbstractRole implements Role {
    protected Roles role;
    protected Set<String> allowActions;

    public AbstractRole(Roles role, Set<String> allowedActions) {
        this.role = role;
        this.allowActions = allowedActions;
    }

    @Override
    public String getName() {
        return role.name();
    }

    @Override
    public boolean isAllowed(String action) {
        if (allowActions.contains(action)) {
            return true;
        }

        if (action.endsWith("?")) {
            action = action.substring(0, action.length() - 1);
        }

        for (String allowing : allowActions) {
            if (allowing.equals(action)) {
                return true;
            }
            if (allowing.equals(action.split(":")[0])) {
                return true;
            }
        }
        return false;
    }
}
