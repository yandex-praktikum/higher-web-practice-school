package ru.yandex.practicum;

import org.junit.Assert;
import org.junit.Test;
import ru.yandex.practicum.impl.SchoolRoleImpl;
import ru.yandex.practicum.impl.SecureStateImpl;

public class LoginTest {
    SecureStateImpl secure = new SecureStateImpl();

    @Test
    public void loginInProgramKnownUserTest () {
        String currentUser = secure.doAction("login", "pooh", "1!" );
        Assert.assertEquals("pooh", currentUser);
    }

    @Test
    public void loginInProgramUnknownUserTest () {
        String newUser = secure.doAction("login", "petr", "123");
        Assert.assertNull(newUser);
    }

    @Test
    public void loginWithoutLoginTest () {
        String currentUser = secure.doAction("login", "", "1!");
        Assert.assertNull(currentUser);
    }

    @Test
    public void loginWithoutDataTest () {
        String currentUser = secure.doAction("login", "", "");
        Assert.assertNull(currentUser);
    }

    @Test
    public void loginWith3ArgumentsTest () {
        String currentUser = secure.doAction("login", "pooh", "1!", "345");
        Assert.assertNull(currentUser);
    }


}
