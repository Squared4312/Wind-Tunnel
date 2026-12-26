package io.github.wind_tunnel;

import com.badlogic.gdx.math.Vector3;
import io.github.wind_tunnel.ENums.Solver;

public class Levels {
    private final Settings settings;
    private final LatticeBoltzmannCFDSolver cfdSolver;
    private final ShapeDrawer shapeDrawer;
    private final ImportFile fileImporter;

    private int levelNumber;
    private final String levelsFolder;

    // {index of resolution in settings.getResolutionValues(), 0=2D 1=3D, max barriers}
    private final int[][] levelData = {{2, 0, 100}, {2, 0, 100}, {3, 0, 100}, {3, 0, 100}, {2, 0, 100}, {4, 0, 200}, {2, 0, 100}, {2, 0, 100}, {4, 0, 200}, {4, 0, 200}};
    private int z;

    // lockedSettings: resolution, flowspeed, viscosity, plot, brushSize, solver, barrierShapes, clearBarriers, showFlowLines, renderUI, renderSelectedZPlane

    public Levels() {
        settings = Settings.getInstance();
        cfdSolver = LatticeBoltzmannCFDSolver.getInstance();
        shapeDrawer = new ShapeDrawer();
        fileImporter = new ImportFile();
        levelsFolder = fileImporter.getLevelsFolder();
    }

    public void loadSelectedLevel() {
        settings.reset();
        levelNumber = settings.getLevelNumber();

        if (levelData[levelNumber-1][1] == 0) { // 2D
            z = 1;
        } else {
            z = settings.getResolutionValues()[levelData[levelNumber-1][1]][1];
        }
        settings.setResolution(new Vector3(settings.getResolutionValues()[levelData[levelNumber-1][0]][0], settings.getResolutionValues()[levelData[levelNumber-1][0]][1], z));

        if (levelData[levelNumber-1][1] == 0) {
            settings.setSolver(Solver.TWO_D);
        } /*else {
            settings.setSolver(Solver.THREE_D);
        }*/

        cfdSolver.initialiseFluid();
        settings.resetLockedSettings();
        settings.changeBrushSizeAndCameraDistanceAndSelectedZPlane();

        settings.setLoadedLevel(false);
        cfdSolver.removeAllBarriers();
        settings.setLoadedLevel(true);

        settings.setFlowSpeed(0.100f);
        settings.setViscosity(0.015f);
        settings.setLockedSettingAt(0, true);
        settings.setLockedSettingAt(5, true);
        settings.setLockedSettingAt(1, true);
        settings.setLockedSettingAt(2, true);
        settings.setLockedSettingAt(6, true);
        settings.setLockedSettingAt(11, true);

        settings.setAvailableBarriers(levelData[levelNumber-1][2]);
        settings.setMaxBarriers(levelData[levelNumber-1][2]);

        settings.resetFixedBarriers();
        /*
        level ideas:
        1: vertical line
        2: circle
        3: airfoil
        4: pizza slice
        5: apple
        6: car
        7: stick man
        8: smiley face (verity)
        9: "hello world" as text
        10: troll face

        11: cube
        */
        settings.setLoadedLevel(false); // don't count the fixed barriers as part of the available barriers
        if (levelNumber == 1) {
            shapeDrawer.line(new Vector3(50, 30, 0), new Vector3(50, 42, 0), true);
        } else if (levelNumber == 2) {
            shapeDrawer.circle(48, 36, 0, 8, true, true);
        } else if (levelNumber == 3) {
            fileImporter.loadBitmap(levelsFolder + "airfoil.bmp", true, true);
        } else if (levelNumber == 4) {
            fileImporter.loadBitmap(levelsFolder + "pizza_slice.bmp", true, false);
        } else if (levelNumber == 5) {
            fileImporter.loadBitmap(levelsFolder + "apple.bmp", true, true);
        } else if (levelNumber == 6) {
            fileImporter.loadBitmap(levelsFolder + "f1_car.bmp", true, false);
        } else if (levelNumber == 7) {
            fileImporter.loadBitmap(levelsFolder + "stickman.bmp", true, true);
        } else if (levelNumber == 8) {
            fileImporter.loadBitmap(levelsFolder + "nerd_face.bmp", true, false);
        } else if (levelNumber == 9) {
            fileImporter.loadBitmap(levelsFolder + "hello_world.bmp", true, false);
        } else if (levelNumber == 10) {
            fileImporter.loadBitmap(levelsFolder + "trollface.bmp", true, false);
        } /*else if (levelNumber == 11) {
            fileImporter.loadOBJModel(levelsFolder + "cube.obj", true, true);
        }*/
        settings.setLoadedLevel(true);
        settings.setBrushSize(1);
    }

    public int[] getLevelResolution(int number) {
        return settings.getResolutionValues()[levelData[number][0]];
    }

    public int getLevelNumOfCells(int number) {
        if (levelData[number][1] == 0) {z = 1;}
        else {z = settings.getResolutionValues()[levelData[levelNumber-1][1]][1];}
        return settings.getResolutionValues()[levelData[number][0]][0] * settings.getResolutionValues()[levelData[number][0]][1] * z;
    }
}
