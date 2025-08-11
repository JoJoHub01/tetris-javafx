package root;


public class Tetris {
    private Field field;
    private Figure figure;

    private boolean isGameOver;
    private int score = 0;

    public Tetris(int width, int height) {
        field = new Field(width, height);
        /*figure = null;*/
    }

    public Field getField() {
        return field;
    }

    public Figure getFigure() {
        return figure;
    }

    public void step(){
        figure.down();
        if (!figure.isCurrentPositionAvailable()) {
            figure.up();
            figure.landed();
            score += field.removeFullLines() * 100;
            figure = FigureFactory.createRandomFigure(field.getWidth() / 2, 0, field);
            if (!figure.isCurrentPositionAvailable()) {
                isGameOver = true;
            }
        }
    }

    public void init() {
        figure = FigureFactory.createRandomFigure(field.getWidth() / 2, 0, field);
        if (!figure.isCurrentPositionAvailable()) {
            isGameOver = true;
        }
    }

    public void processInput(String input) {
        switch (input) {
            case "LEFT" -> figure.left();
            case "RIGHT" -> figure.right();
            case "DOWN" -> figure.downMaximum();
            case "ROTATE" -> figure.rotate();
        }
    }

    public long getDelay() {
        return Math.max(100, 300 - (score / 500) * 10);
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public void loadFromSave(SaveData data) {
        field.setMatrix(data.fieldMatrix);
        figure = new Figure(data.figureX, data.figureY, data.figureMatrix, field);
        score = data.score;
        isGameOver = data.gameOver;
    }
}
