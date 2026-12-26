package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        int direction = isLeftArmyTarget ? 1 : -1;
        List<Unit> targets = new ArrayList<>();
        // Игра группирует по x. Сосед может оказаться в другом списке.
        Map<Integer, Set<Integer>> occupiedByY = new HashMap<>();
        for (List<Unit> group : unitsByRow) {
            if (group == null) continue;
            for (Unit unit : group) {
                if (unit == null || !unit.isAlive()) continue;
                occupiedByY.computeIfAbsent(unit.getyCoordinate(), y -> new HashSet<>())
                        .add(unit.getxCoordinate());
                targets.add(unit);
            }
        }
        targets.removeIf(unit -> occupiedByY.get(unit.getyCoordinate())
                .contains(unit.getxCoordinate() + direction));
        return targets;
    }
}
