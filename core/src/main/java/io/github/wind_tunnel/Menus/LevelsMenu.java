package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.wind_tunnel.*;
import io.github.wind_tunnel.ENums.TextAlignment;
import io.github.wind_tunnel.ENums.Colours;
import io.github.wind_tunnel.ENums.TextSize;

public class LevelsMenu implements Menu {
    private final MenuUtil util;
    private final Settings settings;
    private final LatticeBoltzmannCFDSolver cfdSolver;
    private final Levels levels;
    private final Leaderboard leaderboardManager;

    private final Menu settingsMenu;

    private Rectangle backButton;
    private Rectangle settingsButton;

    private final Rectangle[] levelsButton = new Rectangle[2];
    private Rectangle runButton;
    private Rectangle pauseButton;
    private Rectangle stepButton;
    private Rectangle closeTutorialButton;
    private Rectangle renderSubmitScoreButton;
    private Rectangle submitScoreButton;

    private final Texture backIcon;
    private final Texture settingsIcon;
    private final Texture pauseIcon;
    private final Texture stepIcon;
    private final Texture smallCloseIcon;

    private float barriersTextX = 0;
    private float scoreTextX = 0;

    private final int submitCooldown = 2000; // measured in steps of the simulation

    public LevelsMenu(Menu settingsMenu) {
        this.util = new MenuUtil();
        this.cfdSolver = LatticeBoltzmannCFDSolver.getInstance();
        this.settings = Settings.getInstance();
        this.levels = new Levels();
        this.leaderboardManager = new Leaderboard();

        this.settingsMenu = settingsMenu;

        this.backIcon = util.loadIcon("back");
        this.settingsIcon = util.loadIcon("settings");
        this.pauseIcon = util.loadIcon("pause");
        this.stepIcon = util.loadIcon("stepArrow");
        this.smallCloseIcon = util.loadIcon("smallClose");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {

        if (settings.getSimulationRunning()) {
            cfdSolver.doStep();
            cfdSolver.calculateDragScore();
        }

        sr.begin(ShapeRenderer.ShapeType.Filled);
            cfdSolver.render(sr);

            if (settings.getRenderUI()) {
                backButton = util.getHitbox(57.5f, 1022.5f, 75, 75);
                settingsButton = util.getHitbox(1862.5f, 57.5f, 75, 75);

                util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), util.getScreenDimensions().x/2, 1022.5f, 400, 75, 16);
                levelsButton[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 1125, 1022.5f, 12, 90);
                levelsButton[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 795, 1022.5f, 12, 270);

                if (!settings.getSimulationRunning()) {
                    runButton = util.renderRoundedRectangle(sr, Colours.RUN_BUTTON.get(), 835, 62.5f, 200, 75, 16);
                    util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 790, 62.5f, 12, 90);
                } else {
                    pauseButton = util.renderRoundedRectangle(sr, Colours.PAUSE_BUTTON.get(), 835, 62.5f, 200, 75, 16);
                }
                stepButton = util.renderRoundedRectangle(sr, Colours.STEP_BUTTON.get(), 1085, 62.5f, 200, 75, 16);

