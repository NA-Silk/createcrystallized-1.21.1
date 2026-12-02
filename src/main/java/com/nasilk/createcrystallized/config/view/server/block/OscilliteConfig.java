package com.nasilk.createcrystallized.config.view.server.block;

import com.nasilk.createcrystallized.block.entity.OscilliteBlockEntity;
import net.createmod.catnip.config.ConfigBase;

public class OscilliteConfig extends ConfigBase {
    public final ConfigFloat massCapacity     = this.f(Constants.massCapacity, 4.0f, 16.0f, "mass_capacity", Comments.massCapacity);

    public OscilliteConfig() {}

    @Override
    public void onLoad() {
        super.onLoad();
        OscilliteBlockEntity.updateConstants();
    }

    @Override
    public void onReload() {
        super.onReload();
        OscilliteBlockEntity.updateConstants();
    }

    @Override
    public String getName() {
        return "oscillite_config";
    }

    private static class Constants {
        private static final float massCapacity = 8.0f;
    }

    private static class Comments {
        private static final String massCapacity = "Maximum mass corrected per Oscillite Block, in kpg.";
    }
}
