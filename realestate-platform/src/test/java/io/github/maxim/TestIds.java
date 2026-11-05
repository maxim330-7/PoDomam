package io.github.maxim;

import java.util.UUID;

public final class TestIds {
    private TestIds() { }

    public static UUID id(long value) {
        return new UUID(0L, value);
    }
}