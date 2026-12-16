import java.util.*;

/** Combat: turn-based fights against zombies. */
public class Combat extends AfterYou {
    static boolean fight(int n, boolean roomFight, int maxAtk) {
        int[] z = new int[n];
        int x = 0;
        for (int zx : z) {
            zx = Math.abs(zx);
            z[x] = zx;
            ++x;
        }

        for (int i = 0; i < n; i++) z[i] = 18 + day * 3 + rnd.nextInt(8);
        int alive = n;
        System.out.println(n + " zombie(s) approach!");
        if (maxAtk < n) System.out.println("(Only " + maxAtk + " can reach you at a time.)");

        while (alive > 0) {
            System.out.println(" ");
            System.out.println("==================================================");
            System.out.println("\nHP " + hp + " | Energy " + energy + " | Armor " + Armor.armorText() + " | Zombies: " + Arrays.toString(z));
            System.out.println(" ");
            int w = Weapons.best();
            System.out.println(" ");
            System.out.println("==================================================");
            String ammoTxt = (MAXAMMO[w] > 0 ? ", ammo " : "") + (MAXAMMO[w] > 0 ? ammo[w] : "") + (w > 0 ? ", durability " + dur[w] + "/" + MAXDUR[w] : "") + ", energy -" + ENERGY[w];
            System.out.println("[1] Attack (" + W[w] + ", dmg " + DMG[w] + ammoTxt + ")");
            System.out.println("[2] Heal (medical aid: " + med + ")   [3] Eat (food: " + food + ")");
            System.out.println("==================================================");
            System.out.println(" ");
            int c = ask("> ", 1, 3);

            if (c == 1) {
                int d = DMG[w] + rnd.nextInt(7) - 3;
                if (MAXAMMO[w] > 0) {
                    ammo[w]--;
                    if (ammo[w] == 0)
                        System.out.println("Your " + W[w] + " is out of ammo! Switching to " + (Weapons.best() == 0 ? "bare hands" : W[Weapons.best()]) + ".");
                } else if (energy == 0) d /= 2;
                energy = Math.max(0, energy - ENERGY[w]);
                int t = 0;
                while (z[t] <= 0) t++;
                z[t] -= d;
                System.out.println("You hit for " + d + "!");
                if (w > 0) {
                    dur[w]--;
                    if (dur[w] <= 0) {
                        has[w] = false;
                        if (equipped == w) equipped = 0;
                        System.out.println("Your " + W[w] + " BROKE! Switching to " + (Weapons.best() == 0 ? "bare hands" : W[Weapons.best()]) + ".");
                    } else if (dur[w] <= 5) {
                        System.out.println("Warning: your " + W[w] + " is about to break (" + dur[w] + " uses left)!");
                    }
                }
                if (z[t] <= 0) {
                    alive--; kills++;
                    int drop = 2 + rnd.nextInt(4);
                    scraps += drop;
                    System.out.println("Zombie down! (+" + drop + " scraps)");
                    z[t] = 0;
                }
            } else if (c == 2) {
                if (med > 0) { med--; hp = Math.min(100, hp + 35); System.out.println("+35 HP"); }
                else System.out.println("No medical aid! Turn wasted.");
            } else {
                if (food > 0) { food--; energy = Math.min(100, energy + 30); System.out.println("+30 energy"); }
                else System.out.println("No food! Turn wasted.");
            }

            if (alive > 0) {
                int attackers = Math.min(alive, maxAtk);
                int dmg = 0;
                for (int i = 0; i < attackers; i++) dmg += 2 + rnd.nextInt(3) + day / 4;
                if (hasArmor && armorDur > 0) {
                    int blocked = dmg * ARMOR_BLOCK / 100;
                    dmg -= blocked;
                    armorDur = Math.max(0, armorDur - attackers);
                    System.out.println("Your armor blocks " + blocked + " bite damage!");
                    if (armorDur == 0) System.out.println("Your ARMOR is BROKEN! Repair it for " + ARMOR_REPAIR + " scraps.");
                    else if (armorDur <= 5) System.out.println("Warning: your armor is about to break (" + armorDur + " durability left)!");
                }
                hp -= dmg;
                System.out.println("Zombies hit you for " + dmg + "!");
            }
            if (energy == 0) { hp -= 3; System.out.println("Hunger: -3 HP"); }
            if (hp <= 0) return false;
        }
        if (roomFight) Rooms.bonus();
        return true;
    }
}
