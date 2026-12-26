import com.battle.heroes.army.*;
import programs.*;
import java.util.*;

public class Checks {
    static Unit unit(String type, int hp, int attack, int cost, int x, int y) {
        return new Unit(type, type, hp, attack, cost, "Melee", Map.of(), Map.of(), x, y);
    }
    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("OK  " + label);
    }
    public static void main(String[] args) throws Exception {
        generation();
        targets();
        paths();
        battles();
        load();
    }

    static void generation() {
        var g = new GeneratePresetImpl();
        Unit a = unit("Archer", 10, 9, 20, 0, 0);
        Unit b = unit("Knight", 50, 20, 50, 1, 0);
        Unit c = unit("Pikeman", 40, 12, 30, 2, 0);
        Unit d = unit("Swordsman", 50, 15, 40, 0, 1);
        List<Unit> types = List.of(b, c, a, d);
        check(g.generate(types, 0).getUnits().isEmpty(), "нулевой бюджет");
        Army army = g.generate(types, 1500);
        var units = army.getUnits();
        check(units.get(0).getName().equals("Archer 1"), "дробная эффективность атаки");
        check(units.get(11).getName().equals("Pikeman 1"), "здоровье при равной атаке за очко");
        check(army.getPoints() == 1500 && units.stream().mapToInt(Unit::getCost).sum() == 1500, "стоимость армии");
        check(g.generate(List.of(a, a), 1500).getUnits().size() == 11, "общий лимит по типу");
    }

    static void targets() {
        Unit a = unit("A", 10, 1, 1, 0, 0);
        Unit b = unit("B", 10, 1, 1, 1, 0);
        Unit c = unit("C", 10, 1, 1, 2, 0);
        Unit d = unit("D", 10, 1, 1, 0, 1);
        var f = new SuitableForAttackUnitsFinderImpl();
        var row = List.of(List.of(c), List.of(a), List.of(b));
        check(f.getSuitableUnits(row,true).equals(List.of(c)), "левая армия");
        check(f.getSuitableUnits(row,false).equals(List.of(a)), "правая армия");
        check(f.getSuitableUnits(List.of(List.of(a,c),List.of(d)),true).equals(List.of(a,c,d)), "пробел и соседний ряд");
        check(f.getSuitableUnits(List.of(List.of(), List.of(), List.of()), true).isEmpty(), "нет противников");
        b.setAlive(false);
        check(f.getSuitableUnits(row,true).equals(List.of(c,a)), "погибший не прикрывает");
    }

    static void paths() {
        Unit a = unit("A", 10, 1, 1, 0, 0);
        Unit b = unit("B", 10, 1, 1, 1, 0);
        Unit c = unit("C", 10, 1, 1, 2, 0);
        var bfs = new UnitTargetPathFinderImpl();
        var path = bfs.getTargetPath(a,c,List.of(a,b,c));
        check(path.size()==3 && path.get(1).getY()==1, "кратчайший обход бойца");
        check(bfs.getTargetPath(a,a,List.of(a)).size()==1, "старт совпадает с целью");
        List<Unit> wall = new ArrayList<>();
        for (int i=0;i<21;i++) wall.add(unit("Wall",1,1,1,1,i));
        check(bfs.getTargetPath(a,c,wall).isEmpty(), "непроходимая стена");
        Unit start = unit("Start", 10, 1, 1, 1, 2);
        var route = bfs.getTargetPath(start, a, List.of(start, a));
        check(route.size() == 3 && route.get(0).getX() == 1 && route.get(0).getY() == 2
                && route.get(1).getX() == 0 && route.get(1).getY() == 1
                && route.get(2).getX() == 0 && route.get(2).getY() == 0, "маршрут из задания");
    }

    static void battles() throws InterruptedException {
        Unit a = unit("Archer", 10, 9, 20, 0, 0);
        Unit b = unit("Knight", 50, 20, 50, 1, 0);
        var battle = new SimulateBattleImpl();
        List<String> log = new ArrayList<>();
        battle.setPrintBattleLog((u,t) -> log.add(u.getName()));
        Army left = new Army(), right = new Army();
        left.setUnits(List.of(a)); right.setUnits(List.of(b));
        program(a,b); program(b,a);
        battle.simulate(left,right);
        check(log.equals(List.of("Knight")), "сильный ходит первым, погибший не атакует");

        battle.simulate(left,right);
        check(log.size()==1, "пустая армия");
        Unit p = unit("P",5,3,1,0,0), q = unit("Q",6,2,1,1,0);
        left.setUnits(List.of(p)); right.setUnits(List.of(q));
        program(p,q); program(q,p); log.clear();
        battle.simulate(left,right);
        check(log.equals(List.of("P","Q","P")) && p.getHealth()==3, "два раунда без двойного урона");
        Unit c = unit("Pikeman", 40, 12, 30, 2, 0);
        Unit d = unit("Swordsman", 50, 15, 40, 0, 1);
        left.setUnits(List.of(p,c));
        right.setUnits(List.of(b,d));
        b.setHealth(10);
        program(b,p);
        program(d,p);
        program(c,b);
        log.clear();
        battle.simulate(left,right);
        check(!p.isAlive() && !b.isAlive(), "потери с обеих сторон в одном раунде");
        // После гибели назначенных целей бойцы пропускают ходы.
        check(log.equals(List.of("Knight", "Pikeman", "Swordsman", "Swordsman", "Pikeman")),
                "чередование армий и запись ходов без цели");
    }

    static void load() throws InterruptedException {
        int size = 1000;
        List<Unit> players = new ArrayList<>(), enemies = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Unit a = unit("A" + i, 10, 2, 1, 0, 0);
            Unit b = unit("B" + i, 1, 1, 1, 1, 0);
            players.add(a);
            enemies.add(b);
            program(a,b);
            program(b,a);
        }
        Army player = new Army(), computer = new Army();
        player.setUnits(players);
        computer.setUnits(enemies);
        var battle = new SimulateBattleImpl();
        int[] moves = {0};
        battle.setPrintBattleLog((u,t) -> moves[0]++);
        battle.simulate(player,computer);
        // Первый противник погибает до хода. Последний удар завершает бой.
        check(player.getUnits().size() == size && computer.getUnits().isEmpty()
                && moves[0] == 2 * size - 1, "нагрузка 1000 на 1000");
    }

    static void program(Unit u, Unit target) {
        u.setProgram(new com.battle.heroes.army.programs.Program(u,null,null,null) {
            public Unit attack() {
                if (!target.isAlive()) return null;
                target.setHealth(target.getHealth()-u.getBaseAttack());
                if (target.getHealth() <= 0) target.setAlive(false);
                return target;
            }
        });
    }
}
