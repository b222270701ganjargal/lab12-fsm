package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // T01: IDLE + insertCoin -> READY
    @Test
    void idle_insertCoin() {
        GumballMachine m = new GumballMachine(2);

        assertTrue(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(2, m.getGumballs());
    }

    // T02: IDLE + ejectCoin -> IDLE
    @Test
    void idle_ejectCoin() {
        GumballMachine m = new GumballMachine(2);

        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
    }

    // T03: IDLE + turnCrank -> IDLE
    @Test
    void idle_turnCrank() {
        GumballMachine m = new GumballMachine(2);

        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(0, m.getDispensed());
    }

    // T04: READY + insertCoin -> READY
    @Test
    void ready_insertCoin() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();

        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(2, m.getGumballs());
    }

    // T05: READY + ejectCoin -> IDLE
    @Test
    void ready_ejectCoin() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();

        assertTrue(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
    }

    // T06: READY + turnCrank, stock remains -> IDLE
    @Test
    void ready_turnCrank_stockRemains() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(1, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    // T07: READY + turnCrank, last gumball -> SOLD_OUT
    @Test
    void ready_turnCrank_lastGumball() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    // T08: SOLD_OUT + insertCoin -> SOLD_OUT
    @Test
    void soldOut_insertCoin() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // T09: SOLD_OUT + ejectCoin -> SOLD_OUT
    @Test
    void soldOut_ejectCoin() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // T10: SOLD_OUT + turnCrank -> SOLD_OUT
    @Test
    void soldOut_turnCrank() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    // T11: IDLE + refill -> IDLE
    @Test
    void idle_refill() {
        GumballMachine m = new GumballMachine(2);

        assertTrue(m.refill(3));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // T12: READY + refill -> READY
    @Test
    void ready_refill() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();

        assertTrue(m.refill(3));
        assertEquals(GumballMachine.State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // T13: SOLD_OUT + refill -> IDLE
    @Test
    void soldOut_refill() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(3));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }
        // D1: Model Checker-ийн илрүүлсэн алдааны регресс тест
    @Test
    void regression_lastGumballMustClearCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(),
                "Бохь дууссаны дараа hasCoin false байх ёстой");
    }
}

