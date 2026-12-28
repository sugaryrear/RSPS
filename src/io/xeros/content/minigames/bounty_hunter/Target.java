package io.xeros.content.minigames.bounty_hunter;

public class Target {

    private final String loginName;
    private int index = -1;

    public Target(String loginName) {
        this.loginName = loginName;
    }

    public String getLoginName() { return loginName; }
    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }
}