package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.wind_tunnel.*;
import io.github.wind_tunnel.ENums.TextAlignment;
import io.github.wind_tunnel.ENums.Colours;
import io.github.wind_tunnel.ENums.TextSize;

public class FreeplayMenu implements Menu {
    private final MenuUtil util;
    private final LatticeBoltzmannCFDSolver cfdSolver;
    private final Settings settings;

    private final Menu settingsMenu;

    private Rectangle backButton;
    private Rectangle settingsButton;
    private Rectangle runButton;
    private Rectangle pauseButton;
    private Rectangle stepButton;

    private final Texture backIcon;
    private final Texture settingsIcon;
    private final Texture pauseIcon;
    private final Texture stepIcon;

    public FreeplayMenu(Menu settingsMenu) {
        this.util = new MenuUtil();
        this.cfdSolver = LatticeBoltzmannCFDSolver.getInstance();
        this.settings = Settings.getInstance();

        this.settingsMenu = settingsMenu;

        this.backIcon = util.loadIcon("back");
        this.settingsIcon = util.loadIcon("settings");
        this.pauseIcon = util.loadIcon("pause");
        this.stepIcon = util.loadIcon("stepArrow");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {

        if (settings.getSimulationRunning()) {
            cfdSolver.doStep();
        }

        sr.begin(ShapeRenderer.ShapeType.Filled);
            cfdSolver.render(sr);

            if (settings.getRenderUI()) {
                backButton = util.getHitbox(57.5f, 1022.5f, 75, 75);
                settingsButton = util.getHitbox(1862.5f, 57.5f, 75, 75);

                if (!settings.getSimulationRunning()) {
                    runButton = util.renderRoundedRectangle(sr, Colours.RUN_BUTTON.get(), 835, 62.5f, 200, 75, 16);
                    util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 790, 62.5f, 12, 90);
                } else {
                    pauseButton = util.renderRoundedRectangle(sr, Colours.PAUSE_BUTTON.get(), 835, 62.5f, 200, 75, 16);
                }
                stepButton = util.renderRoundedRectangle(sr, Colours.STEP_BUTTON.get(), 1085, 62.5f, 200, 75, 16);
            }
        sr.end();

        cfdSolver.renderBrushSizePreview(sr);

        batch.begin();
            if (settings.getRenderUI()) {
                if (!settings.getSimulationRunning()) {
                    util.renderText(batch, "run", Colours.TEXT.get(), 857.5f, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                } else {
                    util.renderText(batch, "pause", Colours.TEXT.get(), 852.5f, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                    util.renderIcon(batch, pauseIcon, 770, 62.5f);
                }
                util.renderText(batch, "step", Colours.TEXT.get(), 1110, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                util.renderIcon(batch, stepIcon, 1035, 62.5f);
                util.renderText(batch, "(" + (int) settings.getIntersectionPoint().x + ", " + (int) settings.getIntersectionPoint().y + ", " + (int) settings.getIntersectionPoint().z + ")", Colours.TEXT.get(), 57.5f, 57.5f, TextSize.TEXT.get(), TextAlignment.LEFT);

                util.renderIcon(batch, backIcon, 57.5f, 1022.5f);
                util.renderIcon(batch, settingsIcon, 1862.5f, 57.5f);
            }
        batch.end();
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        if (settings.getRenderUI()) {
            if (!settings.getSimulationRunning() && util.isButtonClicked(runButton)) {
                settings.setSimulationRunning(true);
                settings.setPlaceBarriers(false);
            }
            else if (settings.getSimulationRunning() && util.isButtonClicked(pauseButton)) {
                settings.setSimulationRunning(false);
                settings.setPlaceBarriers(false);
            }
            if (util.isButtonClicked(stepButton)) {
                settings.setPlaceBarriers(false);
                if (!settings.getSimulationRunning()) {
                    cfdSolver.doStep();
                }
            }
            if (util.isButtonClicked(backButton)) {
                navigator.back();
            }
            if (util.isButtonClicked(settingsButton)) {
                navigator.open(settingsMenu);
            }
        }
    }

    @Override
    public void onEnter() {
        settings.setLoadedLevel(false);
        cfdSolver.initialiseFluid();
        settings.setSimulationRunning(false);
        settings.changeBrushSizeAndCameraDistanceAndSelectedZPlane();
    }

    @Override
    public void onPause() {
        settings.setOldSolver(settings.getSolver());
    }

    @Override
    public void onResume() {
        cfdSolver.initialiseFluid();
    }
}
