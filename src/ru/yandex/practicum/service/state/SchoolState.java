package ru.yandex.practicum.service.state;

import ru.yandex.practicum.model.location.Location;
import ru.yandex.practicum.model.user.UserInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Класс для хранения состояния школы.
 * Отслеживает расположение пользователей и другие контекстные данные.
 *
 * @author Kirill-Kazantcev
 * @version 1.0.0 base version
 */
public class SchoolState {
    private UserInterface currentUser;
    private Location currentLocation;
    private final Map<Location, Set<UserInterface>> locationOccupants = new HashMap<>();
    private final Map<String, String> parentChildMap = new HashMap<>();
    private final Map<Location, UserInterface> teacherInLocation = new HashMap<>();

    /**
     * Возвращает текущего пользователя.
     */
    public UserInterface getCurrentUser() {
        return currentUser;
    }

    /**
     * Устанавливает текущего пользователя.
     */
    public void setCurrentUser(UserInterface currentUser) {
        this.currentUser = currentUser;
    }

    /**
     * Возвращает текущую локацию.
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Устанавливает текущую локацию.
     */
    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    /**
     * Возвращает пользователей в указанной локации.
     */
    public Set<UserInterface> getUsersInLocation(Location location) {
        return locationOccupants.getOrDefault(location, new HashSet<>());
    }

    /**
     * Добавляет пользователя в локацию.
     */
    public void addUserToLocation(UserInterface user, Location location) {
        locationOccupants.computeIfAbsent(location, k -> new HashSet<>()).add(user);
    }

    /**
     * Удаляет пользователя из локации.
     */
    public void removeUserFromLocation(UserInterface user, Location location) {
        Set<UserInterface> occupants = locationOccupants.get(location);
        if (occupants != null) {
            occupants.remove(user);
            if (occupants.isEmpty()) {
                locationOccupants.remove(location);
            }
        }
    }

    /**
     * Устанавливает связь родитель-ребенок.
     */
    public void setParentChild(String parentName, String childName) {
        parentChildMap.put(parentName, childName);
    }

    /**
     * Возвращает имя ребенка для указанного родителя.
     */
    public String getChildForParent(String parentName) {
        return parentChildMap.get(parentName);
    }

    /**
     * Устанавливает учителя в локации.
     */
    public void setTeacherInLocation(Location location, UserInterface teacher) {
        teacherInLocation.put(location, teacher);
    }

    /**
     * Возвращает учителя в указанной локации.
     */
    public UserInterface getTeacherInLocation(Location location) {
        return teacherInLocation.get(location);
    }

    /**
     * Проверяет, присутствует ли учитель в локации.
     */
    public boolean isTeacherPresent(Location location) {
        return teacherInLocation.containsKey(location);
    }
}