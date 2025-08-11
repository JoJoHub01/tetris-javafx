package root;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighScoreManager {
    private static final String FILE_NAME = "highscores.json";
    private static final int MAX_SCORES = 10;

    public static List<Integer> loadScores() {
        try (FileReader reader = new FileReader(FILE_NAME)) {
            Type listType = new TypeToken<List<Integer>>() {}.getType();
            List<Integer> scores = new Gson().fromJson(reader, listType);
            return (scores != null) ? scores : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void saveScore(int score) {
        List<Integer> scores = loadScores();

        if (!scores.contains(score)) {
            scores.add(score);
        }

        scores.sort(Comparator.reverseOrder());
        if (scores.size() > MAX_SCORES) {
            scores = scores.subList(0, MAX_SCORES);
        }
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            new Gson().toJson(scores, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
