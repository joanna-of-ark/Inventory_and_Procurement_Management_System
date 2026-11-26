package inventorysystem.util;

import inventorysystem.model.User;

public final class Session {
    private static User currentUser;

    private Session() { }

    public static void login(User user) { currentUser = user; }
    public static void logout() { currentUser = null; }
    public static User getCurrentUser() { return currentUser; }
}
