package io.github.wind_tunnel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import io.github.wind_tunnel.ENums.Solver;

public class Keybinds {

    private final Settings settings;
    private final LatticeBoltzmannCFDSolver cfdSolver;
    private final ThreeDimensionalRenderer renderer;

    private Vector3 cellPosition = new Vector3();
    private Vector2 mouse = new Vector2();

    private final int[] binds = {
        Input.Keys.W, Input.Keys.S, Input.Keys.A, Input.Keys.D, // rotation of the simulation area in 3D, forwards, backwards, left, right
        Input.Keys.UP, Input.Keys.DOWN, // zoom in 3D, zoom in, zoom out
        Input.Keys.SPACE, Input.Keys.RIGHT, // pause/run the simulation, step the simulation (when paused)
        Input.Keys.R, // clear all barriers
        Input.Buttons.LEFT, Input.Buttons.RIGHT, // draw/erase barriers
        Input.Keys.V, // show/hide the flow lines
        Input.Keys.E, // initialise the fluid
        Input.Keys.EQUALS, Input.Keys.MINUS, // change brush size
        Input.Keys.F, // fill enclosed shapes
        Input.Keys.TAB, // render UI
    };

    private static Keybinds instance;

    public static Keybinds getInstance() {
        if (instance == null) {
            instance = new Keybinds();
        }
        return instance;
    }

    private Keybinds() {
        settings = Settings.getInstance();
        cfdSolver = LatticeBoltzmannCFDSolver.getInstance();
        renderer = new ThreeDimensionalRenderer();
    }

    public void checkForKeyPresses() {
        if (settings.getRenderSubmitScore()) {return;}

        if (settings.getSolver().equals(Solver.THREE_D)) {
            if (Gdx.input.isKeyPressed(binds[0])) {
                settings.setRotationAnglesX((float) (settings.getRotationAnglesX()-(Math.PI/180)));
            }
            if (Gdx.input.isKeyPressed(binds[1])) {
                settings.setRotationAnglesX((float) (settings.getRotationAnglesX()+(Math.PI/180)));
            }
            if (Gdx.input.isKeyPressed(binds[2])) {
                settings.setRotationAnglesY((float) (settings.getRotationAnglesY()+(Math.PI/180)));
            }
            if (Gdx.input.isKeyPressed(binds[3])) {
                settings.setRotationAnglesY((float) (settings.getRotationAnglesY()-(Math.PI/180)));
            }
            if (Gdx.input.isKeyPressed(binds[4])) {
                settings.setCameraDistance(settings.getCameraDistance()-1);
            }
            if (Gdx.input.isKeyPressed(binds[5])) {
                settings.setCameraDistance(settings.getCameraDistance()+1);
            }
        }
        if (Gdx.input.isKeyJustPressed(binds[6])) {
            settings.setSimulationRunning(!settings.getSimulationRunning());
        }
        if (Gdx.input.isKeyJustPressed(binds[7])) {
            if (!settings.getSimulationRunning()) {
                cfdSolver.doStep();
            }
        }
        if (Gdx.input.isKeyJustPressed(binds[8])) {
            cfdSolver.removeAllBarriers();
        }
        if (Gdx.input.isKeyJustPressed(binds[11])) {
            settings.setShowFlowLines(!settings.getShowFlowLines());
        }
        if (Gdx.input.isKeyJustPressed(binds[12])) {
            cfdSolver.initialiseFluid();
        }
        if (Gdx.input.isKeyJustPressed(binds[13])) {
            settings.changeBrushSize(1);
        }
        if (Gdx.input.isKeyJustPressed(binds[14])) {
            settings.changeBrushSize(-1);
        }
        if (Gdx.input.isKeyJustPressed(binds[15])) {
            mouse.set(Gdx.input.getX(), Gdx.graphics.getHeight()-Gdx.input.getY());
            if (settings.getSolver().equals(Solver.THREE_D)) {
                cellPosition = renderer.getIntersectionBetweenPlaneAnd(mouse);
                if (cellPosition == null) {return;}
                cellPosition.x = Math.round(cellPosition.x+settings.getResolution().x/2);
                cellPosition.y = Math.round(cellPosition.y+settings.getResolution().y/2);
                cellPosition.z = Math.round(cellPosition.z+settings.getResolution().z/2);
            } else {
                if (cellPosition == null) {cellPosition = new Vector3();}
                cellPosition.x = Math.round(((mouse.x-(cfdSolver.getCellDimensions()/2f))/Gdx.graphics.getWidth())*settings.getResolution().x);
                cellPosition.y = Math.round(((mouse.y-(cfdSolver.getCellDimensions()/2f))/Gdx.graphics.getHeight())*settings.getResolution().y);
                cellPosition.z = 0;
            }
            cfdSolver.fillEnclosedShapes(cfdSolver.cellIndexAt((int) cellPosition.x, (int) cellPosition.y, (int) cellPosition.z), true, false);
        }
        if (Gdx.input.isKeyJustPressed(binds[16])) {
            settings.setRenderUI(!settings.getRenderUI());
        }
    }

    public int[] getBinds() {return this.binds;}
    public int getBindAt(int index) {return this.binds[index];}
}