                util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), barriersTextX-22.5f+(685-barriersTextX+42.5f)/2, 1022.5f, 685-barriersTextX+42.5f, 75, 16); // barriers
                util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1215+(scoreTextX-1192.5f)/2, 1022.5f, scoreTextX-1192.5f, 75, 16); // score

                if (settings.getRenderLevelTutorial()) {
                    util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 960, 590, 1200, 400, 16);
                    closeTutorialButton = util.renderRoundedRectangle(sr, Colours.QUIT_BUTTON.get(), 1515, 745, 40, 40, 16);
                }

                if (settings.getRenderSubmitScore()) { // menu open so renderSubmitScoreButton is the red close button
                    util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 960, 590, 1200, 400, 16);
                    renderSubmitScoreButton = util.renderRoundedRectangle(sr, Colours.QUIT_BUTTON.get(), 1515, 745, 40, 40, 16);
                    submitScoreButton = util.renderRoundedRectangle(sr, Colours.RUN_BUTTON.get(), 960, 485, 200, 75, 16);
                } else { // menu not opened so renderSubmitScoreButton is a button to the right of the score which says "submit"
                    renderSubmitScoreButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1800, 1022.5f, 200, 75, 16);
                }
            }
        sr.end();

        cfdSolver.renderBrushSizePreview(sr);

        batch.begin();
            if (settings.getRenderUI()) {
                util.renderText(batch, settings.getLevelNameAt(settings.getLevelNumber()-1), Colours.TEXT.get(), util.getScreenDimensions().x/2, 1022.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);

                if (!settings.getSimulationRunning()) {
                    util.renderText(batch, "run", Colours.TEXT.get(), 857.5f, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                } else {
                    util.renderText(batch, "pause", Colours.TEXT.get(), 852.5f, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                    util.renderIcon(batch, pauseIcon, 770, 62.5f);
                }
                util.renderText(batch, "step", Colours.TEXT.get(), 1110, 62.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                util.renderIcon(batch, stepIcon, 1035, 62.5f);
                util.renderText(batch, "(" + (int) settings.getIntersectionPoint().x + ", " + (int) settings.getIntersectionPoint().y + ", " + (int) settings.getIntersectionPoint().z + ")", Colours.TEXT.get(), 57.5f, 57.5f, TextSize.TEXT.get(), TextAlignment.LEFT);

                barriersTextX = util.renderText(batch, settings.getAvailableBarriers() + "/" + settings.getMaxBarriers(), Colours.TEXT.get(), 685, 1022.5f, TextSize.TEXT.get(), TextAlignment.RIGHT); // barriers
                scoreTextX = util.renderText(batch, Math.round(settings.getLevelScore()*10)/10d + "%", Colours.TEXT.get(), 1235, 1022.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // score


                if (!settings.getRenderSubmitScore()) {
                    util.renderText(batch, "submit", Colours.TEXT.get(), 1800, 1022.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                } else {
                    util.renderText(batch, "submit your solution", Colours.TEXT.get(), 960, 715, TextSize.HEADINGS.get(), TextAlignment.CENTRE);
                    util.renderText(batch, "input your name", Colours.TEXT.get(), 960, 640, TextSize.TEXT.get(), TextAlignment.CENTRE);
                    util.renderText(batch, settings.getUsername(), Colours.TEXT.get(), 960, 590, TextSize.TEXT.get(), TextAlignment.CENTRE);
                    util.renderText(batch, "submit", Colours.TEXT.get(), 960, 485, TextSize.TEXT.get(), TextAlignment.CENTRE);
                    util.renderIcon(batch, smallCloseIcon, 1515, 745);
                }
                if (settings.getStepsSinceReset() < submitCooldown) { // still on cooldown - button is locked so render time left
                    util.renderText(batch, (submitCooldown-settings.getStepsSinceReset())/Gdx.graphics.getDisplayMode().refreshRate + "s left", Colours.LOCKED_SETTINGS.get(), 1800, 1022.5f-25, TextSize.SMALL_TEXT.get(), TextAlignment.CENTRE);
                }

                util.renderIcon(batch, backIcon, 57.5f, 1022.5f);
                util.renderIcon(batch, settingsIcon, 1862.5f, 57.5f);
            }

            renderTutorial(batch);
        batch.end();

        if (settings.getRenderUI() && !settings.getRenderSubmitScore() &&settings.getStepsSinceReset() < submitCooldown) { // render a cross over the button to show it is locked for the cooldown
            sr.begin(ShapeRenderer.ShapeType.Filled);
                sr.setColor(Colours.LOCKED_SETTINGS.get());
                sr.rectLine(renderSubmitScoreButton.x, renderSubmitScoreButton.y, renderSubmitScoreButton.x+renderSubmitScoreButton.width, renderSubmitScoreButton.y+renderSubmitScoreButton.height, 4); // bl -> tr
                sr.rectLine(renderSubmitScoreButton.x, renderSubmitScoreButton.y+renderSubmitScoreButton.height, renderSubmitScoreButton.x+renderSubmitScoreButton.width, renderSubmitScoreButton.y, 4); // tl -> br
            sr.end();
        }
    }

    public void renderTutorial(SpriteBatch batch) {
        if (!settings.getRenderLevelTutorial() || !settings.getRenderUI()) {return;}

        util.renderIcon(batch, smallCloseIcon, 1515, 745);

        util.renderText(batch, "levels information", Colours.TEXT.get(), 960, 715, TextSize.HEADINGS.get(), TextAlignment.CENTRE);
        util.renderText(batch, "goal: add barriers around the shape to reduce its drag", Colours.TEXT.get(), 960, 640, TextSize.TEXT.get(), TextAlignment.CENTRE); // goal
        util.renderText(batch, "left: barriers you have left / total barriers", Colours.TEXT.get(), 960, 590, TextSize.TEXT.get(), TextAlignment.CENTRE); // barriers explanation
        util.renderText(batch, "middle: scroll left, level name, scroll right", Colours.TEXT.get(), 960, 540, TextSize.TEXT.get(), TextAlignment.CENTRE); // level selection explanation
        util.renderText(batch, "right: your score, where less drag means a higher score", Colours.TEXT.get(), 960, 490, TextSize.TEXT.get(), TextAlignment.CENTRE); // score explanation 1
        util.renderText(batch, "100% means no drag, and near 0% is like hitting a wall", Colours.TEXT.get(), 960, 440, TextSize.TEXT.get(), TextAlignment.CENTRE); // score explanation 2
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        if (settings.getRenderUI()) {
            if (util.isButtonClicked(levelsButton[0])) {
                settings.setPlaceBarriers(false);
                changeLevelNumber(1);
                levels.loadSelectedLevel();
            }
            if (util.isButtonClicked(levelsButton[1])) {
                settings.setPlaceBarriers(false);
                changeLevelNumber(-1);
                levels.loadSelectedLevel();
            }

            if (!settings.getSimulationRunning() && !settings.getRenderSubmitScore() && util.isButtonClicked(runButton)) {
                settings.setSimulationRunning(true);
                settings.setPlaceBarriers(false);
            }
            else if (settings.getSimulationRunning() && !settings.getRenderSubmitScore() && util.isButtonClicked(pauseButton)) {
                settings.setSimulationRunning(false);
                settings.setPlaceBarriers(false);
            }
            if (!settings.getRenderSubmitScore() && util.isButtonClicked(stepButton)) {
                settings.setPlaceBarriers(false);
                if (!settings.getSimulationRunning()) {
                    cfdSolver.doStep();
                }
            }
            if (settings.getRenderLevelTutorial() && util.isButtonClicked(closeTutorialButton)) {
                settings.setPlaceBarriers(false);
                settings.setRenderLevelTutorial(false);
            }
            if ((settings.getRenderSubmitScore() || settings.getStepsSinceReset() >= submitCooldown) && !settings.getRenderLevelTutorial() && util.isButtonClicked(renderSubmitScoreButton)) {
                settings.setPlaceBarriers(false);
                settings.setRenderSubmitScore(!settings.getRenderSubmitScore());
                settings.setSimulationRunning(!settings.getRenderSubmitScore());
            }
            if (settings.getStepsSinceReset() >= submitCooldown && settings.getRenderSubmitScore() && util.isButtonClicked(submitScoreButton) && !settings.getUsername().isEmpty()) {
                leaderboardManager.add(cfdSolver.getLevelSolutionUsingRLE());
                settings.setPlaceBarriers(false);
                settings.setRenderSubmitScore(!settings.getRenderSubmitScore());
                settings.setSimulationRunning(!settings.getRenderSubmitScore());
                settings.setUsername("");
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
        cfdSolver.initialiseFluid();
        cfdSolver.removeAllBarriers();
        settings.setSimulationRunning(true);
        levels.loadSelectedLevel();
        settings.setLoadedLevel(true);
        settings.setLevelScore(0);
        settings.setUsername("");
    }

    @Override
    public void onPause() {
        settings.setOldSolver(settings.getSolver());
    }

    @Override
    public void onExit() {
        settings.setLoadedLevel(false);
        cfdSolver.removeAllBarriers();
        settings.setRenderSubmitScore(false);
    }

    public void changeLevelNumber(int change) {
        if (change == 1) {
            if (settings.getLevelNumber().equals(settings.getLevelNames().length)) {
                settings.setLevelNumber(1);
            } else {
                settings.setLevelNumber(settings.getLevelNumber()+1);
            }
        } else if (change == -1) {
            if (settings.getLevelNumber() == 1) {
                settings.setLevelNumber(settings.getLevelNames().length);
            } else {
                settings.setLevelNumber(settings.getLevelNumber()-1);
            }
        }
        settings.setLevelScore(0);
        settings.setStepsSinceReset(0);
    }
}
