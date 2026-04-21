import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Console-based Pac-Man game with obstacles, food pellets, and three ghosts.
 * No GUI – uses keyboard input (WASD) and text rendering in the terminal.
 */
public class PacManGame {
    // Game board dimensions
    private static final int WIDTH = 20;
    private static final int HEIGHT = 11;

    // Direction vectors: up, down, left, right
    private static final int[][] DIRS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
    private static final char[] DIR_CHARS = {'w', 's', 'a', 'd'};

    // Game state
    private static char[][] board;            // Board layout: '#', '.', ' '
    private static int pacX, pacY;            // Pac-Man position
    private static int[][] ghosts;             // Ghost positions [3][2] (x, y)
    private static int score;
    private static int foodRemaining;
    private static boolean gameOver;
    private static boolean win;

    private static final Random rand = new Random();
    private static final Scanner scanner = new Scanner(System.in);

    // Classic Pac-Man style layout (walls #, food .)
    // Fixed: row 9 (index 9) now has 20 characters (added one dot)
    private static final String[] LAYOUT = {
            "####################",
            "#..................#",
            "#.####.#####.####..#",
            "#.#......#......#..#",
            "#.#.####.#.####.#..#",
            "#........#.........#",
            "#.####.#.#.####.#..#",
            "#.#..............#..#",
            "#.#.##########.#.#..#",
            "#.................##",   // was "#................##" (19 chars) -> now 20 chars
            "####################"
    };

    public static void main(String[] args) {
        initGame();
        runGameLoop();
        printFinalMessage();
        scanner.close();
    }

    /** Initialises board, Pac-Man, ghosts, food count, and score. */
    private static void initGame() {
        board = new char[HEIGHT][WIDTH];
        foodRemaining = 0;

        // Load the layout and count food pellets
        for (int y = 0; y < HEIGHT; y++) {
            String row = LAYOUT[y];
            // Safety check: if a row is shorter than WIDTH, pad with '#'
            for (int x = 0; x < WIDTH; x++) {
                char cell = (x < row.length()) ? row.charAt(x) : '#';
                board[y][x] = cell;
                if (cell == '.') {
                    foodRemaining++;
                }
            }
        }

        // Place Pac-Man (safe starting position at (1,1))
        pacX = 1;
        pacY = 1;
        if (board[pacY][pacX] == '.') {
            foodRemaining--;
            board[pacY][pacX] = ' ';
        }

        // Place three ghosts at predefined safe positions
        ghosts = new int[][]{{10, 1}, {5, 5}, {10, 9}};  // (x, y)
        for (int[] g : ghosts) {
            int gx = g[0], gy = g[1];
            if (board[gy][gx] == '.') {
                foodRemaining--;
                board[gy][gx] = ' ';
            }
        }

        score = 0;
        gameOver = false;
        win = false;
    }

    /** Clears the console (ANSI escape codes) for a smooth experience. */
    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Draws the current game state: walls, food, Pac-Man ('P'), ghosts ('G'). */
    private static void drawBoard() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (x == pacX && y == pacY) {
                    System.out.print('P');
                } else if (isGhostAt(x, y)) {
                    System.out.print('G');
                } else {
                    System.out.print(board[y][x]);
                }
            }
            System.out.println();
        }
    }

    /** Checks if any ghost occupies the given cell. */
    private static boolean isGhostAt(int x, int y) {
        for (int[] g : ghosts) {
            if (g[0] == x && g[1] == y) {
                return true;
            }
        }
        return false;
    }

    /** Moves all ghosts randomly, avoiding walls. Triggers game over on collision. */
    private static void moveGhosts() {
        for (int[] ghost : ghosts) {
            int gx = ghost[0], gy = ghost[1];
            List<int[]> validMoves = new ArrayList<>();

            // Collect all non‑wall adjacent cells
            for (int[] dir : DIRS) {
                int nx = gx + dir[0];
                int ny = gy + dir[1];
                if (nx >= 0 && nx < WIDTH && ny >= 0 && ny < HEIGHT && board[ny][nx] != '#') {
                    validMoves.add(new int[]{nx, ny});
                }
            }

            if (!validMoves.isEmpty()) {
                int[] newPos = validMoves.get(rand.nextInt(validMoves.size()));
                ghost[0] = newPos[0];
                ghost[1] = newPos[1];

                // Ghost catches Pac‑Man?
                if (ghost[0] == pacX && ghost[1] == pacY) {
                    gameOver = true;
                }
            }
        }
    }

    /** Main game loop: input, movement, ghost AI, win/loss checks. */
    private static void runGameLoop() {
        while (!gameOver && !win) {
            clearScreen();
            drawBoard();
            System.out.println("Score: " + score + "   Food left: " + foodRemaining);
            System.out.print("Move (W/A/S/D) or Q to quit: ");

            String input = scanner.nextLine().toLowerCase();
            if (input.isEmpty()) continue;
            char cmd = input.charAt(0);

            if (cmd == 'q') {
                System.out.println("Quitting game.");
                break;
            }

            // Find direction index from input
            int dirIndex = -1;
            for (int i = 0; i < DIR_CHARS.length; i++) {
                if (DIR_CHARS[i] == cmd) {
                    dirIndex = i;
                    break;
                }
            }
            if (dirIndex == -1) continue; // invalid key

            int newX = pacX + DIRS[dirIndex][0];
            int newY = pacY + DIRS[dirIndex][1];

            // Wall hit? If yes, ghosts still move (turn passes)
            if (newY >= 0 && newY < HEIGHT && newX >= 0 && newX < WIDTH && board[newY][newX] != '#') {
                // Collision with ghost before moving?
                boolean ghostThere = false;
                for (int[] g : ghosts) {
                    if (g[0] == newX && g[1] == newY) {
                        gameOver = true;
                        ghostThere = true;
                        break;
                    }
                }
                if (ghostThere) break;

                // Move Pac‑Man: old cell becomes empty (food was already eaten)
                board[pacY][pacX] = ' ';

                // Eat food if present
                if (board[newY][newX] == '.') {
                    score++;
                    foodRemaining--;
                    board[newY][newX] = ' ';
                }

                pacX = newX;
                pacY = newY;

                // Ghosts move after Pac‑Man
                moveGhosts();

                // Check win condition
                if (foodRemaining == 0) {
                    win = true;
                    break;
                }
            } else {
                // Pac‑Man hit a wall – ghosts still move
                moveGhosts();
                if (foodRemaining == 0) {
                    win = true;
                }
            }
        }
    }

    /** Displays the final outcome: win, loss, or quit. */
    private static void printFinalMessage() {
        clearScreen();
        drawBoard();
        if (win) {
            System.out.println("\n✨ You won! ✨");
            System.out.println("Final score: " + score);
        } else if (gameOver) {
            System.out.println("\n💀 Game Over! A ghost caught you. 💀");
            System.out.println("Final score: " + score);
        } else {
            System.out.println("\nGame aborted.");
        }
    }
}