import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Game2048 {

    private int[][] grid = null;
    private boolean[] combinedIndices;
    private int moves = 0;
    private int score;
    private int rows = 4;
    private int cols = 4;
    private String slideableObstacle = "Disabled"; // Uses String instead of boolean to make things easier to display in the menu, I can just print the variable name
    private String nonSlideableObstacle = "Disabled";
    private int highScore = 0;
    boolean victory;

    public static void main(String[] args) {
        System.out.println("Welcome to 2048!\n");
        Game2048 game = new Game2048();
        while (game.menu()) { } // game.menu() returns false when you quit
    }

    private void startGame() {
        victory = false;
        score = 0;
        grid = new int[rows][cols];
        moves = 0;
        System.out.println("\nNew Game!");
        addTiles(2, 0);
        if (slideableObstacle.equals("Enabled")) {
            addTiles(1, 1);
        }
        if (nonSlideableObstacle.equals("Enabled")) {
            addTiles(1, 3);
        }
        showBoard();
        System.out.println("Slide Tiles With WASD\nQuit: Q  Show Board: P");
        while (true) {
            moves++;
            if (playerMove() == 0) { // playerMove() returns 0 upon game over
                return;
            }
            addTiles();
            showBoard();

            if (!victory && isNormalGame()) {
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (grid[i][j] == 2048 && !victory) {
                            victory = true;
                            System.out.println("You reached 2048! Congratulations!");
                        }
                    }
                }
            }

        }
    }

    /**
     * The type variable here determines what type of number is being added if special rules are present.
     * 0 for a normal number
     * 1 for an incombinable tile that slides
     * 3 for an incombinable tile that doesn't slide
     */
    private void addTiles(int amount, int type) {

        ArrayList<Integer> openSpotIndices = new ArrayList<>();

        /*
         * Iterate through the grid and add every index of an open spot to an ArrayList,
         * and use Math.random() with the list's size to pick a random empty spot.
         */
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 0) {
                    openSpotIndices.add(i * rows + j);
                }
            }
        }

        while (amount > 0 && !openSpotIndices.isEmpty()) {
            int randomIndex = (int) (Math.random() * openSpotIndices.size());
            int openIndex = openSpotIndices.get(randomIndex);
            int numberToAdd = 2;
            if (Math.random() > 0.8) {
                numberToAdd = 4; // The real 2048 has a 20% chance to add a 4 tile, and 80% to add a 2 tile
            }
            if (type != 0) {
                numberToAdd = type;
            }
            grid[openIndex / rows][openIndex % rows] = numberToAdd;
            openSpotIndices.remove(randomIndex);
            amount--;
        }
    }

    private void addTiles() {
        addTiles(1, 0);
    }

    private void showBoard() {
        System.out.println();
        int[] highestLengthPerCol = new int[cols];
        for (int i = 0; i < grid[0].length; i++) { // Record the largest digit int per column to align the board better when printing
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
                // Replace 3 with X on printing
                System.out.print(( (grid[i][j] == 3) ? "X" : grid[i][j]) + spaces(highestLengthPerCol[j] - intLength(grid[i][j])));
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
            System.out.println(String.format("Game Over!\nMoves: %d\nScore: %d\n", moves, score));
            if (isNormalGame() && score > highScore) {
                highScore = score;
                System.out.println("New High Score!");
            }
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) { }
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
                default -> System.out.print("Invalid Input: ");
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
                if (grid[i][j] == 3) {
                    continue;
                }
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
                if (grid[j][i] == 3) {
                    continue;
                }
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
        // First check if the first cell is zero, since the loop below doesn't do that
        if (grid[0][0] == 0) {
            return false;
        }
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

    private boolean menu() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("- Java 2048 -" +
                "\n\n1) New Game" +
                "\n2) Enable Custom Settings" +
                "\n3) Quit" +
                "\n\nWhat would you like to do? ");
        boolean cont = false;
        int response = 0;
        while (!cont) {
            try {
                response = Integer.parseInt(scanner.next());
                if (response >= 1 && response <= 3) {
                    cont = true;
                } else {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid Input: ");
            } catch (NoSuchElementException e) {
                response = 3;
                cont = true;
            }
        }
        if (response == 1) {
            startGame();
        } else if (response == 2) {
            while (!settings()) { }
        } else {
            System.out.println("Goodbye!");
            return false;
        }
        return true;
    }

    public boolean settings() {
        System.out.print(String.format("\n- Custom Settings -\n" +
                "\n1) Edit Row Count - %d" +
                "\n2) Edit Column Count - %d" +
                "\n3) Toggle Slideable Obstacle - %s" +
                "\n4) Toggle Non-Slideable Obstacle - %s" +
                "\n5) Return" +
                "\n\nWhat would you like to edit? ",
                rows, cols, slideableObstacle, nonSlideableObstacle));
        int response = 0;
        Scanner scanner = new Scanner(System.in);
        boolean cont = false;
        while (!cont) {
            try {
                response = Integer.parseInt(scanner.next());
                if (response >= 1 && response <= 5) {
                    cont = true;
                } else {
                    System.out.print("Invalid Input: ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid Input: ");
            } catch (NoSuchElementException e) {
                response = 5;
                cont = true;
            }
        }
        if (response == 1) {
            rows = acceptInput();
        }
        if (response == 2) {
            cols = acceptInput();
        }
        if (response == 3) {
            if (slideableObstacle.equals("Enabled")) {
                slideableObstacle = "Disabled";
            } else {
                slideableObstacle = "Enabled";
            }
        }
        if (response == 4) {
            if (nonSlideableObstacle.equals("Enabled")) {
                nonSlideableObstacle = "Disabled";
            } else {
                nonSlideableObstacle = "Enabled";
            }
        }
        if (response == 5) {
            System.out.println();
            return true;
        }
        return false;
    }

    private int acceptInput() {
        System.out.print("Set Quantity: ");
        Scanner scanner = new Scanner(System.in);
        boolean cont = false;
        int response = 0;
        while (!cont) {
            try {
                response = Integer.parseInt(scanner.next());
                if (response > 0) {
                    cont = true;
                } else {
                    System.out.print("Invalid Input: ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid Input: ");
            } catch (NoSuchElementException e) {
                response = 4;
            }
        }
        return response;
    }

    private boolean isNormalGame() {
        return (
                rows == 4 && cols == 4 && slideableObstacle.equals("Disabled") && nonSlideableObstacle.equals("Disabled")
                );
    }
}
