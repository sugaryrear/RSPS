package io.xeros.content.referral;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import io.xeros.Server;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.NamedItem;
import io.xeros.util.ItemConstants;
import io.xeros.util.JsonUtil;

public class ReferralCode {

    private static final List<ReferralCode> REFERRAL_CODES = new ArrayList<>();
    private static final String FILE_PATH = Server.getDataDirectory() + "/cfg/referral_codes.yaml";
    private static final String YOUTUBER_REWARD_FILE_PATH = Server.getDataDirectory() + "/cfg/youtuber_referral_rewards.yaml";
    private static final int MIN_CODE_LENGTH = 3;
    private static final int MAX_CODE_LENGTH = 20;
    private static final String CODE_PATTERN = "^[A-Za-z0-9]+$";
    //2841 = double xp scroll, 31015 = 1 hour inf run energy
    private static final List<GameItem> FALLBACK_YOUTUBER_REWARDS = Collections.unmodifiableList(List.of(
            new GameItem(6199, 2), new GameItem(995, 2_500_000)
    ));
    private static List<GameItem> defaultYoutuberRewards = copyRewards(FALLBACK_YOUTUBER_REWARDS);

    public static synchronized void load() throws IOException {
        File file = new File(FILE_PATH);
        ItemConstants itemConstants = new ItemConstants().load();
        defaultYoutuberRewards = loadDefaultYoutuberRewards(itemConstants);
        List<ReferralCode> list = file.exists()
                ? JsonUtil.fromYaml(FILE_PATH, new TypeReference<List<ReferralCode>>() {})
                : new ArrayList<>();

        if (list == null) {
            list = new ArrayList<>();
        }

        list.forEach(it -> {
            it.rewardsList = resolveRewards(it, itemConstants);
            if (it.usesLegacyYoutuberFlag() && (it.rewards == null || it.rewards.isEmpty())) {
                it.rewards = toNamedItems(it.rewardsList);
            }
        });

        REFERRAL_CODES.clear();
        REFERRAL_CODES.addAll(list);
    }

    public static List<ReferralCode> getReferralCodes() {
        return Collections.unmodifiableList(REFERRAL_CODES);
    }

    public static synchronized Optional<ReferralCode> findByCode(String code) {
        String normalizedCode = normalizeCode(code);
        if (normalizedCode.isEmpty()) {
            return Optional.empty();
        }

        return REFERRAL_CODES.stream()
                .filter(referralCode -> referralCode.code.equalsIgnoreCase(normalizedCode))
                .findFirst();
    }

    public static synchronized Optional<ReferralCode> findByOwnerLogin(String ownerLoginName) {
        if (ownerLoginName == null || ownerLoginName.trim().isEmpty()) {
            return Optional.empty();
        }

        String normalizedOwner = ownerLoginName.trim().toLowerCase();
        return REFERRAL_CODES.stream()
                .filter(ReferralCode::isYoutuberCode)
                .filter(referralCode -> referralCode.ownerLoginName.equalsIgnoreCase(normalizedOwner))
                .findFirst();
    }

    public static synchronized ReferralCode upsertYoutuberCode(Player player, String requestedCode) throws IOException {
        String validatedCode = validateCode(requestedCode);
        String ownerLoginName = player.getLoginNameLower();
        ReferralCode ownedCode = findByOwnerLogin(ownerLoginName).orElse(null);
        ReferralCode duplicateCode = findByCode(validatedCode).orElse(null);

        if (duplicateCode != null && duplicateCode != ownedCode) {
            throw new IllegalArgumentException("That referral code is already in use.");
        }

        if (ownedCode == null) {
            ownedCode = new ReferralCode();
            ownedCode.ownerLoginName = ownerLoginName;
            ownedCode.rewards = Collections.emptyList();
            REFERRAL_CODES.add(ownedCode);
        }

        ownedCode.code = validatedCode;
        ownedCode.ownerLoginName = ownerLoginName;
        ownedCode.rewards = Collections.emptyList();
        ownedCode.rewardsList = copyRewards(defaultYoutuberRewards);
        save();
        return ownedCode;
    }

    public static List<GameItem> getDefaultYoutuberRewards() {
        return copyRewards(defaultYoutuberRewards);
    }

