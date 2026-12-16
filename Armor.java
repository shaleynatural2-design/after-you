/** Armor: crafting at the Day-1 workbench and armor status. */
public class Armor extends AfterYou {
    static void craftArmor() {
        scraps += ARMOR_FREE_SCRAPS;
        System.out.println("==================================================");
        System.out.println("You find a workbench and a bag of spare parts.");
        System.out.println("+" + ARMOR_FREE_SCRAPS + " free scraps!");
        System.out.println("You can craft BITE-PROOF ARMOR here. This is your ONLY chance!");
        System.out.println("(Blocks " + ARMOR_BLOCK + "% of bite damage, durability " + ARMOR_MAXDUR
                + ". Repair costs " + ARMOR_REPAIR + " scraps.)");
        System.out.println("==================================================");
        while (true) {
            System.out.println("Scraps: " + scraps);
            System.out.println("[1] Craft armor (" + ARMOR_COST + " scraps)   [2] Step out into the hallway");
            int c = ask("> ", 1, 2);
            if (c == 2) {
                System.out.println("You leave the workbench behind. No armor for you...");
                return;
            }
            if (pay(ARMOR_COST)) {
                hasArmor = true;
                armorDur = ARMOR_MAXDUR;
                System.out.println("You crafted the ARMOR! Zombie bites will hurt much less.");
                return;
            }
        }
    }

    static String armorText() {
        if (!hasArmor) return "none";
        return armorDur > 0 ? armorDur + "/" + ARMOR_MAXDUR : "BROKEN (needs repair)";
    }
}
