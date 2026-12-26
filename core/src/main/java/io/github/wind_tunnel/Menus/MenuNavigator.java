package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.Gdx;
import io.github.wind_tunnel.Settings;

public class MenuNavigator {
    private final Settings settings;

    private final MenuStack menuHistory = new MenuStack(25);
    private Menu currentMenu;

    public MenuNavigator(Menu startMenu) {
        this.settings = Settings.getInstance();
        this.currentMenu = startMenu;
        currentMenu.onEnter();
    }

    public void open(Menu nextMenu) {
        settings.setPlaceBarriers(false);
        currentMenu.onPause();
        menuHistory.push(currentMenu);
        currentMenu = nextMenu;
        currentMenu.onEnter();
    }

    public void back() {
        if (menuHistory.isEmpty()) {return;}
        settings.setPlaceBarriers(false);
        currentMenu.onExit();
        currentMenu = menuHistory.pop();
        currentMenu.onResume();
    }

    public void quit() {Gdx.app.exit();}

    public Menu getCurrentMenu() {return this.currentMenu;}
}
