import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Game2048 {

    private int[][] grid = null;
    private int moves = 0;
    int rows = 4;
    int cols = 4;
    int score;
    boolean[] combinedIndices;

    public static void main(String[] args) {
        System.out.println("Welcome to 2048!");
        Game2048 game = new Game2048();
        game.startGame();
        Scanner scanner = new Scanner(System.in);
        String response = "";
        while (true) {
            System.out.println("\nWould you like to play again? (y/n)");
            while (true) {
                try {
                    response = scanner.next().toLowerCase();
                    if (response.equals("n") || response.equals("y")) {
                        break;
                    } else {
                        System.out.println("Invalid Input");
                    }
                } catch (NoSuchElementException e) {
                    System.out.println("Invalid Input");
                }
            }
            if (response.equals("y")) {
                game.startGame();
            } else { break; }
        }
        System.out.print("\nGoodbye!");
    }

    private void startGame() {
        score = 0;
        grid = new int[4][4];
        moves = 0;
        System.out.println("\nNew Game!");
        addTiles(2);
        showBoard();
        System.out.println("Slide Tiles With WASD\nQuit: Q  Show Board: P");
        while (true) {
            moves++;
            if (playerMove() == 0) {
                return;
            }
            addTiles();
            showBoard();
        }
    }

    private void addTiles(int amount) {

        ArrayList<Integer> openSpotIndices = new ArrayList<>();

        /*
         * Iterate through the grid and add the indexes from 0-16
         */
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 0) {
                    openSpotIndices.add(i * 4 + j);
                }
            }
        }

        while (amount > 0 && !openSpotIndices.isEmpty()) {
            int randomIndex = (int) (Math.random() * openSpotIndices.size());
            int openIndex = openSpotIndices.get(randomIndex);
            int numberToAdd = 2;
            if (Math.random() > 0.8) numberToAdd = 4; //The real 2048 has a 20% chance to add a 4 tile, and 80% to add a 2 tile
            grid[openIndex / 4][openIndex % 4] = numberToAdd;
            openSpotIndices.remove(randomIndex);
            amount--;
        }
    }

    private void addTiles() {
        addTiles(1);
    }

    private void showBoard() {
        System.out.println();
        int[] highestLengthPerCol = new int[cols];
        for (int i = 0; i < grid[0].length; i++) { // Record the largest character int per column to align the board better when printing
            int currentMax = 1;
            for (int j = 0; j < grid.length; j++) {
                if (intLength(grid[j][i]) > currentMax) {
                    currentMax = intLength(grid[j][i]);
                }
            }
            highestLengthPerCol[i] = currentMax + 1;
        }
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                System.out.print(grid[i][j] + spaces(highestLengthPerCol[j] - intLength(grid[i][j])));
            }
            System.out.println();
        }
        System.out.println();
    }

    private String spaces(int amount) {
        String result = "";
        for (int i = 0; i < amount; i++) {
            result += " ";
        }
        return result;
    }

    private int intLength(int num) {
        return String.valueOf(num).length();
    }

    private int playerMove() {
        if (gameOver()) {
            System.out.println(String.format("Game Over!\n\nMoves: %d\nScore: %d", moves, score));
            return 0;
        }
        boolean properMove = false;
        while (!properMove) {
            Scanner scanner = new Scanner(System.in);
            String response;
            System.out.print("Your Move: ");
            try {
                response = scanner.next();
            } catch (NoSuchElementException e) {
                response = "q";
            }
            response = response.toLowerCase();
            switch (response) {
                case "p" -> {
                    System.out.println();
                    showBoard();
                }
                case "q" -> {
                    return 0;
                }
                case "w" -> {
                    slideTilesVertically(-1);
                    properMove = true;
                }
                case "s" -> {
                    slideTilesVertically(1);
                    properMove = true;
                }
                case "a" -> {
                    slideTilesHorizontally(-1);
                    properMove = true;
                }
                case "d" -> {
                    slideTilesHorizontally(1);
                    properMove = true;
                }
                default -> System.out.println("Invalid Input");
            }
        }
        return 1;
    }

    /**
     * Divided the vertical and horizontal slides into two methods. Could've used two dir
     * variables to compact it into one method, but chose to use two methods for easier
     * coding.
     */
    private void slideTilesHorizontally(int dir) {
        int start;
        int end;
        if (dir == 1) {
            start = grid[0].length - 2; // Start sliding one row/col from edge
            end = -1;
        } else {
            start = 1;
            end = grid[0].length;
        }
        for (int i = 0; i < grid.length; i++) {
            /**
             * Array used to track coordinates of tiles that have already combined,
             * as a tile can only combine once per move.
             */
            combinedIndices = new boolean[cols];
            for (int j = start; j != end; j -= dir) {
                int slideIndex = j + dir;
                while (slidesToIndex(i, slideIndex)) {
                    slideIndex += dir;
                }
                if (combinesWith(i, slideIndex, grid[i][j]) && !combinedIndices[slideIndex]) {
                    grid[i][slideIndex] = grid[i][j] * 2;
                    score += grid[i][slideIndex];
                    combinedIndices[slideIndex] = true;
                    grid[i][j] = 0;
                    continue;
                }
                if (slideIndex != j + dir) {
                    grid[i][slideIndex - dir] = grid[i][j];
                    grid[i][j] = 0;
                }
            }
        }
    }

    private void slideTilesVertically(int dir) {
        int start;
        int end;
        if (dir == 1) {
            start = grid.length - 2;
            end = -1;
        } else {
            start = 1;
            end = grid.length;
        }
        for (int i = 0; i < grid[0].length; i++) {
            combinedIndices = new boolean[rows];
            for (int j = start; j != end; j -= dir) {
                int slideIndex = j + dir;
                while (slidesToIndex(slideIndex, i)) {
                    slideIndex += dir;
                }
                if (combinesWith(slideIndex, i, grid[j][i]) && !combinedIndices[slideIndex]) {
                    grid[slideIndex][i] = grid[j][i] * 2;
                    score += grid[slideIndex][i];
                    combinedIndices[slideIndex] = true;
                    grid[j][i] = 0;
                    continue;
                }
                if (slideIndex != j + dir) {
                    grid[slideIndex - dir][i] = grid[j][i];
                    grid[j][i] = 0;
                }
            }
        }
    }

    private boolean slidesToIndex(int row, int col) {
        if (row < 0 || row >= grid.length) {
            return false;
        }
        if (col < 0 || col >= grid[0].length) {
            return false;
        }
        return grid[row][col] == 0;
    }

    private boolean combinesWith(int row, int col, int tile) {
        if (row < 0 || row >= grid.length) {
            return false;
        }
        if (col < 0 || col >= grid[0].length) {
            return false;
        }
        return grid[row][col] == tile;
    }

    private boolean gameOver() {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                // Only check tiles to the right/below since the ones to the left/above them will have already checked them
                if (hasValidMove(i + 1, j, grid[i][j]) || hasValidMove(i, j + 1, grid[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasValidMove(int row, int col, int value) {
        if (row == grid.length || col == grid[0].length) {
            return false;
        }
        return grid[row][col] == 0 || grid[row][col] == value;
    }
}
