package game;

import java.util.*;

public class Level {
    private final int levelNumber;
    private final List<Rock> rocks;
    private final int gridWidth;
    private final int gridHeight;

    public static class Rock {
        public final int x;
        public final int y;

        public Rock(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public Level(int levelNumber, List<Rock> rocks, int gridWidth, int gridHeight) {
        this.levelNumber = levelNumber;
        this.rocks = rocks;
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public List<Rock> getRocks() {
        return rocks;
    }

    public boolean isRock(int x, int y) {
        for (Rock rock : rocks) {
            if (rock.x == x && rock.y == y) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < gridWidth && y >= 0 && y < gridHeight && !isRock(x, y);
    }

    public boolean isReachable(int startX, int startY, int targetX, int targetY, List<Position> snakeBody) {
        if (!isValidPosition(targetX, targetY)) return false;
        if (startX == targetX && startY == targetY) return true;

        Set<String> visited = new HashSet<>();
        Queue<Position> queue = new LinkedList<>();
        queue.add(new Position(startX, startY));
        visited.add(startX + "," + startY);

        for (Position p : snakeBody) {
            visited.add(p.x + "," + p.y);
        }

        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            if (current.x == targetX && current.y == targetY) {
                return true;
            }

            for (int[] dir : directions) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];
                String key = nx + "," + ny;

                if (isValidPosition(nx, ny) && !visited.contains(key)) {
                    visited.add(key);
                    queue.add(new Position(nx, ny));
                }
            }
        }

        return false;
    }

    public Position findSafeSpawnPosition() {
        Random random = new Random();
        int attempts = 0;
        int maxAttempts = 100;

        while (attempts < maxAttempts) {
            int x = random.nextInt(gridWidth - 8) + 4;
            int y = random.nextInt(gridHeight - 8) + 4;

            boolean safe = true;
            for (int dx = -1; dx <= 2; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (!isValidPosition(x + dx, y + dy)) {
                        safe = false;
                        break;
                    }
                }
                if (!safe) break;
            }

            if (safe) {
                return new Position(x, y);
            }
            attempts++;
        }

        for (int y = 2; y < gridHeight - 2; y++) {
            for (int x = 2; x < gridWidth - 2; x++) {
                if (isValidPosition(x, y) && isValidPosition(x - 1, y)) {
                    return new Position(x, y);
                }
            }
        }

        return new Position(gridWidth / 2, gridHeight / 2);
    }

    public static class Position {
        public final int x;
        public final int y;

        public Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static Level[] createAllLevels(int gridWidth, int gridHeight) {
        Level[] levels = new Level[10];

        levels[0] = createLevel1(gridWidth, gridHeight);
        levels[1] = createLevel2(gridWidth, gridHeight);
        levels[2] = createLevel3(gridWidth, gridHeight);
        levels[3] = createLevel4(gridWidth, gridHeight);
        levels[4] = createLevel5(gridWidth, gridHeight);
        levels[5] = createLevel6(gridWidth, gridHeight);
        levels[6] = createLevel7(gridWidth, gridHeight);
        levels[7] = createLevel8(gridWidth, gridHeight);
        levels[8] = createLevel9(gridWidth, gridHeight);
        levels[9] = createLevel10(gridWidth, gridHeight);

        return levels;
    }

    private static Level createLevel1(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        int[][] positions = {
            {5, 5}, {10, 5}, {20, 5}, {25, 5},
            {5, 15}, {10, 15}, {20, 15}, {25, 15}
        };
        for (int[] pos : positions) {
            if (pos[0] < w && pos[1] < h) {
                rocks.add(new Rock(pos[0], pos[1]));
            }
        }
        return new Level(1, rocks, w, h);
    }

    private static Level createLevel2(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int y = 4; y < h - 4; y++) {
            if (y < h / 2 - 2 || y > h / 2 + 2) {
                rocks.add(new Rock(w / 4, y));
                rocks.add(new Rock(3 * w / 4, y));
            }
        }
        return new Level(2, rocks, w, h);
    }

    private static Level createLevel3(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int x = 5; x < w - 5; x++) {
            if (x < w / 2 - 3 || x > w / 2 + 3) {
                rocks.add(new Rock(x, h / 3));
                rocks.add(new Rock(x, 2 * h / 3));
            }
        }
        return new Level(3, rocks, w, h);
    }

    private static Level createLevel4(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        int[][] boxCenters = {{8, 6}, {22, 6}, {8, 14}, {22, 14}};
        for (int[] center : boxCenters) {
            if (center[0] < w - 1 && center[1] < h - 1) {
                rocks.add(new Rock(center[0], center[1]));
                rocks.add(new Rock(center[0] + 1, center[1]));
                rocks.add(new Rock(center[0], center[1] + 1));
                rocks.add(new Rock(center[0] + 1, center[1] + 1));
            }
        }
        return new Level(4, rocks, w, h);
    }

    private static Level createLevel5(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            rocks.add(new Rock(6, 4 + i));
            rocks.add(new Rock(10, 4 + i));
            rocks.add(new Rock(w - 11, 4 + i));
            rocks.add(new Rock(w - 7, 4 + i));
        }
        rocks.add(new Rock(7, 4));
        rocks.add(new Rock(8, 4));
        rocks.add(new Rock(9, 4));
        rocks.add(new Rock(w - 10, 4));
        rocks.add(new Rock(w - 9, 4));
        rocks.add(new Rock(w - 8, 4));
        return new Level(5, rocks, w, h);
    }

    private static Level createLevel6(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int i = 5; i < 12; i++) {
            rocks.add(new Rock(i, i - 2));
            rocks.add(new Rock(w - i - 1, i - 2));
        }
        return new Level(6, rocks, w, h);
    }

    private static Level createLevel7(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        int[][] centers = {{10, 7}, {20, 7}, {10, 13}, {20, 13}};
        for (int[] center : centers) {
            if (center[0] < w && center[1] < h) {
                rocks.add(new Rock(center[0], center[1]));
                rocks.add(new Rock(center[0] - 1, center[1]));
                rocks.add(new Rock(center[0] + 1, center[1]));
                rocks.add(new Rock(center[0], center[1] - 1));
                rocks.add(new Rock(center[0], center[1] + 1));
            }
        }
        return new Level(7, rocks, w, h);
    }

    private static Level createLevel8(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int x = 3; x < w - 3; x += 3) {
            rocks.add(new Rock(x, 3));
            rocks.add(new Rock(x, h - 4));
        }
        for (int y = 3; y < h - 3; y += 3) {
            rocks.add(new Rock(3, y));
            rocks.add(new Rock(w - 4, y));
        }
        return new Level(8, rocks, w, h);
    }

    private static Level createLevel9(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int x = 5; x < w - 5; x++) {
            if (x % 4 == 0) {
                rocks.add(new Rock(x, h / 3));
                rocks.add(new Rock(x, h / 3 + 1));
            } else if (x % 4 == 2) {
                rocks.add(new Rock(x, 2 * h / 3));
                rocks.add(new Rock(x, 2 * h / 3 - 1));
            }
        }
        return new Level(9, rocks, w, h);
    }

    private static Level createLevel10(int w, int h) {
        List<Rock> rocks = new ArrayList<>();
        for (int x = 6; x < w - 6; x += 6) {
            for (int y = 4; y < h - 4; y++) {
                if (y % 5 < 3) {
                    rocks.add(new Rock(x, y));
                }
            }
        }
        return new Level(10, rocks, w, h);
    }
}