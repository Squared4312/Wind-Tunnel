package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.wind_tunnel.ENums;
import io.github.wind_tunnel.Leaderboard;
import io.github.wind_tunnel.Levels;
import io.github.wind_tunnel.Settings;

import java.util.ArrayList;

public class LeaderboardMenu implements Menu {
    private MenuUtil util;
    private Settings settings;
    private Leaderboard leaderboardManager;
    private Levels levels;

    private Rectangle backButton;

    private Texture backIcon;
    private Texture leaderboardIcon;

    private ArrayList<String[]> positions = new ArrayList<>(); // [[name, score, solution], [name, score, solution], ...]
    private Integer selectedPosition = null;
    private Rectangle[] positionButtons;
    private float y;

    private boolean[] selectedPositionData;
    private Vector2 bottomLeft = new Vector2(1064, 198.5f); // 1320-(512/2), 392.5f-(288/2)-50

    private int pageNumber = 1;
    private int totalPages;
    private Rectangle[] pageArrows = new Rectangle[2];
    private int positionsPerPage = 10;

    private int levelNumber = 0;
    private Rectangle[] levelArrows = new Rectangle[2];
    private int totalLevels;

    public LeaderboardMenu() {
        this.util = new MenuUtil();
        this.settings = Settings.getInstance();
        this.leaderboardManager = new Leaderboard();
        this.levels = new Levels();

        this.backIcon = util.loadIcon("back");
        this.leaderboardIcon = util.loadIcon("leaderboard");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
            backButton = util.getHitbox(57.5f, 1022.5f, 75, 75);

            util.renderRoundedRectangle(sr, ENums.Colours.BUTTON_BG.get(), 600, 517.5f, 600, 525, 16); // leaderboard
            util.renderRoundedRectangle(sr, ENums.Colours.BUTTON_BG.get(), 600, 192.5f, 600, 75, 16); // pages

            pageArrows[0] = util.renderRoundedTriangle(sr, ENums.Colours.TRIANGLE.get(), 335, 192.5f, 12, 270); // left arrow
            pageArrows[1] = util.renderRoundedTriangle(sr, ENums.Colours.TRIANGLE.get(), 865, 192.5f, 12, 90); // right arrow

            util.renderRoundedRectangle(sr, ENums.Colours.BUTTON_BG.get(), 1320, 742.5f, 600, 75, 16); // levels
            util.renderRoundedRectangle(sr, ENums.Colours.BUTTON_BG.get(), 1320, 417.5f, 600, 525, 16); // selected position

            levelArrows[0] = util.renderRoundedTriangle(sr, ENums.Colours.TRIANGLE.get(), 1055, 742.5f, 12, 270); // left arrow
            levelArrows[1] = util.renderRoundedTriangle(sr, ENums.Colours.TRIANGLE.get(), 1585, 742.5f, 12, 90); // right arrow

            renderSolution(sr);
        sr.end();

        batch.begin();
            util.renderText(batch, "leaderboards", ENums.Colours.TEXT.get(), util.getScreenDimensions().x/2, 953, 96, ENums.TextAlignment.CENTRE);

            positionButtons = new Rectangle[positions.size()];

            if (positions.isEmpty()) {
                util.renderText(batch, "no leaderboard found in", ENums.Colours.TEXT.get(), 600, 517.5f, 36, ENums.TextAlignment.CENTRE);
                util.renderText(batch, leaderboardManager.getLeaderboardsFolder(), ENums.Colours.TEXT.get(), 600, 467.5f, 36, ENums.TextAlignment.CENTRE);
            } else {
                for (int count=0; count<positions.size(); count++) {
                    if (Math.floorDiv(count, positionsPerPage) == pageNumber-1) {
                        y = 742.5f-(50*(count-(Math.floorDiv(count, positionsPerPage)*positionsPerPage)));
                        util.renderText(batch, "#" + (count+1) + " " + positions.get(count)[0], getPositionColour(count), 320, y, 36, ENums.TextAlignment.LEFT);
                        util.renderText(batch, positions.get(count)[1] + "%", getPositionColour(count), 880, y, 36, ENums.TextAlignment.RIGHT);
                    }
                    positionButtons[count] = new Rectangle(300, 742.5f-(50*(count-(Math.floorDiv(count, positionsPerPage)*positionsPerPage)))-25, 600, 50);
                }
                /*for (int count=positions.size(); count<positionsPerPage; count++) { // fill the rest of the page with placeholder positions
                    util.renderText(batch, "#" + (count+1), ENums.Colours.TEXT.get(), 320, 742.5f-(50*(count-(Math.floorDiv(count, positionsPerPage)*positionsPerPage))), 36, ENums.TextAlignment.LEFT);
                }*/
            }

            if (selectedPosition == null) {
                util.renderText(batch, "no position selected", ENums.Colours.TEXT.get(), 1320, 417.5f, 36, ENums.TextAlignment.CENTRE);
            } else {
                util.renderText(batch, "#" + (selectedPosition+1) + " " + positions.get(selectedPosition)[0] + " - " + positions.get(selectedPosition)[1] + "%", getPositionColour(selectedPosition), 1320, 580, 36, ENums.TextAlignment.CENTRE);
            }

            util.renderText(batch, "level " + (levelNumber+1) + " - " + settings.getLevelNames()[levelNumber], ENums.Colours.TEXT.get(), 1320, 742.5f, 36, ENums.TextAlignment.CENTRE); // levels
            util.renderText(batch, "page " + pageNumber + "/" + totalPages, ENums.Colours.TEXT.get(), 600, 192.5f, 36, ENums.TextAlignment.CENTRE); // pages

            util.renderIcon(batch, backIcon, 57.5f, 1022.5f);
            util.renderIcon(batch, leaderboardIcon, 57.5f, 57.5f);
        batch.end();
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        for (int count=0; count<positions.size(); count++) {
            if (Math.floorDiv(count, positionsPerPage) == pageNumber-1 && util.isButtonClicked(positionButtons[count])) {
                selectFile(count);
                break;
            }
        }

        if (util.isButtonClicked(pageArrows[0]) && pageNumber > 1) {pageNumber -= 1;}
        if (util.isButtonClicked(pageArrows[1]) && pageNumber < totalPages) {pageNumber += 1;}

        if (util.isButtonClicked(levelArrows[0])) {changeLevelNumber(-1);}
        if (util.isButtonClicked(levelArrows[1])) {changeLevelNumber(1);}

        if (util.isButtonClicked(backButton)) {
            navigator.back();
        }
    }

