package root;

public class Figure {
    private int x;
    private int y;
    private int[][] matrix;
    private Field field;

    public Figure(int x, int y, int[][] matrix, Field field) {
        this.x = x;
        this.y = y;
        this.matrix = matrix;
        this.field = field;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int[][] getMatrix() {
        return matrix;
    }
    public void left(){
        x--;
        if (!isCurrentPositionAvailable())
            x++;
    }

    public void right(){
        x++;
        if (!isCurrentPositionAvailable())
            x--;
    }

    public void up(){
        y--;
    }

    public void down(){
        y++;
    }

    public void rotate(){
        int size = matrix.length;
        int[][] rotated = new int[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                rotated[j][size - 1 - i] = matrix[i][j];
            }
        }

        int[][] oldMatrix = matrix;
        matrix = rotated;
        if (!isCurrentPositionAvailable()) {
            matrix = oldMatrix; // откат
        }
    }

    public void downMaximum(){
        while (isCurrentPositionAvailable()) {
            y++;
        }

        y--;
    }

    public boolean isCurrentPositionAvailable(){

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (matrix[i][j] == 1) {
                    if (y + i >= field.getHeight())
                        return false;

                    Integer value = field.getValue(x + j, y + i);
                    if (value == null || value == 1)
                        return false;
                }
            }
        }

        return true;
    }

    public void landed(){

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (matrix[i][j] == 1)
                    field.setValue(x + j, y + i, 1);
            }
        }
    }

}
