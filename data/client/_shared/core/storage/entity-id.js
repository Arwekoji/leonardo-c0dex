/**
 * 53-битный многослойный регистр идентификаторов (зеркало Java EntityId.java).
 * Раскладка (сверху вниз):
 * [ 7 бит: Мод (0..127) | 4 бита: Домен (1..15) | 6 бит: Категория (1..63) | 36 бит: Номер сущности ]
 * Значение 0 означает битый/невалидный пакет.
 */
const EntityId = (() => {
    const LOCAL_MOD   = 68719476736;       // 2^36
    const CAT_MUL     = 68719476736;       // 2^36
    const DOM_MUL     = 4398046511104;     // 2^42
    const MOD_MUL     = 70368744177664;    // 2^46
    const MAX_SAFE_JS = 9007199254740991;  // 2^53 - 1

    const MAX_MOD      = 127;
    const MAX_DOMAIN   = 15;
    const MAX_CATEGORY = 63;

    const Domain = Object.freeze({
        SYSTEM:    1,
        WORLD:     2,
        ACTOR:     3,
        OBJECT:    4,
        NARRATIVE: 5,
        TACTICAL:  6
    });

    const Category = Object.freeze({
        SYS_CORE:          1,
        SYS_DICE_TRAY:     2,
        SYS_AGENT_CHANNEL: 3,

        WORLD_GLOBAL:      1,
        WORLD_REGION:      2,
        WORLD_SECTOR:      3,

        ACTOR_PLAYER:      1,
        ACTOR_NPC:         2,
        ACTOR_CREATURE:    3,

        OBJ_WEAPON:        1,
        OBJ_ARMOR:         2,
        OBJ_ITEM:          3,

        NAR_QUEST:         1,
        NAR_CODEX:         2,

        TAC_HEX:           1
    });

    function pack(modIndex, domainCode, category, localId) {
        if (!Number.isInteger(modIndex) || modIndex < 0 || modIndex > MAX_MOD) {
            throw new Error(`EntityId: Некорректный индекс мода: ${modIndex}`);
        }
        if (!Number.isInteger(domainCode) || domainCode <= 0 || domainCode > MAX_DOMAIN) {
            throw new Error(`EntityId: Некорректный домен: ${domainCode}`);
        }
        if (!Number.isInteger(category) || category <= 0 || category > MAX_CATEGORY) {
            throw new Error(`EntityId: Некорректная категория: ${category}`);
        }
        if (!Number.isInteger(localId) || localId <= 0 || localId >= LOCAL_MOD) {
            throw new Error(`EntityId: Некорректный локальный ID: ${localId}`);
        }

        return (modIndex * MOD_MUL) + (domainCode * DOM_MUL) + (category * CAT_MUL) + localId;
    }

    function packCore(domainCode, category, localId) {
        return pack(0, domainCode, category, localId);
    }

    function modIndexOf(dataId) {
        return Math.floor(dataId / MOD_MUL) % 128;
    }

    function domainOf(dataId) {
        return Math.floor(dataId / DOM_MUL) % 16;
    }

    function categoryOf(dataId) {
        return Math.floor(dataId / CAT_MUL) % 64;
    }

    function localIdOf(dataId) {
        return dataId % LOCAL_MOD;
    }

    function isValid(dataId) {
        if (typeof dataId !== 'number' || !Number.isInteger(dataId) || dataId <= 0 || dataId > MAX_SAFE_JS) {
            return false;
        }
        return domainOf(dataId) > 0 && categoryOf(dataId) > 0 && localIdOf(dataId) > 0;
    }

    const SYSTEM_CORE    = pack(0, Domain.SYSTEM, Category.SYS_CORE, 1);
    const DICE_TRAY      = pack(0, Domain.SYSTEM, Category.SYS_DICE_TRAY, 1);
    const WORLD_MAIN     = pack(0, Domain.WORLD,  Category.WORLD_GLOBAL, 1);
    const PLAYER_DEFAULT = pack(0, Domain.ACTOR,  Category.ACTOR_PLAYER, 1);

    return Object.freeze({
        Domain,
        Category,
        SYSTEM_CORE,
        DICE_TRAY,
        WORLD_MAIN,
        PLAYER_DEFAULT,
        pack,
        packCore,
        modIndexOf,
        domainOf,
        categoryOf,
        localIdOf,
        isValid
    });
})();
