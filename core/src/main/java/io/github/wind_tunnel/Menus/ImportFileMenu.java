package io.github.wind_tunnel.Menus;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import io.github.wind_tunnel.*;
import java.util.ArrayList;
import io.github.wind_tunnel.ENums.TextAlignment;
import io.github.wind_tunnel.ENums.Solver;
import io.github.wind_tunnel.ENums.Colours;
import io.github.wind_tunnel.ENums.TextSize;

public class ImportFileMenu implements Menu {
    private final MenuUtil util;
    private final ImportFile fileImporter;

    private Rectangle backButton;
    private Rectangle importButton;
    private Rectangle cancelButton;

    private final Texture backIcon;
    private final Texture importFileIcon;

    private String[] filePaths;
    private Rectangle[] fileButtons;
    private String selectedFile = null;
    private String[] selectedFileData = new String[0];

    private int pageNumber = 1;
    private int totalPages;
    private final Rectangle[] pageArrows = new Rectangle[2];
    private final int modelsPerPage = 9;

    private float y;

    public ImportFileMenu() {
        this.util = new MenuUtil();
        this.fileImporter = new ImportFile();

        this.backIcon = util.loadIcon("back");
        this.importFileIcon = util.loadIcon("folder");
    }

    @Override
    public void render(ShapeRenderer sr, SpriteBatch batch) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
            backButton = util.getHitbox(57.5f, 1022.5f, 75, 75);
            importButton = util.getHitbox(1163.75f, 242.5f, 287.5f, 75);
            cancelButton = util.getHitbox(1476.25f, 242.5f, 287.5f, 75);

            util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 542.5f, 600, 475, 16); // file list

            util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 600, 242.5f, 600, 75, 16); // pages
            pageArrows[0] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 335, 242.5f, 12, 270); // left arrow
            pageArrows[1] = util.renderRoundedTriangle(sr, Colours.TRIANGLE.get(), 865, 242.5f, 12, 90); // right arrow

            util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1320, 542.5f, 600, 475, 16); // selected file

            util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1163.75f, 242.5f, 287.5f, 75, 16); // import
            util.renderRoundedRectangle(sr, Colours.BUTTON_BG.get(), 1476.25f, 242.5f, 287.5f, 75, 16); // cancel
        sr.end();

        batch.begin();
            util.renderText(batch, "import a file", Colours.TEXT.get(), util.getScreenDimensions().x/2, 953, TextSize.MENU_TITLE.get(), TextAlignment.CENTRE);

            fileButtons = new Rectangle[filePaths.length];

            if (filePaths.length == 0) {
                util.renderText(batch, "no files found in", Colours.TEXT.get(), 600, 517.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                util.renderText(batch, fileImporter.getModelsFolder(), Colours.TEXT.get(), 600, 467.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
            } else {
                for (int count=0; count<filePaths.length; count++) {
                    y = 742.5f-(50*(count-(Math.floorDiv(count, modelsPerPage)*modelsPerPage)));
                    if (Math.floorDiv(count, modelsPerPage) == pageNumber-1) {
                        util.renderText(batch, fileImporter.getFileNameAndExtension(filePaths[count]), Colours.TEXT.get(), 320, y, TextSize.TEXT.get(), TextAlignment.LEFT);
                    }
                    fileButtons[count] = new Rectangle(300, y-25, 600, 50);
                }
            }

            if (selectedFile == null) {
                util.renderText(batch, "no file selected", Colours.TEXT.get(), 1320, 542.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
            } else {
                util.renderText(batch, fileImporter.getFileNameAndExtension(selectedFile), Colours.TEXT.get(), 1320, 742.5f, TextSize.TEXT.get(), TextAlignment.CENTRE);
                for (int count=0; count<selectedFileData.length; count++) {
                    util.renderText(batch, selectedFileData[count], Colours.TEXT.get(), 1320, 667.5f-(50*count), TextSize.TEXT.get(), TextAlignment.CENTRE);
                }
            }

            util.renderText(batch, "import", Colours.TEXT.get(), 1163.75f, 242.5f, TextSize.TEXT.get(), TextAlignment.CENTRE); // import
            util.renderText(batch, "cancel", Colours.TEXT.get(), 1476.25f, 242.5f, TextSize.TEXT.get(), TextAlignment.CENTRE); // cancel

            util.renderText(batch, "page " + pageNumber + "/" + totalPages, Colours.TEXT.get(), 600, 242.5f, TextSize.TEXT.get(), TextAlignment.CENTRE); // pages

            util.renderIcon(batch, backIcon, 57.5f, 1022.5f);
            util.renderIcon(batch, importFileIcon, 57.5f, 57.5f);
        batch.end();
    }

    @Override
    public void checkIfButtonsClicked(MenuNavigator navigator) {
        if (selectedFile != null && util.isButtonClicked(importButton)) {
            if (fileImporter.importFile(selectedFile, false)) { // skips the setting menu to go back to either freeplay or mainMenu
                navigator.back();
                navigator.back();
            }
        }
        if (util.isButtonClicked(cancelButton)) {
            selectedFile = null;
        }

        for (int count=0; count<filePaths.length; count++) {
            if (Math.floorDiv(count, modelsPerPage) == pageNumber-1 && util.isButtonClicked(fileButtons[count])) {
                selectFile(filePaths[count]);
                break;
            }
        }

        if (util.isButtonClicked(pageArrows[0]) && pageNumber > 1) {pageNumber -= 1;}
        if (util.isButtonClicked(pageArrows[1]) && pageNumber < totalPages) {pageNumber += 1;}

        if (util.isButtonClicked(backButton)) {
            navigator.back();
        }
    }

    @Override
    public void onEnter() {
        filePaths = fileImporter.getAllFilePaths();
        totalPages = Math.max(1, (filePaths.length+modelsPerPage-1)/modelsPerPage);
        selectedFile = null;
        pageNumber = 1;
    }

    public void selectFile(String filePath) {
        // get all the data about the selectedFile when it's selected, not every frame
        selectedFile = filePath;
        Solver modelType = fileImporter.getModelType(selectedFile);
        String solverName = "uh oh, no solver";
        if (modelType.equals(Solver.TWO_D)) {solverName = "2D";}
        else if (modelType.equals(Solver.THREE_D)) {solverName = "3D";}

        if (modelType.equals(Solver.TWO_D)) {
            selectedFileData = new String[]{
                "resolution: " + (int) fileImporter.getModelResolution(selectedFile).x + "x" + (int) fileImporter.getModelResolution(selectedFile).y,
                "type: " + solverName,
                "barriers: " + fileImporter.getModelBarriers(selectedFile)
            };
        } else if (modelType.equals(Solver.THREE_D)) {
            ArrayList<Vector3> vertices = fileImporter.getVerticesFromOBJModel(filePath);
            ArrayList<int[]> faces = fileImporter.getFacesFromOBJModel(filePath);

            if (vertices == null || faces == null) {
                selectedFileData = new String[]{
                    "type: " + solverName,
                    "file can't be read"
                };
            } else {
                selectedFileData = new String[]{
                    "type: " + solverName,
                    "vertices: " + vertices.size(),
                    "faces: " + faces.size()
                };
            }
        }
    }
}
