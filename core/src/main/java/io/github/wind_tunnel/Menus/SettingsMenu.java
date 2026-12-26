package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import io.github.wind_tunnel.*;
import java.text.DecimalFormat;
import io.github.wind_tunnel.ENums.TextAlignment;
import io.github.wind_tunnel.ENums.Colours;
import io.github.wind_tunnel.ENums.Solver;
import io.github.wind_tunnel.ENums.TextSize;

public class SettingsMenu implements Menu {
    private final Settings settings;
    private final MenuUtil util;
    private final LatticeBoltzmannCFDSolver cfdSolver;
    private final DecimalFormat decimalFormat;
    private final ImportFile fileImporter;

    private final Menu keybindsMenu;
    private final Menu importFileMenu;

    private Rectangle backButton;
    private Rectangle keybindsButton;
    private Rectangle importFileButton;

    private final Rectangle[] resolutionButtons = new Rectangle[2];
    private float resolutionTextX = 0;
    private final Rectangle[] solverButtons = new Rectangle[2];
    private float solverTextX = 0;
    private final Rectangle[] flowSpeedButtons = new Rectangle[2];
    private final Rectangle[] viscosityButtons = new Rectangle[2];
    private final Rectangle[] plotButtons = new Rectangle[2];
    private float plotTextX = 0;

    private Rectangle barrierShapesButton;
    private boolean renderDropdown = false;
    private final String[] barrierShapeValues = {"short_line", "long_line", "diagonal", "shallow_diagonal", "small_circle", "large_circle", "line_with_spoiler", "circle_with_spoiler", "right_angle", "wedge", "airfoil"};
    private final Rectangle[] barrierShapesDropdownButtons = new Rectangle[barrierShapeValues.length];

    private final Rectangle[] buttons = new Rectangle[12];
    private Rectangle clearBarrierButton;
    private Rectangle showFlowlinesButton;
    private Rectangle renderUIButton;
    private Rectangle renderOnlySelectedZPlaneButton;
    private final Rectangle[] brushSizeButtons = new Rectangle[2];
    private float brushSizeTextX = 0;

    private final Texture backIcon;
    private final Texture settingsIcon;
    private final Texture keybindsIcon;
    private final Texture importFileIcon;
    private final Texture checkBoxTrue;
    private final Texture checkBoxFalse;

    private String resolutionZValue;

