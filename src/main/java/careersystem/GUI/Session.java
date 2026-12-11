// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.User;
import careersystem.Managers.AccountManager;
import careersystem.Managers.ProfileManager;
import careersystem.Managers.RecommendationManager;
import careersystem.Managers.ShortlistManager;

public class Session {

    private static final AccountManager savedAccountData = new AccountManager();
    // one of each manager shared by every screen so they all see the same data
    private static final ProfileManager profiles = new ProfileManager();
    private static final RecommendationManager recommendations = new RecommendationManager();
    private static final ShortlistManager shortlists = new ShortlistManager();

    // gives screens the shared account manager data so they can see it
    public static AccountManager getSavedAccount() {
        return savedAccountData;
    }

    // shortcut for asking who is logged in, null if nobody is
    public static User getCurrentUser() {
        return savedAccountData.getCurrentUser();
    }

    // gives screens yunuses profile manager for saving skills, interests and qualifications
    public static ProfileManager getProfiles() {
        return profiles;
    }

    // gives screens ashleys recommendation manager
    public static RecommendationManager getRecommendations() {
        return recommendations;
    }

    // gives screens ashleys shortlist manager
    public static ShortlistManager getShortlists() {
        return shortlists;
    }
}
