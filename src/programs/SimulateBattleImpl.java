package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;
    private static final Comparator<Unit> STRONGEST =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    public void setPrintBattleLog(PrintBattleLog log) {
        printBattleLog = log;
    }

    private static List<Unit> living(Army army) {
        List<Unit> units = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) units.add(unit);
        }
        army.setUnits(units);
        return units;
    }

    private static void prepare(List<Unit> order) {
        order.removeIf(u -> !u.isAlive());
        // После удаления бойцов порядок сохраняется, пока не изменились атаки.
        for (int i = 1; i < order.size(); i++) {
            if (STRONGEST.compare(order.get(i - 1), order.get(i)) > 0) {
                order.sort(STRONGEST);
                break;
            }
        }
    }

    private static long health(List<Unit> units) {
        long result = 0;
        for (Unit unit : units) result += unit.getHealth();
        return result;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> player = new ArrayList<>(living(playerArmy));
        List<Unit> computer = new ArrayList<>(living(computerArmy));
        while (!player.isEmpty() && !computer.isEmpty()) {
            prepare(player);
            prepare(computer);
            if (player.isEmpty() || computer.isEmpty()) return;
            int playerCount = player.size(), computerCount = computer.size();
            long before = health(player) + health(computer);
            boolean playerTurn = STRONGEST.compare(player.get(0), computer.get(0)) <= 0;
            int i = 0, j = 0;
            while (playerCount > 0 && computerCount > 0) {
                while (i < player.size() && !player.get(i).isAlive()) i++;
                while (j < computer.size() && !computer.get(j).isAlive()) j++;
                if (i == player.size() && j == computer.size()) break;
                if (i == player.size()) playerTurn = false;
                if (j == computer.size()) playerTurn = true;

                Unit attacker = playerTurn ? player.get(i++) : computer.get(j++);
                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) printBattleLog.printBattleLog(attacker, target);
                if (target != null && !target.isAlive()) {
                    if (playerTurn) computerCount--;
                    else playerCount--;
                }
                playerTurn = !playerTurn;
            }
            List<Unit> a = living(playerArmy), b = living(computerArmy);
            if (a.isEmpty() || b.isEmpty()) return;
            if (a.size() == player.size() && b.size() == computer.size()
                    && health(a) + health(b) == before) return;
        }
    }
}
