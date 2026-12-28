package io.xeros.sql.nex;

import io.xeros.util.Misc;

public class NexRecordEntry {

    private final String loginName;
    private final String displayName;
    private final int completionTicks;

    public NexRecordEntry(String loginName, String displayName, int completionTicks) {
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
