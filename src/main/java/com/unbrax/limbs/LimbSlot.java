package com.unbrax.limbs;

/** Dört uzuv yuvası. Sıra (ordinal) ağ paketlerinde ve GUI'de kullanılır. */
public enum LimbSlot {
    LEFT_ARM("left_arm", true, true),
    RIGHT_ARM("right_arm", true, false),
    LEFT_LEG("left_leg", false, true),
    RIGHT_LEG("right_leg", false, false);

    /** Kesme sırası: 1) sol kol 2) sağ bacak 3) sağ kol 4) sol bacak */
    public static final LimbSlot[] CUT_ORDER = {LEFT_ARM, RIGHT_LEG, RIGHT_ARM, LEFT_LEG};

    /** Hem Blockbuster limb adı hem eşya kayıt adı için kullanılır. */
    public final String id;
    public final boolean arm;
    public final boolean left;

    LimbSlot(String id, boolean arm, boolean left) {
        this.id = id;
        this.arm = arm;
        this.left = left;
    }

    public boolean isArm() {
        return arm;
    }

    public boolean isLeg() {
        return !arm;
    }

    public static LimbSlot byIndex(int index) {
        LimbSlot[] all = values();
        return (index >= 0 && index < all.length) ? all[index] : null;
    }
}
