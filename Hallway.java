import java.util.*;

/** Hallway: building setup, movement, zombie sight and chasing. */
public class Hallway extends AfterYou {
    static void buildBuilding() {
        for (int f = 0; f < FLOORS; f++)
            for (int p = 0; p < LEN; p++) {
                roomLuck[f][p] = rnd.nextInt(4);
                hallZ[f][p] = rnd.nextInt(100) < 30 ? 1 + rnd.nextInt(2) : 0;
            }
        roomState[LAB_FLOOR][LAB_POS] = 1;
        roomState[START_FLOOR][START_POS] = 1;
        for (int p = 0; p < LEN; p++)
            if (Math.abs(p - START_POS) <= SIGHT + 1) hallZ[START_FLOOR][p] = 0;
    }

    static int explore() {
        while (true) {
            showHall();
            status();
            System.out.println("==================================================");
            System.out.println("[1] Run left    [2] Run right    [3] Stairs UP    [4] Stairs DOWN");
            System.out.println("[5] Enter room  [6] Eat          [7] Heal         [8] Inventory");
            System.out.println("(Running costs " + RUN_COST + " energy per section, stairs " + STAIR_COST + ".)");
            System.out.println("==================================================");
            int c = ask("> ", 1, 8);

            if (c == 8) { Inventory.inventory(); continue; }

            if (c == 5) {
                int r = Rooms.enterRoom();
                if (r != ALIVE) return r;
                noticePlayer();
                continue;
            }

            if (c == 6 || c == 7) {
                if (c == 6) {
                    if (food <= 0) { System.out.println("No food!"); continue; }
                    food--; energy = Math.min(100, energy + 30); System.out.println("+30 energy");
                } else {
                    if (med <= 0) { System.out.println("No medical aid!"); continue; }
                    med--; hp = Math.min(100, hp + 35); System.out.println("+35 HP");
                }
                if (!chasePhase(floor, pos, false)) return DEAD;
                continue;
            }

            int oldF = floor, oldP = pos;
            if (c == 1 || c == 2) {
                int np = pos + (c == 1 ? -1 : 1);
                if (np < 0 || np >= LEN) {
                    System.out.println("Dead end! The hallway stops here - the stairs are at the ends.");
                    continue;
                }
                pos = np;
                System.out.println("\nYou RUN " + (c == 1 ? "left" : "right") + "... (energy -" + RUN_COST + ")");
                if (!spend(RUN_COST)) return DEAD;
            } else {
                if (pos != 0 && pos != LEN - 1) {
                    System.out.println("The stairs are at the two ends of the hallway.");
                    continue;
                }
                int nf = floor + (c == 3 ? 1 : -1);
                if (nf < 0) { System.out.println("This is the ground floor. The stairs lead nowhere lower."); continue; }
                if (nf >= FLOORS) { System.out.println("This is the top floor."); continue; }
                int follow = 0;
                for (int i = 0; i < chasers; i++) if (rnd.nextInt(100) < STAIR_FOLLOW) follow++;
                if (chasers - follow > 0)
                    hallZ[oldF][oldP] = Math.min(9, hallZ[oldF][oldP] + chasers - follow);
                chasers = follow;
                floor = nf;
                System.out.println("\nYou RUN " + (c == 3 ? "up" : "down") + " the stairs to floor " + (floor + 1)
                        + "... (energy -" + STAIR_COST + ")");
                if (!spend(STAIR_COST)) return DEAD;
            }
            noticePlayer();
            if (!chasePhase(oldF, oldP, true)) return DEAD;
        }
    }

    static boolean spend(int cost) {
        energy = Math.max(0, energy - cost);
        if (energy == 0) { hp -= 2; System.out.println("Exhausted! -2 HP"); }
        return hp > 0;
    }

    static void noticePlayer() {
        int spotted = 0;
        for (int p = Math.max(0, pos - SIGHT); p <= Math.min(LEN - 1, pos + SIGHT); p++) {
            int seen = 0;
            for (int i = 0; i < hallZ[floor][p]; i++) if (rnd.nextInt(100) < SPOT_CHANCE) seen++;
            hallZ[floor][p] -= seen;
            spotted += seen;
        }
        chasers += spotted;
        if (spotted > 0) System.out.println("\n" + spotted + " zombie(s) SEE you running and start chasing you!");
    }

    static boolean chasePhase(int oldF, int oldP, boolean moving) {
        if (chasers <= 0) return true;
        if (moving) {
            int lost = 0;
            for (int i = 0; i < chasers; i++) if (rnd.nextInt(100) < LOSE_CHANCE) lost++;
            if (lost > 0) {
                chasers -= lost;
                hallZ[oldF][oldP] = Math.min(9, hallZ[oldF][oldP] + lost);
                System.out.println(lost + " zombie(s) lost track of you.");
            }
        }
        if (chasers > 0 && rnd.nextInt(100) < CATCH_CHANCE) {
            int n = Math.min(chasers, DOOR_ATK);
            chasers -= n;
            System.out.println("\n" + n + " chasing zombie(s) catch up with you!");
            return Combat.fight(n, false, 99);
        }
        return true;
    }

    static void showHall() {
        String stairs = "Stairs: ", hall = "Hall:   ", rooms = "Rooms:  ", piles = "Door:   ";
        boolean anyPile = false;
        for (int p = 0; p < LEN; p++) {
            stairs += String.format("%-6s", p == 0 || p == LEN - 1 ? "STAIR" : "");
            String h;
            if (p == pos) h = "@";
            else if (Math.abs(p - pos) <= SIGHT) h = hallZ[floor][p] > 0 ? "Z" + hallZ[floor][p] : ".";
            else h = "~";
            hall += String.format("%-6s", h);
            boolean lab = floor == LAB_FLOOR && p == LAB_POS;
            rooms += String.format("%-6s", lab ? "LAB" : roomState[floor][p] == 0 ? "new" : "done");
            if (pile[floor][p] > 0) anyPile = true;
            piles += String.format("%-6s", pile[floor][p] > 0 ? "x" + pile[floor][p] : "");
        }
        System.out.println("\n==================================================");
        System.out.println("FLOOR " + (floor + 1) + " of " + FLOORS + (floor == LAB_FLOOR ? "  (LABORATORY floor)" : "")
                + " | Chasing you: " + chasers);
        System.out.println(stairs);
        System.out.println(hall);
        System.out.println(rooms);
        if (anyPile) System.out.println(piles + "  (zombies piled up outside those doors)");
        System.out.println("@ = you   Z# = zombies you can see   ~ = out of sight");
    }
}
