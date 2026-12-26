package io.github.wind_tunnel;

import com.badlogic.gdx.InputAdapter;
import io.github.wind_tunnel.ENums.Solver;

public class InputHandler extends InputAdapter {

    private final Settings settings;

    public InputHandler() {
        this.settings = Settings.getInstance();
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (settings.getSolver().equals(Solver.THREE_D)) {
            settings.moveSelectedZPlane((int) -amountY);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        if (settings.getRenderSubmitScore()) {
            if (character == '\b' && !settings.getUsername().isEmpty()) { // backspace
                settings.setUsername(settings.getUsername().substring(0, settings.getUsername().length()-1));
            } else if ((!Character.isISOControl(character) && character != '|' && settings.getUsername().length() <= 12)) {
                settings.setUsername(settings.getUsername()+character);
            }
            return true;
        }
        return false;
    }
}
