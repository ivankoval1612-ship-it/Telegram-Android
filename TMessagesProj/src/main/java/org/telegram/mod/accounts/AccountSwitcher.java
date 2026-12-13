package org.telegram.mod.accounts;

import org.telegram.messenger.UserConfig;
import org.telegram.ui.LaunchActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AccountSwitcher {

    private AccountSwitcher() {
    }

    /** Signed-in accounts in the order they were added, like Telegram's own account list. */
    public static List<Integer> accounts() {
        List<Integer> result = new ArrayList<>();
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            if (UserConfig.getInstance(a).isClientActivated()) result.add(a);
        }
        Collections.sort(result, (x, y) -> Long.compare(UserConfig.getInstance(x).loginTime, UserConfig.getInstance(y).loginTime));
        return result;
    }

    public static void switchTo(int account) {
        if (account != UserConfig.selectedAccount && LaunchActivity.instance != null) {
            LaunchActivity.instance.switchToAccount(account, true);
        }
    }

    /** False when there is no second account. */
    public static boolean next() {
        List<Integer> all = accounts();
        if (all.size() < 2) return false;
        switchTo(all.get((all.indexOf(UserConfig.selectedAccount) + 1) % all.size()));
        return true;
    }

    /** A free slot for signing in one more account, or -1 when the limit is reached. */
    public static int freeSlot() {
        int limit = UserConfig.hasPremiumOnAccounts() ? UserConfig.MAX_ACCOUNT_COUNT : UserConfig.MAX_ACCOUNT_DEFAULT_COUNT;
        if (accounts().size() >= limit) return -1;
        for (int a = UserConfig.MAX_ACCOUNT_COUNT - 1; a >= 0; a--) {
            if (!UserConfig.getInstance(a).isClientActivated()) return a;
        }
        return -1;
    }
}
