package io.xeros.content.minigames.pest_control;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;

public final class PestControlInstance extends InstancedArea {

    public PestControlInstance() {
        super(new InstanceConfiguration(false, false, 0), 0, PestControl.GAME_BOUNDARY);
    }

    @Override
    public void onDispose() {
    }
}
