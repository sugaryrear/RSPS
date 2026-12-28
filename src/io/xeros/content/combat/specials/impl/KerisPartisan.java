package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.SoundType;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

public class KerisPartisan extends Special {

    public KerisPartisan() {
        super(5.0, 2.0, 1.375, new int[] { 25979 });
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        int animationDelay = AnimationLength.getFrameLength(7644) + 1;
       // player.getPA().sendSound(3869, SoundType.AREA_SOUND);
     //   player.getAnimationTimer().setDuration(animationDelay);
        player.startAnimation(9544);
        player.gfx0(2128);
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {

    }

}
