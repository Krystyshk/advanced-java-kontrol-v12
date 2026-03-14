package ua.naukma.order.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldAddMoneyCorrectly() {
        Money a = new Money(100);
        Money b = new Money(50);

        assertEquals(new Money(150), a.add(b));
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Money(-1));
    }
}