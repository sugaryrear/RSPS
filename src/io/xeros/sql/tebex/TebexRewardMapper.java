package io.xeros.sql.tebex;

import java.util.ArrayList;
import java.util.List;

public class TebexRewardMapper {

    public static List<TebexReward> map(TebexPurchase purchase) {
        List<TebexReward> rewards = new ArrayList<>();

        switch (purchase.getProductId()) {

            case 4:
                rewards.add(new TebexReward(995, 50000000 * purchase.getQuantity(), "Coins"));
                break;

            case 3273933:
                rewards.add(new TebexReward(4151, purchase.getQuantity(), "Abyssal whip"));
                break;

            case 6:
                rewards.add(new TebexReward(11840, 1 * purchase.getQuantity(), "Dragon boots"));
                rewards.add(new TebexReward(995, 10000000 * purchase.getQuantity(), "Coins"));
                break;

            default:
                throw new IllegalStateException(
                        "No Tebex reward mapping for productId=" + purchase.getProductId()
                                + ", package=" + purchase.getPackageName()
                );
        }

        return rewards;
    }
}