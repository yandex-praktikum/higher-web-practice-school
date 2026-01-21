package ru.yandex.practicum.impl;
import ru.yandex.practicum.AbstractRole;
import ru.yandex.practicum.Role;
import ru.yandex.practicum.Roles;
import java.util.HashSet;
import java.util.Set;

public class SchoolRoleImpl extends AbstractRole {

    public SchoolRoleImpl(Roles role) {
        super(role, new HashSet<>());

        switch (role) {
            case ADMIN:
                allowActions.add("enter");
                allowActions.add("leave");
                allowActions.add("watch");
                allowActions.add("edit");
                break;
            case CHIEF:
                allowActions.add("enter");
                allowActions.add("leave");
                allowActions.add("watch");
                break;
            case TEACHER:
                allowActions.add("enter:school");
                allowActions.add("leave");
                allowActions.add("enter:room");
                allowActions.add("enter:class");
                allowActions.add("enter:cabin?");
                allowActions.add("watch:journal");
                allowActions.add("edit:journal");
                break;
            case GUARD:
                allowActions.add("enter:school");
                allowActions.add("leave:school");
                break;
            case STUDENT:
                allowActions.add("enter:school");
                allowActions.add("enter:class?");
                allowActions.add("leave");
                allowActions.add("watch:journal?");
                break;
            case PARENT:
                allowActions.add("enter:school");
                allowActions.add("leave");
                allowActions.add("watch:journal?");
                allowActions.add("enter:cabin?");
                break;

        }
    }


}
