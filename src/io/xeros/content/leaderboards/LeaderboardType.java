package io.xeros.content.leaderboards;

/**
 *
 * edit the stuff that you are "leaderboarding for" here its what appears on the interface
 *
 *
 */
public enum LeaderboardType {
    COX("Chambers of Xeric"),
    TOB("Theater of Blood"),
   // ARBO("Arbo"),
    TOA("Tombs of Amascut"),
   // MOST_DISSOLVED("Most Dissolved"),
    BOSS_POINTS("Boss Points"),
    OUTLAST_WINS("Tournament wins"),
   // UPGRADES("Upgrades"),
   // BOUNTY_HUNTER("BH Kills"),
   // SLAYER("Slayer Tasks"),
 //   TASKS("Tasks Completed"),
  //  MOST_DONATED("Most Donated"),
   MOST_VOTES("Most Votes"),
    MOST_KILLS("Most PVP Kills"),
    DUKE_SUCELLUS("Duke Sucellus kills"),

    NIGHTMARE("Nightmare")
//    HESPORI("Hespori")
 //   WILDY_EVENTS("Wildy Event")
;

    private final String name;

    LeaderboardType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
