import java.util.*;

/** Rooms: searching, loot, shop menu and resting. */
public class Rooms extends AfterYou {
    static int enterRoom() {
        if (chasers > 0) {
            pile[floor][pos] = Math.min(MAX_PILE, pile[floor][pos] + chasers);
            System.out.println("\nYou slam the door! " + chasers + " chasing zombie(s) pound on it outside.");
            chasers = 0;
        }
        boolean lab = floor == LAB_FLOOR && pos == LAB_POS;
        if (roomState[floor][pos] == 0) {
            if (!room(ODDS[roomLuck[floor][pos]])) return DEAD;
            roomState[floor][pos] = 1;
        } else {
            System.out.println("\nYou step into a room you already searched.");
        }
        return roomMenu(lab);
    }

    static boolean room(int[] odds) {
        int r = rnd.nextInt(100), o = 0, sum = odds[0];
        while (r >= sum && o < 3) sum += odds[++o];

        if (o == 0) { System.out.println("\nA stash!"); loot(1.0); bonus(); }
        else if (o == 1) { System.out.println("\nEmpty room. Just cold air."); bonus(); }
        else if (o == 2) { System.out.println("\nZOMBIES!"); return Combat.fight(2 + rnd.nextInt(2) + day / 3, true, 99); }
        else {
            System.out.println("\nLoot... guarded by zombies!");
            if (!Combat.fight(1 + rnd.nextInt(2) + day / 4, true, 99)) return false;
            loot(1.5);
        }
        return true;
    }

    static void bonus() {
        int s = 8 + rnd.nextInt(8) + day * 2;
        scraps += s;
        System.out.println("Room cleared: +" + s + " scraps");
    }

    static void loot(double m) {
        int s = (int) ((20 + rnd.nextInt(21) + day * 3) * m);
        scraps += s;
        System.out.println("  + " + s + " scraps");
        if (rnd.nextInt(100) < 35) { if (Inventory.addFood()) System.out.println("  + 1 food"); else System.out.println("  Found food, but you can't carry more."); }
        if (rnd.nextInt(100) < 35) { if (Inventory.addMed()) System.out.println("  + 1 medical aid"); else System.out.println("  Found medical aid, but you can't carry more."); }
        if (rnd.nextInt(100) < 30) {
            int g = 4 + rnd.nextInt(2);
            if (ammo[g] >= MAXAMMO[g]) System.out.println("  Found " + W[g] + " ammo, but you can't carry more.");
            else {
                Weapons.addAmmo(g, PACK[g] + rnd.nextInt(PACK[g] + 1));
                System.out.println("  + " + W[g] + " ammo (" + ammo[g] + "/" + MAXAMMO[g] + ")");
            }
        }
        if (rnd.nextInt(100) < 20) {
            int w = 1 + rnd.nextInt(W.length - 1);
            if (!has[w]) {
                has[w] = true; dur[w] = MAXDUR[w];
                if (MAXAMMO[w] > 0) Weapons.addAmmo(w, PACK[w]);
                System.out.println("  + FREE WEAPON: " + W[w] + "!");
            }
        }
    }