    public static String getDefaultYoutuberRewardDescription() {
        return formatRewards(defaultYoutuberRewards);
    }

    public static synchronized void save() throws IOException {
        File file = new File(FILE_PATH);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create referral code directory: " + parent.getAbsolutePath());
        }

        JsonUtil.toYaml(REFERRAL_CODES, FILE_PATH);
    }

    private static List<GameItem> resolveRewards(ReferralCode referralCode, ItemConstants itemConstants) {
        if (referralCode.rewards != null && !referralCode.rewards.isEmpty()) {
            return referralCode.rewards.stream()
                    .map(item -> item.toGameItem(itemConstants))
                    .collect(Collectors.toList());
        }

        if (referralCode.isYoutuberCode()) {
            return copyRewards(defaultYoutuberRewards);
        }

        return Collections.emptyList();
    }

    private static List<GameItem> loadDefaultYoutuberRewards(ItemConstants itemConstants) throws IOException {
        File file = new File(YOUTUBER_REWARD_FILE_PATH);
        if (!file.exists()) {
            return copyRewards(FALLBACK_YOUTUBER_REWARDS);
        }

        List<NamedItem> configuredRewards = JsonUtil.fromYaml(YOUTUBER_REWARD_FILE_PATH, new TypeReference<List<NamedItem>>() {});
        if (configuredRewards == null || configuredRewards.isEmpty()) {
            return copyRewards(FALLBACK_YOUTUBER_REWARDS);
        }

        return configuredRewards.stream()
                .map(item -> item.toGameItem(itemConstants))
                .collect(Collectors.toList());
    }

    private static List<GameItem> copyRewards(List<GameItem> rewards) {
        return rewards.stream()
                .map(reward -> new GameItem(reward.getId(), reward.getAmount()))
                .collect(Collectors.toList());
    }

    private static List<NamedItem> toNamedItems(List<GameItem> rewards) {
        return rewards.stream()
                .map(reward -> new NamedItem(reward.getDef().getName(), reward.getAmount()))
                .collect(Collectors.toList());
    }

    private static String formatRewards(List<GameItem> rewards) {
        if (rewards == null || rewards.isEmpty()) {
            return "no rewards";
        }

        List<String> parts = rewards.stream()
                .map(ReferralCode::formatReward)
                .collect(Collectors.toList());

        if (parts.size() == 1) {
            return parts.get(0);
        }

        if (parts.size() == 2) {
            return parts.get(0) + " and " + parts.get(1);
        }

        return String.join(", ", parts.subList(0, parts.size() - 1)) + ", and " + parts.get(parts.size() - 1);
    }

    private static String formatReward(GameItem reward) {
        return reward.getAmount() + "x " + reward.getDef().getName();
    }

    private static String validateCode(String requestedCode) {
        String normalizedCode = normalizeCode(requestedCode);
        if (normalizedCode.isEmpty()) {
            throw new IllegalArgumentException("Referral code cannot be empty.");
        }

        if (normalizedCode.length() < MIN_CODE_LENGTH || normalizedCode.length() > MAX_CODE_LENGTH) {
            throw new IllegalArgumentException("Referral codes must be between 3 and 20 characters.");
        }

        if (!normalizedCode.matches(CODE_PATTERN)) {
            throw new IllegalArgumentException("Referral codes must use letters and numbers only.");
        }

        return normalizedCode;
    }

    private static String normalizeCode(String code) {
        return code == null ? "" : code.trim();
    }

    private String code;
    private String ownerLoginName;
    private List<NamedItem> rewards;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Boolean youtuberCode;

    @JsonIgnore
    private List<GameItem> rewardsList;

    public ReferralCode() {
        code = "";
        rewards = Collections.emptyList();
        rewardsList = Collections.emptyList();
        youtuberCode = false;
    }

    public String getCode() {
        return code;
    }

    public List<GameItem> getRewards() {
        return Collections.unmodifiableList(rewardsList);
    }

    public boolean isYoutuberCode() {
        return usesLegacyYoutuberFlag() || ownerLoginName != null && !ownerLoginName.trim().isEmpty();
    }

    @JsonIgnore
    private boolean usesLegacyYoutuberFlag() {
        return Boolean.TRUE.equals(youtuberCode);
    }
}
