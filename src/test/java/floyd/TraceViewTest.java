package floyd;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TraceViewTest {
    @Test
    void nextStepsThroughDetectionEntryAndLengthAndStopsAtTheEnd() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel view = TraceView.createContent();
            TracePanel trace = find(view, TracePanel.class).get(0);
            JButton next = button(view, "Næste trin");
            JButton previous = button(view, "Forrige trin");
            assertFalse(previous.isEnabled());
            assertTrue(next.isEnabled());
            assertPositions(trace, "A", "A");

            next.doClick(0);
            assertPositions(trace, "B", "C");
            assertTrue(previous.isEnabled());
            next.doClick(0);
            next.doClick(0);
            assertPositions(trace, "D", "D");
            next.doClick(0);
            assertEquals(Floyd.Phase.ENTRY, current(trace).phase());
            assertPositions(trace, "A", "D");
            next.doClick(0);
            next.doClick(0);
            assertPositions(trace, "C", "C");
            next.doClick(0);
            assertEquals(Floyd.Phase.LENGTH, current(trace).phase());
            for (int i = 0; i < 3; i++) next.doClick(0);
            assertPositions(trace, "D", "D");
            assertEquals(3, current(trace).iteration());
            assertFalse(next.isEnabled());
        });
    }

    @Test
    void previousReturnsToTheStartAndThenDisables() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel view = TraceView.createContent();
            TracePanel trace = find(view, TracePanel.class).get(0);
            JButton next = button(view, "Næste trin");
            JButton previous = button(view, "Forrige trin");
            next.doClick(0);
            next.doClick(0);
            previous.doClick(0);
            assertPositions(trace, "B", "C");
            previous.doClick(0);
            assertPositions(trace, "A", "A");
            assertFalse(previous.isEnabled());
        });
    }

    @Test
    void changingToTheExitStationResetsTheViewAndReachesNull() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel view = TraceView.createContent();
            TracePanel trace = find(view, TracePanel.class).get(0);
            JButton next = button(view, "Næste trin");
            next.doClick(0);
            next.doClick(0);

            find(view, JComboBox.class).get(0).setSelectedIndex(1);
            assertEquals(0, trace.stepIndex());
            assertFalse(button(view, "Forrige trin").isEnabled());
            for (int i = 0; i < 3; i++) next.doClick(0);
            assertEquals(Floyd.Phase.DETECTION, current(trace).phase());
            assertEquals("D", current(trace).first().name());
            assertNull(current(trace).second());
            assertFalse(next.isEnabled());
        });
    }

    private Floyd.Step current(TracePanel trace) {
        return trace.steps().get(trace.stepIndex());
    }

    private void assertPositions(TracePanel trace, String first, String second) {
        assertEquals(first, current(trace).first().name());
        assertEquals(second, current(trace).second().name());
    }

    private JButton button(Container root, String text) {
        return find(root, JButton.class).stream().filter(button -> button.getText().equals(text)).findFirst().orElseThrow();
    }

    private <T> List<T> find(Container root, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) matches.add(type.cast(component));
            if (component instanceof Container container) matches.addAll(find(container, type));
        }
        return matches;
    }
}