    public SettingsMenu(Menu keybindsMenu, Menu importFileMenu) {
        this.util = new MenuUtil();
        this.settings = Settings.getInstance();
        this.cfdSolver = LatticeBoltzmannCFDSolver.getInstance();
        this.fileImporter = new ImportFile();

        this.keybindsMenu = keybindsMenu;
        this.importFileMenu = importFileMenu;

        this.decimalFormat = new DecimalFormat("0.000");

        this.backIcon = util.loadIcon("back");
        this.settingsIcon = util.loadIcon("settings");
        this.keybindsIcon = util.loadIcon("keybinds");
        this.importFileIcon = util.loadIcon("folder");
        this.checkBoxTrue = util.loadIcon("checkBoxTrue");
        this.checkBoxFalse = util.loadIcon("checkBoxFalse");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
            backButton = util.getHitbox(57.5f, 1022.5f, 75, 75);
            keybindsButton = util.getHitbox(57.5f, 57.5f, 75, 75);
            importFileButton = util.getHitbox(57.5f, 152.5f, 75, 75);

            buttons[0] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 742.5f, 600, 75, 16); // l1
            buttons[1] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 642.5f, 600, 75, 16); // l2
            buttons[2] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 542.5f, 600, 75, 16); // l3
            buttons[3] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 442.5f, 600, 75, 16); // l4
            buttons[4] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 342.5f, 600, 75, 16); // l5

            buttons[5] = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 742.5f, 600, 75, 16); // r1
            barrierShapesButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 642.5f, 600, 75, 16); // r2
            clearBarrierButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 542.5f, 600, 75, 16); // r3
            showFlowlinesButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 442.5f, 600, 75, 16); // r4
            renderUIButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 342.5f, 600, 75, 16); // r5
            if (settings.getSolver().equals(Solver.THREE_D)) {
                renderOnlySelectedZPlaneButton = util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 242.5f, 600, 75, 16); // r6
            } else {
                renderOnlySelectedZPlaneButton = util.renderRoundedRectangle(sr, Colours.BG.get(), 1320, 242.5f, 600, 75, 16); // r6
            }
            buttons[6] = barrierShapesButton;
            buttons[7] = clearBarrierButton;
            buttons[8] = showFlowlinesButton;
            buttons[9] = renderUIButton;
            buttons[10] =  renderOnlySelectedZPlaneButton;
            buttons[11] = importFileButton;

            resolutionButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 742.5f, 12, 90);
            resolutionButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), resolutionTextX-40, 742.5f, 12, 270);

            solverButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 1585, 742.5f, 12, 90);
            solverButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), solverTextX-40, 742.5f, 12, 270);

            flowSpeedButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 642.5f, 12, 90);
            flowSpeedButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 665, 642.5f, 12, 270);

            viscosityButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 542.5f, 12, 90);
            viscosityButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 665, 542.5f, 12, 270);

            plotButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 442.5f, 12, 90);
            plotButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), plotTextX-40, 442.5f, 12, 270);

            brushSizeButtons[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 342.5f, 12, 90);
            brushSizeButtons[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), brushSizeTextX-40, 342.5f, 12, 270);

            if (renderDropdown) {
                util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 1585, 642.5f, 12, 0);
                util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 605-(0.5f*50*barrierShapeValues.length), 600, 50*barrierShapeValues.length, 16);
            } else {
                util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 1585, 642.5f, 12, 180);
            }
        sr.end();

        batch.begin();
            util.renderText(batch, "settings", Colours.TEXT.get(), util.getScreenDimensions().x/2, 953, TextSize.MENU_TITLE.get(), TextAlignment.CENTRE);

            util.renderText(batch, "resolution", Colours.TEXT.get(), 320, 742.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // l1
            util.renderText(batch, "flow speed", Colours.TEXT.get(), 320, 642.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // l2
            util.renderText(batch, "viscosity", Colours.TEXT.get(), 320, 542.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // l3
            util.renderText(batch, "plot", Colours.TEXT.get(), 320, 442.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // l4
            util.renderText(batch, "brush size", Colours.TEXT.get(), 320, 342.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // l5

            util.renderText(batch, "solver", Colours.TEXT.get(), 1040, 742.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r1
            util.renderText(batch, "barrier shapes", Colours.TEXT.get(), 1040, 642.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r2
            if (!renderDropdown) {
                util.renderText(batch, "clear barriers", Colours.TEXT.get(), 1040, 542.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r3
                util.renderText(batch, "show flowlines", Colours.TEXT.get(), 1040, 442.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r4
                util.renderText(batch, "render ui", Colours.TEXT.get(), 1040, 342.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r5
                if (settings.getSolver().equals(Solver.THREE_D)) {
                    util.renderText(batch, "only render selected plane", Colours.TEXT.get(), 1040, 242.5f, TextSize.TEXT.get(), TextAlignment.LEFT); // r6
                }
            }

            if (settings.getSolver().equals(Solver.TWO_D)) {
                resolutionZValue = "";
                settings.setResolution(new Vector3(settings.getResolution().x, settings.getResolution().y, 1));
            } else {
                resolutionZValue = "x" + (int) settings.getResolution().z;
            }

            resolutionTextX = util.renderText(batch, (int) settings.getResolution().x + "x" + (int) settings.getResolution().y + resolutionZValue, Colours.TEXT.get(), 825, 742.5f, TextSize.TEXT.get(), TextAlignment.RIGHT); // l1 value
            util.renderText(batch, decimalFormat.format(settings.getFlowSpeed()), Colours.TEXT.get(), 765, 642.5f, TextSize.TEXT.get(), TextAlignment.CENTRE); // l2 value
            util.renderText(batch, decimalFormat.format(settings.getViscosity()), Colours.TEXT.get(), 765, 542.5f, TextSize.TEXT.get(), TextAlignment.CENTRE); // l3 value
            plotTextX = util.renderText(batch, settings.getPlotName(), Colours.TEXT.get(), 825, 442.5f, TextSize.TEXT.get(), TextAlignment.RIGHT); // l4 value
            brushSizeTextX = util.renderText(batch, "" + settings.getBrushSize(), Colours.TEXT.get(), 825, 342.5f, TextSize.TEXT.get(), TextAlignment.RIGHT); // l5 value

            String solverName = "uh oh, no solver";
            if (settings.getSolver().equals(Solver.TWO_D)) {solverName = "2D LBM";}
            else if (settings.getSolver().equals(Solver.THREE_D)) {solverName = "3D LBM";}
            solverTextX = util.renderText(batch, solverName, Colours.TEXT.get(), 1545, 742.5f, TextSize.TEXT.get(), TextAlignment.RIGHT); // r1 value

            if (renderDropdown) {
                for (int count=0; count<barrierShapeValues.length; count++) {
                    util.renderText(batch, barrierShapeValues[count], Colours.TEXT.get(), 1040, 580-(50*count), TextSize.TEXT.get(), TextAlignment.LEFT);
                    barrierShapesDropdownButtons[count] = new Rectangle(1020, 580-(50*count)-25, 600, 50);
                }
            }

            util.renderIcon(batch, backIcon, 57.5f, 1022.5f);
            util.renderIcon(batch, settingsIcon, 1862.5f, 57.5f);
            util.renderIcon(batch, keybindsIcon, 57.5f, 57.f);
            util.renderIcon(batch, importFileIcon, 57.5f, 152.5f);

            if (!renderDropdown) {
                if (settings.getShowFlowLines()) {
                    util.renderIcon(batch, checkBoxTrue, 1585, 442.5f);
                } else {
                    util.renderIcon(batch, checkBoxFalse, 1585, 442.5f);
                }
                if (settings.getRenderUI()) {
                    util.renderIcon(batch, checkBoxTrue, 1585, 342.5f);
                } else {
                    util.renderIcon(batch, checkBoxFalse, 1585, 342.5f);
                }
                if (settings.getSolver().equals(Solver.THREE_D)) {
                    if (settings.getRenderOnlySelectedZPlane()) {
                        util.renderIcon(batch, checkBoxTrue, 1585, 242.5f);
                    } else {
                        util.renderIcon(batch, checkBoxFalse, 1585, 242.5f);
                    }
                }
            }
        batch.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
            util.renderLockedSettings(sr, buttons);
        sr.end();
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        // lockedSettings: resolution, flowspeed, viscosity, plot, brushSize, solver, barrierShapes, clearBarriers, showFlowLines, renderUI, renderSelectedZPlane
        if (!settings.getLockedSettingAt(0) && util.isButtonClicked(resolutionButtons[0])) {settings.cycleResolutionOptions(1);}
        if (!settings.getLockedSettingAt(0) && util.isButtonClicked(resolutionButtons[1])) {settings.cycleResolutionOptions(-1);}

        if (!settings.getLockedSettingAt(5) && util.isButtonClicked(solverButtons[0])) {settings.changeSolver();}
        if (!settings.getLockedSettingAt(5) && util.isButtonClicked(solverButtons[1])) {settings.changeSolver();}

        if (!settings.getLockedSettingAt(1) && util.isButtonClicked(flowSpeedButtons[0]) && settings.getFlowSpeed() < 0.120f) {settings.setFlowSpeed(settings.getFlowSpeed()+0.005f); settings.setFlowSpeed(Math.round(settings.getFlowSpeed()*1000)/1000f);}
        if (!settings.getLockedSettingAt(1) && util.isButtonClicked(flowSpeedButtons[1]) && settings.getFlowSpeed() > 0.025f) {settings.setFlowSpeed(settings.getFlowSpeed()-0.005f); settings.setFlowSpeed(Math.round(settings.getFlowSpeed()*1000)/1000f);}

        if (!settings.getLockedSettingAt(2) && util.isButtonClicked(viscosityButtons[0]) && settings.getViscosity() < 0.200f) {settings.setViscosity(settings.getViscosity()+0.005f); settings.setViscosity(Math.round(settings.getViscosity()*1000)/1000f);}
        if (!settings.getLockedSettingAt(2) && util.isButtonClicked(viscosityButtons[1]) && settings.getViscosity() > 0.005f) {settings.setViscosity(settings.getViscosity()-0.005f); settings.setViscosity(Math.round(settings.getViscosity()*1000)/1000f);}

        if (!settings.getLockedSettingAt(3) && util.isButtonClicked(plotButtons[0])) {settings.setPlot((settings.getPlot()+1)%settings.getPlotValues().length);}
        if (!settings.getLockedSettingAt(3) && util.isButtonClicked(plotButtons[1])) {settings.setPlot(Math.floorMod(settings.getPlot()-1, settings.getPlotValues().length));}

        if (!settings.getLockedSettingAt(4) && util.isButtonClicked(brushSizeButtons[0])) {settings.changeBrushSize(1);}
        if (!settings.getLockedSettingAt(4) && util.isButtonClicked(brushSizeButtons[1])) {settings.changeBrushSize(-1);}

        if (!renderDropdown) {
            if (!settings.getLockedSettingAt(7) && util.isButtonClicked(clearBarrierButton)) {cfdSolver.removeAllBarriers(); return;}
            if (!settings.getLockedSettingAt(8) && util.isButtonClicked(showFlowlinesButton)) {settings.setShowFlowLines(!settings.getShowFlowLines());}
            if (!settings.getLockedSettingAt(9) && util.isButtonClicked(renderUIButton)) {settings.setRenderUI(!settings.getRenderUI());}
            if (settings.getSolver().equals(Solver.THREE_D)) {
                if (!settings.getLockedSettingAt(10) && util.isButtonClicked(renderOnlySelectedZPlaneButton)) {settings.setRenderOnlySelectedZPlane(!settings.getRenderOnlySelectedZPlane());}
            }
        }

        if (renderDropdown) {
            for (int count=0; count<barrierShapeValues.length; count++) {
                if (util.isButtonClicked(barrierShapesDropdownButtons[count])) {
                    renderDropdown = false;
                    if (fileImporter.importFile(fileImporter.getPresetBarrierFolder()+barrierShapeValues[count]+".bmp", true)) {
                        navigator.back();
                    }
                    break;
                }
            }
        }
        if (!settings.getLockedSettingAt(6) && util.isButtonClicked(barrierShapesButton)) {renderDropdown = !renderDropdown;}

        if (util.isButtonClicked(backButton)) {
            navigator.back();
        }
        if (util.isButtonClicked(keybindsButton)) {
            navigator.open(keybindsMenu);
        }
        if (!settings.getLockedSettingAt(11) && util.isButtonClicked(importFileButton)) {
            navigator.open(importFileMenu);
        }
    }
    @Override
    public void onExit() {
        renderDropdown = false;
    }
}
