package io.github.wind_tunnel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.FileWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;

public class Leaderboard {
    private Settings settings;
    private Levels levels;

    private String leaderboardsFolder = "assets/leaderboards/";

    private FileHandle file;
    private Writer fileWriter;
    private String[] contents;
    private String[] lineList;
    private String[][] RLEbarriers;

    private ArrayList<String[]> positions = new ArrayList<>();
    private boolean[] solution;
    private int index;

    public Leaderboard() {
        settings = Settings.getInstance();
        levels = new Levels();
    }

    public boolean[] loadSolution(int levelNumber, int position) {
        solution = new boolean[levels.getLevelNumOfCells(levelNumber)];
        positions = getAllPositions(levelNumber);
        if (position < 0 || position >= positions.size()) {return solution;}

        index = 0;
        for (String line : positions.get(position)[2].split("\\s+")) { // line = 0x90
            lineList = line.split("x"); // stored in the format: {0, 90}
            if (lineList.length != 2) {return solution;}
            /*
            if the lineList[0] is a 0, its empty space so set to false
            if the lineList[0] is a 1, it's a barrier so set to true
             */
            for (int count=index; count<index+Integer.parseInt(lineList[1]) && count<solution.length; count++) {
                solution[count] = lineList[0].equals("1");
            }
            index += Integer.parseInt(lineList[1]);
        }
        return solution;
    }

    public ArrayList<String[]> getAllPositions(int levelNumber) {
        positions.clear();

        file = Gdx.files.internal(leaderboardsFolder + levelNumber + ".txt");
        if (!file.exists()) {return positions;}

        contents = file.readString().split("\\r?\\n"); // split at every new line

        for (String line : contents) {
            if (line.isEmpty()) {continue;}

            lineList = line.split("\\s\\|\\s"); // splits by " | "
            if (lineList.length != 3) {continue;} // needs name score solution
            positions.add(lineList);
        }

        return bubbleSort(positions);
    }

    public ArrayList<String[]> bubbleSort(ArrayList<String[]> list) {
        String[] temp;
        boolean swapped;

        for (int count=0; count<list.size()-1; count++) {
            swapped = false;
            for (int count1=0; count1<list.size()-count-1; count1++) {
                if (Double.parseDouble(list.get(count1)[1]) < Double.parseDouble(list.get(count1+1)[1])) {
                    temp = list.get(count1);
                    list.set(count1, list.get(count1+1));
                    list.set(count1+1, temp);
                    swapped = true;
                }
            }
            // if no elements were swapped by inner loop, break
            if (!swapped) {break;}
        }
        return list;
    }

    public void add(int levelNumber, String name, double score) {
        file = Gdx.files.internal(leaderboardsFolder + levelNumber + ".txt");
        if (!file.exists()) {return;}

        try {
            fileWriter = new FileWriter(leaderboardsFolder + levelNumber + ".txt", true);
            fileWriter.append(name).append(" | ").append(String.valueOf(score));
            fileWriter.write(System.lineSeparator());
            fileWriter.flush();
            fileWriter.close();
        } catch (Exception e) {
            System.out.println("uh oh, sum ting wong");
        }
    }

    public String getLeaderboardsFolder() {return this.leaderboardsFolder;}
    public void setLeaderboardsFolder(String leaderboardsFolder) {this.leaderboardsFolder = leaderboardsFolder;}
}
