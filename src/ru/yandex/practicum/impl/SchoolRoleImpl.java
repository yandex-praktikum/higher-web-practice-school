package ru.yandex.practicum.impl;
import ru.yandex.practicum.AbstractRole;
import ru.yandex.practicum.Roles;
import ru.yandex.practicum.SecureDatabase;

import java.util.HashSet;
import java.util.Set;

public class SchoolRoleImpl extends AbstractRole {

    public SchoolRoleImpl(Roles role) {
        super(role, new HashSet<>());

        for (String[] roleActions : SecureDatabase.ROLE_ACTIONS) {
            if(roleActions[0].equals(role.name())) {
                allowActions.addAll(
                        Set.of(roleActions).stream()
                                .skip(1)
                                .toList()
                );
                break;
            }
        }
    }


}
