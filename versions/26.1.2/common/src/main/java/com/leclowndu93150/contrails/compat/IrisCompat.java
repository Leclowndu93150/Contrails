package com.leclowndu93150.contrails.compat;

import com.leclowndu93150.contrails.ContrailRenderType;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

public final class IrisCompat {

    private IrisCompat() {}

    public static void register() {
        IrisApi.getInstance().assignPipeline(ContrailRenderType.PIPELINE, IrisProgram.TEXTURED);
    }
}
