package io.xeros.sql.cox;

import io.xeros.util.Misc;

public class ChambersOfXericRecordEntry {

    private final String loginName;
    private final String displayName;
    private final int completionTicks;
    private final int partySize;

    public ChambersOfXericRecordEntry(String loginName, String displayName,
                                      int completionTicks, int partySize) {
        this.loginName = loginName;
        this.displayName = displayName;
        this.completionTicks = completionTicks;
        this.partySize = partySize;
    }

    public String format() {
        String name = displayName != null && !displayName.isBlank()
                ? displayName
                : Misc.capitalizeEveryWord(loginName.replace("_", " "));
        String partyText = partySize == 1 ? "1 player" : partySize + " players";
        return name + " - " + Misc.cyclesToDottedTime(completionTicks)
                + " (" + partyText + ")";
    }
}
