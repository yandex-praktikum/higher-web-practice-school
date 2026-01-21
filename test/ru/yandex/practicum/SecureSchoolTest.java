package ru.yandex.practicum;

import org.junit.Assert;
import org.junit.Test;
import ru.yandex.practicum.impl.SecureStateImpl;

import java.util.List;

public class SecureSchoolTest {

    SecureSchool school = new SecureSchool();

    @Test
    public void navigationWithRoleGuardTest () {
        String currentUser = school.doAction("login", "pooh", "1!" );
        school.doAction("E", "1");
        school.doAction("E", "3");
        List<Object> history = school.getActionHistory();
        Assert.assertEquals(3, history.size());
        Assert.assertEquals("pooh Вам разрешено войти enter:school", history.get(1));
        Assert.assertEquals("pooh Вам запрещено войти enter:room", history.get(2));
    }

    @Test
    public void navigationThroughMenuTest () {
        String currentUser = school.doAction("login", "owl", "7&" );
        school.doAction("E", "1");
        school.doAction("E", "2");
        school.doAction("L");
        school.doAction("Q");
        String newUser = school.doAction("login", "eeyore", "4$" );
        school.doAction("E", "1");
        school.doAction("E", "2");
        List<Object> history = school.getActionHistory();
        Assert.assertEquals(7, history.size());
        Assert.assertEquals("owl Вам разрешено войти enter:school", history.get(1));
        Assert.assertEquals("owl Вам разрешено войти enter:cabin?", history.get(2));
        Assert.assertEquals("owl Вам разрешено выйти из этого места leave", history.get(3));
        Assert.assertEquals("eeyore",history.get(4));
        Assert.assertEquals("eeyore Вам разрешено войти enter:school", history.get(5));
        Assert.assertEquals("eeyore Вход возможен при дополнительных условиях enter:cabin?", history.get(6));
    }

    @Test
    public void adminRoleTest () {
        String currentUser = school.doAction("login","robin", "**");
        school.doAction("E", "2");
        school.doAction("j");
        List<Object> history = school.getActionHistory();
        Assert.assertEquals(3, history.size());
        Assert.assertEquals("robin Вам разрешено войти enter:cabin?", history.get(1));
        Assert.assertEquals("robin Просмотр журнала разрешён ", history.get(2));

    }

    @Test
    public void checkJournalTest () {
        String currentUser = school.doAction("login","piglet", "2@");
        school.doAction("j");
        school.doAction("q");
        String newUser = school.doAction("login", "pooh", "1!" );
        school.doAction("j");
        List<Object> history = school.getActionHistory();
        Assert.assertEquals("piglet Просмотр журнала разрешён", history.get(1));
        Assert.assertEquals("pooh Просмотр журнала запрещён", history.get(3));
    }
}
