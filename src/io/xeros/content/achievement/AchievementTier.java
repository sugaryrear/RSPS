package io.xeros.content.achievement;


public enum AchievementTier {
    TIER_1(0, "Easy",  "Easy"),
    TIER_2(1, "Medium", "Medium"),
    TIER_3(2, "Hard","Hard"),
    TIER_4(3, "Elite", "Elite"),
    STARTER(4, "Starter", "Starter"),
    TIER_5(5, "Master",  "Master"),   // NEW
    TIER_6(6, "Grandmaster", "Grandmaster");   // NEW
	;

	private final int id;
	private final String name;
	private final String tier;

	AchievementTier(int id, String name, String tier) {
		this.id = id;
		this.name = name;
		this.tier = tier;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getTierText() {
		return tier;
	}
}
