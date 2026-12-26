package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27, HEIGHT = 21;
    private static int[] steps(int delta) {
        int first = Integer.signum(delta);
        return first == 0 ? new int[]{0,-1,1} : new int[]{first,0,-first};
    }

    private boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate();
        if (!inside(sx, sy) || !inside(tx, ty)) return List.of();

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate(), y = unit.getyCoordinate();
            if (unit.isAlive() && inside(x, y)) blocked[x][y] = true;
        }
        blocked[tx][ty] = false;
        // Если нижняя граница длины достижима напрямую, обход графа не нужен.
        List<Edge> direct = new ArrayList<>();
        int px = sx, py = sy;
        direct.add(new Edge(px, py));
        while (px != tx || py != ty) {
            px += Integer.signum(tx - px);
            py += Integer.signum(ty - py);
            if (blocked[px][py]) break;
            direct.add(new Edge(px, py));
        }
        if (px == tx && py == ty) return direct;

        Edge[][] parent = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        int[] xs = steps(tx - sx), ys = steps(ty - sy);
        Edge start = new Edge(sx, sy);
        queue.add(start);
        parent[sx][sy] = start;
        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == tx && current.getY() == ty) {
                LinkedList<Edge> path = new LinkedList<>();
                while (current != start) {
                    path.addFirst(current);
                    current = parent[current.getX()][current.getY()];
                }
                path.addFirst(start);
                return path;
            }
            // Все восемь направлений имеют одинаковую стоимость.
            // При равной длине предпочитаем направление от старта к цели.
            for (int dx : xs) {
                for (int dy : ys) {
                    int x = current.getX() + dx, y = current.getY() + dy;
                    if (!inside(x, y) || blocked[x][y] || parent[x][y] != null) continue;
                    parent[x][y] = current;
                    queue.add(new Edge(x, y));
                }
            }
        }
        return List.of();
    }
}
