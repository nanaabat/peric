package com.egyir.teavm;

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import com.egyir.Egyir;

/**
 * Launches the TeaVM/HTML application.
 * The canvas is fixed at the same 960×540 playfield as the desktop window,
 * so the edge bounces land in the same place.
 */
public class TeaVMLauncher {
    public static void main(String[] args) {
        WebApplicationConfiguration config = new WebApplicationConfiguration("canvas");
        config.width = 960;
        config.height = 540;
        new WebApplication(new Egyir(), config);
    }
}
