// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.User;
import careersystem.Managers.AccountManager;

public class Session {

    private static final AccountManager savedAccountData = new AccountManager();

    // gives screens the shared account manager data so they can see it
    public static AccountManager getSavedAccount() {
        return savedAccountData;
    }

    // shortcut for asking who is logged in, null if nobody is
    public static User getCurrentUser() {
        return savedAccountData.getCurrentUser();
    }
}