package example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainTest {
    @Test
    public void portComesFromEnvWhenSet() {
        assertEquals(8080, Main.port(null));
        assertEquals(8080, Main.port(""));
        assertEquals(5000, Main.port("5000"));
        assertEquals(5000, Main.port(" 5000\n"));
    }
}
