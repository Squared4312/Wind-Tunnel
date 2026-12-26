package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.wind_tunnel.*;
import io.github.wind_tunnel.ENums.TextAlignment;
import io.github.wind_tunnel.ENums.Colours;
import io.github.wind_tunnel.ENums.TextSize;

public class MainMenu implements Menu {
    private final Settings settings;
    private final MenuUtil util;

    private final Menu settingsMenu;
    private final Menu levelsMenu;
    private final Menu freeplayMenu;
    private final Menu aboutMenu;
    private final Menu leaderboardMenu;

    private Rectangle quitButton;
    private Rectangle settingsButton;
    private Rectangle levelsButton;
    private Rectangle freeplayButton;
    private Rectangle aboutButton;
    private Rectangle leaderboardButton;

    private final Texture quitIcon;
    private final Texture settingsIcon;
    private final Texture aboutIcon;
    private final Texture leaderboardIcon;

    public MainMenu(Menu settingsMenu, Menu levelsMenu, Menu freeplayMenu, Menu aboutMenu, Menu leaderboardMenu) {
        this.settings = Settings.getInstance();
        this.util = new MenuUtil();

        this.settingsMenu = settingsMenu;
        this.levelsMenu = levelsMenu;
        this.freeplayMenu = freeplayMenu;
        this.aboutMenu = aboutMenu;
        this.leaderboardMenu = leaderboardMenu;

        this.quitIcon = util.loadIcon("quit");
        this.settingsIcon = util.loadIcon("settings");
        this.aboutIcon = util.loadIcon("about");
        this.leaderboardIcon = util.loadIcon("leaderboard");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
            quitButton = util.renderButton(sr, Colours.QUIT_BUTTON.get(), null, 1862.5f, 1022.5f, 75, 75, 16);
            settingsButton = util.getHitbox(1862.5f, 57.5f, 75, 75);
            levelsButton = util.renderButton(sr, Colours.BUTTON_OUTLINE.get(), Colours.BUTTON_FILL.get(), util.getScreenDimensions().x/2, 580, 700, 150, 16);
            freeplayButton = util.renderButton(sr, Colours.BUTTON_OUTLINE.get(), Colours.BUTTON_FILL.get(), util.getScreenDimensions().x/2, 380, 700, 150, 16);
            aboutButton = util.getHitbox(57.5f, 57.5f, 75, 75);
            leaderboardButton = util.getHitbox(57.5f, 152.5f, 75, 75);
        sr.end();

        batch.begin();
            util.renderText(batch, "wind tunnel", Colours.TEXT.get(), util.getScreenDimensions().x/2, 880, TextSize.BIG_TITLE.get(), TextAlignment.CENTRE);
            util.renderText(batch, "levels", Colours.TEXT.get(), util.getScreenDimensions().x/2, 580, TextSize.HEADINGS.get(), TextAlignment.CENTRE);
            util.renderText(batch, "freeplay", Colours.TEXT.get(), util.getScreenDimensions().x/2, 380, TextSize.HEADINGS.get(), TextAlignment.CENTRE);
            util.renderIcon(batch, quitIcon, 1862.5f, 1022.5f);
            util.renderIcon(batch, settingsIcon, 1862.5f, 57.5f);
            util.renderIcon(batch, aboutIcon, 57.5f, 57.5f);
            util.renderIcon(batch, leaderboardIcon, 57.5f, 152.5f);
        batch.end();
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        if (util.isButtonClicked(quitButton)) {
            navigator.quit();
        }
        if (util.isButtonClicked(settingsButton)) {
            navigator.open(settingsMenu);
        }
        if (util.isButtonClicked(levelsButton)) {
            navigator.open(levelsMenu);
        }
        if (util.isButtonClicked(freeplayButton)) {
            navigator.open(freeplayMenu);
        }
        if (util.isButtonClicked(aboutButton)) {
            navigator.open(aboutMenu);
        }
        if (util.isButtonClicked(leaderboardButton)) {
            navigator.open(leaderboardMenu);
        }
    }

    @Override
    public void onEnter() {
        resetLevel();
    }

    @Override
    public void onResume() {
        resetLevel();
    }

    private void resetLevel() {
        settings.setLoadedLevel(false);
        settings.resetLockedSettings();
    }
}
