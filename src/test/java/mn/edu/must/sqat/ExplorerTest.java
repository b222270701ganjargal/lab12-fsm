
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    @Test
    void checkAllSequences() {
        int total = 0;
        int violations = 0;
        String shortest = null;

        int[] initialStocks = {0, 1, 3};
        String[] events = {
            "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
        };

        int combinations = 1;

        // Iterative deepening: depth 0 to 5
        for (int depth = 0; depth <= 5; depth++) {
            if (depth > 0) combinations *= 4;

            for (int initial : initialStocks) {
                for (int code = 0; code < combinations; code++) {
                    GumballMachine m = new GumballMachine(initial);
                    int value = code;
                    StringBuilder sequence = new StringBuilder();

                    for (int step = 0; step < depth; step++) {
                        int event = value % 4;
                        value /= 4;

                        if (step > 0) sequence.append(" -> ");
                        sequence.append(events[event]);

                        switch (event) {
                            case 0 -> m.insertCoin();
                            case 1 -> m.ejectCoin();
                            case 2 -> m.turnCrank();
                            case 3 -> m.refill(2);
                        }
                    }

                    total++;

                    StringBuilder broken = new StringBuilder();

                    // I1: gumballs >= 0
                    if (m.getGumballs() < 0) {
                        broken.append("I1 ");
                    }

                    // I2: SOLD_OUT iff gumballs == 0
                    if ((m.getState() == GumballMachine.State.SOLD_OUT)
                            != (m.getGumballs() == 0)) {
                        broken.append("I2 ");
                    }

                    // I3: hasCoin iff READY
                    if (m.hasCoin()
                            != (m.getState() == GumballMachine.State.READY)) {
                        broken.append("I3 ");
                    }

                    if (broken.length() > 0) {
                        violations++;

                        // First violation is shortest due to depth order
                        if (shortest == null) {
                            shortest = "Initial gumballs=" + initial
                                    + ", sequence=[" + sequence + "]"
                                    + ", broken=" + broken
                                    + ", state=" + m.getState()
                                    + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
        }

        System.out.println("TOTAL SEQUENCES: " + total);
        System.out.println("VIOLATIONS: " + violations);
        System.out.println("SHORTEST COUNTEREXAMPLE: " + shortest);

        assertEquals(4095, total);
        assertEquals(0, violations,
                "FSM invariant violation: " + shortest);
    }
}
