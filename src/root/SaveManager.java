package root;

import com.google.gson.Gson;
import java.io.*;

public class SaveManager {
    private static final String SAVE_FILE = "save.json";
    private static final Gson gson = new Gson();

    public static void saveGame(Tetris game) {
        if (game.isGameOver()) return;
        try (Writer writer = new FileWriter(SAVE_FILE)) {
            SaveData data = new SaveData();
            data.fieldMatrix = game.getField().getMatrix();
            data.figureMatrix = game.getFigure().getMatrix();
            data.figureX = game.getFigure().getX();
            data.figureY = game.getFigure().getY();
            data.score = game.getScore();
            data.gameOver = game.isGameOver();

            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static SaveData loadGame() {
        try (Reader reader = new FileReader(SAVE_FILE)) {
            return gson.fromJson(reader, SaveData.class);
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean hasSave() {
        return new File(SAVE_FILE).exists();
    }

    public static void deleteSave() {
        new File(SAVE_FILE).delete();
    }
}
