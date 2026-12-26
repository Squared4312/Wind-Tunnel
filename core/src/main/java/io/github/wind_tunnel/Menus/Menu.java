package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public interface Menu {
    void render(ShapeRenderer sr, SpriteBatch batch);
    void checkIfButtonsClicked(MenuNavigator navigator);

    default void onEnter() {} // menu is opened
    default void onPause() {} // a menu is opened on top to (freeplayMenu -> settingsMenu)
    default void onResume() {} // menu is returned to (freeplayMenu -> settingsMenu -> freeplayMenu)
    default void onExit() {} // menu is exited by going back
}
