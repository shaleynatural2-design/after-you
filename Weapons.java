/** Weapons: best usable weapon, ammo and repairs. */
public class Weapons extends AfterYou {
    static void addAmmo(int g, int n) { ammo[g] = Math.min(MAXAMMO[g], ammo[g] + n); }

    static int repairCost(int w) { return (MAXDUR[w] - dur[w] + 1) / 2; }

    static void repair() {
        boolean any = false;
        for (int i = 1; i < W.length; i++)
            if (has[i] && dur[i] < MAXDUR[i]) {
                any = true;
                System.out.println("  [" + i + "] " + W[i] + " durability " + dur[i] + "/" + MAXDUR[i]
                        + " - repair cost " + repairCost(i));
            }
        int armorIdx = W.length;
        if (hasArmor && armorDur < ARMOR_MAXDUR) {
            any = true;
            System.out.println("  [" + armorIdx + "] Armor durability " + armorDur + "/" + ARMOR_MAXDUR
                    + " - repair cost " + ARMOR_REPAIR);
        }
        if (!any) { System.out.println("Nothing needs repair."); return; }
        int w = ask("Repair (0 = back): ", 0, armorIdx);
        if (w == armorIdx) {
            if (hasArmor && armorDur < ARMOR_MAXDUR && pay(ARMOR_REPAIR)) {
                armorDur = ARMOR_MAXDUR;
                System.out.println("Armor fully repaired.");
            }
        } else if (w > 0 && has[w] && dur[w] < MAXDUR[w] && pay(repairCost(w))) {
            dur[w] = MAXDUR[w];
            System.out.println(W[w] + " fully repaired.");
        }
    }

    static int best() {
        if (has[equipped] && (MAXAMMO[equipped] == 0 || ammo[equipped] > 0)) return equipped;
        int b = 0;
        for (int i = 1; i < W.length; i++)
            if (has[i] && (MAXAMMO[i] == 0 || ammo[i] > 0) && DMG[i] > DMG[b]) b = i;
        return b;
    }
}
