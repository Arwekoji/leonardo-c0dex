package org.maven.core.state;

/**
 * 53-битный многослойный регистр идентификаторов (совместим с JS Number.MAX_SAFE_INTEGER).
 * Раскладка (сверху вниз):
 * [ 7 бит: Мод (0..127) | 4 бита: Домен (1..15) | 6 бит: Категория (1..63) | 36 бит: Номер сущности ]
 */
public final class EntityId {
    public static final int MOD_BITS      = 7;
    public static final int DOMAIN_BITS   = 4;
    public static final int CATEGORY_BITS = 6;
    public static final int LOCAL_BITS    = 36;

    public static final int CATEGORY_SHIFT = LOCAL_BITS;                     // 36
    public static final int DOMAIN_SHIFT   = CATEGORY_SHIFT + CATEGORY_BITS; // 42
    public static final int MOD_SHIFT      = DOMAIN_SHIFT + DOMAIN_BITS;     // 46

    public static final long LOCAL_MASK    = (1L << LOCAL_BITS) - 1L;        // 0xF_FFFF_FFFFL
    public static final int MAX_CATEGORY   = (1 << CATEGORY_BITS) - 1;       // 63
    public static final int MAX_DOMAIN     = (1 << DOMAIN_BITS) - 1;         // 15
    public static final int MAX_MOD_INDEX  = (1 << MOD_BITS) - 1;            // 127 (0 = базовое ядро)
    public static final long MAX_SAFE_JS   = (1L << 53) - 1L;              // 9_007_199_254_740_991L

    /** Слой 2: Домен подсистемы (1..15) */
    public enum Domain {
        SYSTEM(1),
        WORLD(2),
        ACTOR(3),
        OBJECT(4),
        NARRATIVE(5),
        TACTICAL(6);

        private final int code;
        Domain(int code) { this.code = code; }
        public int code() { return code; }

        public static Domain fromCode(int code) {
            for (Domain d : values()) {
                if (d.code == code) return d;
            }
            return null;
        }
    }

    /** Слой 3: Категории внутри доменов (1..63) */
    public static final class Category {
        private Category() {}
        // SYSTEM (1)
        public static final int SYS_CORE          = 1;
        public static final int SYS_DICE_TRAY     = 2;
        public static final int SYS_AGENT_CHANNEL = 3;
        // WORLD (2)
        public static final int WORLD_GLOBAL      = 1;
        public static final int WORLD_REGION      = 2;
        public static final int WORLD_SECTOR      = 3;
        // ACTOR (3)
        public static final int ACTOR_PLAYER      = 1;
        public static final int ACTOR_NPC         = 2;
        public static final int ACTOR_CREATURE    = 3;
        // OBJECT (4)
        public static final int OBJ_WEAPON        = 1;
        public static final int OBJ_ARMOR         = 2;
        public static final int OBJ_ITEM          = 3;
        // NARRATIVE (5)
        public static final int NAR_QUEST         = 1;
        public static final int NAR_CODEX         = 2;
        // TACTICAL (6)
        public static final int TAC_HEX           = 1;
    }

    // Зарезервированные синглтоны базового ядра (modIndex = 0, localId = 1)
    public static final long SYSTEM_CORE    = pack(0, Domain.SYSTEM, Category.SYS_CORE, 1L);
    public static final long DICE_TRAY      = pack(0, Domain.SYSTEM, Category.SYS_DICE_TRAY, 1L);
    public static final long WORLD_MAIN     = pack(0, Domain.WORLD, Category.WORLD_GLOBAL, 1L);
    public static final long PLAYER_DEFAULT = pack(0, Domain.ACTOR, Category.ACTOR_PLAYER, 1L);

    private EntityId() {}

    public static long pack(int modIndex, Domain domain, int category, long localId) {
        if (modIndex < 0 || modIndex > MAX_MOD_INDEX) {
            throw new IllegalArgumentException("EntityId: Номер мода вне диапазона (0.." + MAX_MOD_INDEX + "): " + modIndex);
        }
        if (domain == null) {
            throw new IllegalArgumentException("EntityId: Домен не может быть null");
        }
        if (category <= 0 || category > MAX_CATEGORY) {
            throw new IllegalArgumentException("EntityId: Категория вне диапазона (1.." + MAX_CATEGORY + "): " + category);
        }
        if (localId <= 0L || localId > LOCAL_MASK) {
            throw new IllegalArgumentException("EntityId: Номер сущности вне диапазона (1.." + LOCAL_MASK + "): " + localId);
        }

        return ((long) modIndex << MOD_SHIFT)
                | ((long) domain.code() << DOMAIN_SHIFT)
                | ((long) category << CATEGORY_SHIFT)
                | localId;
    }

    public static long packCore(Domain domain, int category, long localId) {
        return pack(0, domain, category, localId);
    }

    public static int modIndexOf(long dataId) {
        return (int) ((dataId >>> MOD_SHIFT) & MAX_MOD_INDEX);
    }

    public static Domain domainOf(long dataId) {
        int code = (int) ((dataId >>> DOMAIN_SHIFT) & MAX_DOMAIN);
        return Domain.fromCode(code);
    }

    public static int categoryOf(long dataId) {
        return (int) ((dataId >>> CATEGORY_SHIFT) & MAX_CATEGORY);
    }

    public static long localIdOf(long dataId) {
        return dataId & LOCAL_MASK;
    }

    /**
     * Проверяет, что ID ненулевой (0 = битый пакет), укладывается в 53 бита JS и содержит валидные слои
     */
    public static boolean isValid(long dataId) {
        if (dataId <= 0L || dataId > MAX_SAFE_JS) return false;
        return domainOf(dataId) != null && categoryOf(dataId) > 0 && localIdOf(dataId) > 0L;
    }
}
