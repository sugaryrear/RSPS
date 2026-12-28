package io.xeros.sql.araxxor;

import io.xeros.util.Misc;

public class AraxxorRecordEntry {

    private final String loginName;
    private final String displayName;
    private final int completionTicks;

    public AraxxorRecordEntry(String loginName, String displayName, int completionTicks) {
        this.loginName = loginName;
        this.displayName = displayName;
        this.completionTicks = completionTicks;
    }

    public String getLoginName() {
        return loginName;
    }

    public String format() {
        String name = displayName != null && !displayName.isBlank()
                ? displayName
                : Misc.capitalizeEveryWord(loginName.replace("_", " "));
        return name + " - " + Misc.cyclesToDottedTime(completionTicks);
    }
}
