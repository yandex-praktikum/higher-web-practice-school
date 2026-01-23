package ru.yandex.practicum;
public enum Actions {
    ENTER("enter"),
    LEAVE ("leave"),
    WATCH ("watch"),
    EDIT ("edit");

    private final String actions;
    Actions(String actions) {
        this.actions = actions;
    }
     public String actions() {
        return actions;
     }
}
