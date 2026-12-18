package com.harshini.shortener;

import static org.junit.jupiter.api.Assertions.*;

import com.harshini.shortener.util.Base62;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class Base62Test {

    @Test
    void roundTrip() {
        for (long n : new long[]{0, 1, 61, 62, 12345, 916_132_832L, Long.MAX_VALUE / 2}) {
            assertEquals(n, Base62.decode(Base62.encode(n)));
        }
    }

    @Test
    void idsProduceSixCharCodes() {
        assertEquals(6, Base62.fromId(1).length());
        assertEquals(6, Base62.fromId(1_000_000_000L).length());
        assertEquals(1L, Base62.toId(Base62.fromId(1)));
    }

    @Test
    void noCollisionsForFirstHundredThousandIds() {
        Set<String> seen = new HashSet<>();
        for (long id = 1; id <= 100_000; id++) {
            assertTrue(seen.add(Base62.fromId(id)), "collision at id " + id);
        }
    }

    @Test
    void rejectsInvalidCharacters() {
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("ab-c"));
    }
}
