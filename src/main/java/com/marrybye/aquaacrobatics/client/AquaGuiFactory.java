package com.marrybye.aquaacrobatics.client;

import com.marrybye.aquaacrobatics.AquaAcrobatics;
import com.marrybye.configui.client.ConfigUiFactory;

public class AquaGuiFactory extends ConfigUiFactory {

    public AquaGuiFactory() {
        super(AquaAcrobatics.MODID, AquaConfigScreen.class);
    }
}
