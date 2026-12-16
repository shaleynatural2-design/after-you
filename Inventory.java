/** Inventory: item limits and the inventory screen. */
public class Inventory extends AfterYou {
    static boolean addFood() { if (food >= MAX_FOOD) return false; food++; return true; }

    static boolean addMed() { if (med >= MAX_MED) return false; med++; return true; }

    static void inventory() {
        System.out.println(" ");
        System.out.println("\n================== INVENTORY ==================");
        System.out.println("Weapons:");
        boolean anyWeapon = false;
        for (int i = 1; i < W.length; i++)
            if (has[i]) {
                anyWeapon = true;
                System.out.println("  " + W[i] + " (dmg " + DMG[i] + ", energy -" + ENERGY[i] + "/attack) - durability " + dur[i] + "/" + MAXDUR[i]
                        + (i == equipped ? "  [EQUIPPED]" : ""));
            }
        if (!anyWeapon) System.out.println("  (empty)");
        System.out.println("  In use: " + (Weapons.best() == 0 ? "bare hands" : W[Weapons.best()]));
        System.out.println("Armor:");
        System.out.println(hasArmor ? "  Bite-proof armor - " + Armor.armorText() : "  (empty)");
        System.out.println("Ammo:");
        boolean anyAmmo = false;
        for (int g = 4; g < W.length; g++)
            if (ammo[g] > 0) {
                anyAmmo = true;
                int packs = (ammo[g] + PACK[g] - 1) / PACK[g];
                System.out.println("  " + W[g] + ": " + ammo[g] + "/" + MAXAMMO[g] + " bullets (" + packs + "/" + MAX_PACKS + " packs)");
            }
        if (!anyAmmo) System.out.println("  (empty)");
        System.out.println("==================================================");
        System.out.println("Food:        " + (food > 0 ? food + "/" + MAX_FOOD : "empty"));
        System.out.println("Medical aid: " + (med > 0 ? med + "/" + MAX_MED : "empty"));
        System.out.println("==================================================");
    }
}