    static int roomMenu(boolean lab) {
        System.out.println(lab ? "\n*** THE LABORATORY - safe zone! ***" : "\nYou lock the door behind you. It's quiet inside.");
        while (true) {
            status();
            int outside = pile[floor][pos];
            if (outside > 0) System.out.println(">> You hear " + outside + " zombie(s) scratching at the door outside...");
            System.out.println("==================================================");
            System.out.println("[1] Eat (+30 energy)  [2] Use medical aid (+35 HP)");
            System.out.println("[3] Buy food (10)     [4] Buy medical aid (15)");
            System.out.println("[5] Buy / equip weapon  [6] Buy ammo pack (10)");
            System.out.println("[7] Repair weapon / armor  [8] View inventory");
            System.out.println("[9] STAY and rest until the next day (zombies pile up outside)");
            System.out.println(lab ? "[10] Leave the room  [11] CREATE THE CURE (" + CURE + ", from day " + LAB_DAY + ")"
                                   : "[10] Leave the room");
            System.out.println("===================================================");
            int c = ask("> ", 1, lab ? 11 : 10);

            if (c == 1 && food > 0) { food--; energy = Math.min(100, energy + 30); }
            else if (c == 2 && med > 0) { med--; hp = Math.min(100, hp + 35); }
            else if (c == 3) { if (food >= MAX_FOOD) System.out.println("Food is full (" + MAX_FOOD + ")."); else if (pay(10)) food++; }
            else if (c == 4) { if (med >= MAX_MED) System.out.println("Medical aid is full (" + MAX_MED + ")."); else if (pay(15)) med++; }
            else if (c == 5) {
                for (int i = 1; i < W.length; i++)
                    System.out.println("  [" + i + "] " + W[i] + " dmg " + DMG[i] + ", energy -" + ENERGY[i] + " - " + (has[i] ? "owned, durability " + dur[i] + "/" + MAXDUR[i] : PRICE[i]));
                int w = ask("Buy/equip (0 = back): ", 0, W.length - 1);
                if (w > 0 && !has[w] && pay(PRICE[w])) { has[w] = true; dur[w] = MAXDUR[w]; if (MAXAMMO[w] > 0) Weapons.addAmmo(w, PACK[w]); }
                if (w > 0 && has[w]) { equipped = w; System.out.println("Equipped " + W[w] + "."); }
            }
            else if (c == 6) {
                int g = ask("[4] Pistol  [5] Shotgun  [0] back: ", 0, 5);
                if (g >= 4 && ammo[g] < MAXAMMO[g] && pay(10)) Weapons.addAmmo(g, PACK[g]);
                else if (g >= 4 && ammo[g] >= MAXAMMO[g]) System.out.println("Ammo full.");
            }
            else if (c == 7) Weapons.repair();
            else if (c == 8) Inventory.inventory();
            else if (c == 9) { if (!sleepNight()) return DEAD; }
            else if (c == 10) {
                int n = pile[floor][pos];
                if (n > 0) {
                    System.out.println("\nYou open the door... " + n + " zombie(s) are waiting right outside!");
                    pile[floor][pos] = 0;
                    if (!Combat.fight(n, false, DOOR_ATK)) return DEAD;
                }
                System.out.println("You step back out into the hallway.");
                return ALIVE;
            }
            else if (c == 11 && lab) {
                if (day < LAB_DAY) System.out.println("The cure needs more time. Come back on day " + LAB_DAY + " (today is day " + day + ").");
                else if (scraps >= CURE) { scraps -= CURE; return WON; }
                else System.out.println("Not enough scraps! Need " + (CURE - scraps) + " more.");
            }
            else System.out.println("Can't do that.");
        }
    }

    static boolean sleepNight() {
        day++;
        System.out.println("\n...You rest through the night...");
        energy = Math.max(0, energy - 6);
        if (energy == 0) { hp -= 5; System.out.println("Starving! -5 HP"); if (hp <= 0) return false; }

        int add = 1 + rnd.nextInt(3) + day / 10;
        pile[floor][pos] = Math.min(MAX_PILE, pile[floor][pos] + add);
        System.out.println("\n____________________");
        System.out.println("====== DAY " + day + " ======");
        System.out.println("____________________");
        System.out.println("More zombies gather outside your door: " + pile[floor][pos] + " waiting.");

        for (int i = 0; i < 2 + day / 8; i++) {
            int f = rnd.nextInt(FLOORS), p = rnd.nextInt(LEN);
            if (hallZ[f][p] < 9) hallZ[f][p]++;
        }
        for (int f = 0; f < FLOORS; f++)
            for (int p = 0; p < LEN; p++)
                if (roomState[f][p] == 1 && !(f == LAB_FLOOR && p == LAB_POS) && rnd.nextInt(100) < RESTOCK)
                    roomState[f][p] = 0;
        return true;
    }
}
