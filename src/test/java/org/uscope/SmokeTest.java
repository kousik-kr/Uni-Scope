package org.uscope;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SmokeTest {
    @Test
    void usageContainsCoreArguments() {
        String usage = Main.usage();
        assertTrue(usage.contains("--graph"));
        assertTrue(usage.contains("--query"));
        assertTrue(usage.contains("--out"));
    }
}
