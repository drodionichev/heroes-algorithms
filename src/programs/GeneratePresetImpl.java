package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_PER_TYPE = 11;
    private static final int ROWS = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(u -> u.getCost() <= 0 || u.getCost() > maxPoints);
        List<Unit> armyUnits = new ArrayList<>();
        int spent = 0;

        // Если купим мало типов, выгоднее несколько раз выбрать лучший за один проход.
        int scanLimit = Integer.SIZE - Integer.numberOfLeadingZeros(types.size());
        for (int pass = 0; pass < scanLimit && !types.isEmpty(); pass++) {
            Unit best = Collections.min(types, GeneratePresetImpl::compareEfficiency);
            spent += recruit(best, maxPoints - spent, armyUnits);
            int remaining = maxPoints - spent;
            types.removeIf(u -> u.getCost() > remaining
                    || Objects.equals(u.getUnitType(), best.getUnitType()));
        }

        // При большом наборе ограничиваем суммарное время повторных поисков.
        if (!types.isEmpty()) {
            types.sort(GeneratePresetImpl::compareEfficiency);
            Set<String> recruited = new TreeSet<>();
            for (Unit type : types) {
                if (type.getCost() <= maxPoints - spent && recruited.add(type.getUnitType())) {
                    spent += recruit(type, maxPoints - spent, armyUnits);
                }
            }
        }
        Army army = new Army();
        army.setUnits(armyUnits);
        army.setPoints(spent);
        return army;
    }

    private static int recruit(Unit type, int budget, List<Unit> army) {
        int count = Math.min(MAX_PER_TYPE, budget / type.getCost());
        for (int number = 1; number <= count; number++) {
            army.add(createUnit(type, number, army.size()));
        }
        return count * type.getCost();
    }

    // Сравниваем дроби крест-накрест, чтобы не потерять дробную часть.
    private static int compareEfficiency(Unit a, Unit b) {
        int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                  (long) a.getBaseAttack() * b.getCost());
        if (attack != 0) return attack;
        return Long.compare((long) b.getHealth() * a.getCost(),
                            (long) a.getHealth() * b.getCost());
    }

    private static Unit createUnit(Unit type, int number, int index) {
        // Для четырёх типов максимум 44 бойца. Даём каждому отдельную стартовую клетку.
        return new Unit(type.getUnitType() + " " + number, type.getUnitType(),
                type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                copyBonuses(type.getAttackBonuses()), copyBonuses(type.getDefenceBonuses()),
                index / ROWS, index % ROWS);
    }

    private static Map<String, Double> copyBonuses(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}