    @Override
    public void onEnter() {
        refreshLeaderboard();
        totalLevels = settings.getLevelNames().length;
        levelNumber = 0;
    }

    public void selectFile(int position) {
        // get all the data about the selectedPosition when it's selected, not every frame
        selectedPosition = position;
        selectedPositionData = leaderboardManager.loadSolution(levelNumber, position);
    }

    public void renderSolution(ShapeRenderer sr) {
        if (selectedPositionData == null) {return;}

        int x = levels.getLevelResolution(levelNumber)[0];
        int y = levels.getLevelResolution(levelNumber)[1];
        float cellSize = Math.min(512f/x, 475f/y); // scale to fit inside

        sr.setColor(Color.BLACK);
        sr.rect(bottomLeft.x, bottomLeft.y, x*cellSize, y*cellSize);

        sr.setColor(Color.WHITE);
        for (int count=0; count<selectedPositionData.length && count<x*y; count++) {
            if (selectedPositionData[count]) {
                sr.rect(bottomLeft.x + (count%x)*cellSize, bottomLeft.y + (count/x)*cellSize, cellSize, cellSize);
            }
        }
    }

    public void changeLevelNumber(int change) {
        if (change == 1) {
            if (levelNumber == totalLevels-1) {
                levelNumber = 0;
            } else {
                levelNumber += 1;
            }
        } else if (change == -1) {
            if (levelNumber == 0) {
                levelNumber = totalLevels-1;
            } else {
                levelNumber -= 1;
            }
        }
        refreshLeaderboard();
    }

    public void refreshLeaderboard() {
        positions = leaderboardManager.getAllPositions(levelNumber);
        totalPages = Math.max(1, (positions.size()+positionsPerPage-1)/positionsPerPage);
        selectedPosition = null;
        selectedPositionData = null;
    }

    public Color getPositionColour(int position) {
        if (position == 0) {
            return ENums.Colours.FIRST.get();
        } else if (position == 1) {
            return ENums.Colours.SECOND.get();
        } else if (position == 2) {
            return ENums.Colours.THIRD.get();
        }
        return ENums.Colours.TEXT.get();
    }
}
