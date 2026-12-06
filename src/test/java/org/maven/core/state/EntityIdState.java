package org.maven.core.state;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntityIdTest {

    @Test
    void packAndUnpackAllFourLayers() {
        long id = EntityId.pack(42, EntityId.Domain.ACTOR, EntityId.Category.ACTOR_NPC, 123456789L);

        assertTrue(EntityId.isValid(id));
        assertTrue(id <= EntityId.MAX_SAFE_JS, "ID не должен превышать 53 бита JS Number");
        assertEquals(42, EntityId.modIndexOf(id));
        assertEquals(EntityId.Domain.ACTOR, EntityId.domainOf(id));
        assertEquals(EntityId.Category.ACTOR_NPC, EntityId.categoryOf(id));
        assertEquals(123456789L, EntityId.localIdOf(id));
    }

    @Test
    void zeroAndCorruptedIdsAreRejected() {
        assertFalse(EntityId.isValid(0L), "0L должен считаться битым пакетом");
        assertFalse(EntityId.isValid(-5L));
        assertFalse(EntityId.isValid(EntityId.MAX_SAFE_JS + 1L));
        assertFalse(EntityId.isValid(1L), "Сырая 1L без тегов домена и категории невалидна");
    }

    @Test
    void modLimitSafeCheckPreventsOverflow() {
        assertDoesNotThrow(() -> EntityId.pack(127, EntityId.Domain.OBJECT, EntityId.Category.OBJ_ITEM, 1L));
        assertThrows(IllegalArgumentException.class,
                () -> EntityId.pack(128, EntityId.Domain.OBJECT, EntityId.Category.OBJ_ITEM, 1L),
                "128-й мод должен отсекаться сейфчеком");
    }
}
