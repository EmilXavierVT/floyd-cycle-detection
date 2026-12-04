package floyd;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Den samme visning bruges i Swing-vinduet og de eksporterede billeder. */
public final class TracePanel extends JPanel {
    private static final Color INK = new Color(28, 43, 62);
    private static final Color MUTED = new Color(90, 106, 122);
    private static final Color BLUE = new Color(32, 99, 185);
    private static final Color ORANGE = new Color(174, 76, 15);
    private static final Color LINE = new Color(154, 168, 183);
    private static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    private static final int RADIUS = 29;

    private Stations.Station station;
    private List<Floyd.Step> steps;
    private Floyd.Result result;
    private int index;

    public TracePanel(Stations.Station station) {
        setBackground(new Color(249, 251, 253));
        setPreferredSize(new Dimension(1100, 750));
        setStation(station);
    }

    public void setStation(Stations.Station station) {
        this.station = station;
        steps = new ArrayList<>();
        result = Floyd.analyze(station.head(), steps::add);
        index = 0;
        repaint();
    }

    public void setStep(int index) {
        this.index = Math.max(0, Math.min(index, steps.size() - 1));
        repaint();
    }

    public int stepIndex() { return index; }
    public List<Floyd.Step> steps() { return List.copyOf(steps); }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Floyd.Step step = steps.get(index);
            text(g, "Autopiloten der kører i ring", 28, 40, 28, true, INK);
            text(g, station.title(), 28, 69, 16, false, MUTED);
            text(g, step.phase().title(), 28, 107, 22, true, INK);
            badge(g, 38, 136, "1", BLUE);
            text(g, step.phase().firstLabel(), 58, 142, 16, false, INK);
            badge(g, 220, 136, "2", ORANGE);
            text(g, step.phase().secondLabel(), 240, 142, 16, false, INK);

            drawStation(g, step);

            g.setColor(LINE);
            g.drawLine(28, 425, getWidth() - 28, 425);
            text(g, step.note(), 28, 461, 18, true, INK);
            String position = "Trin " + step.iteration() + "     " + step.phase().firstLabel() + ": "
                    + station.label(step.first()) + "     " + step.phase().secondLabel() + ": " + station.label(step.second());
            text(g, position, 28, 492, 17, false, MUTED);
            drawTable(g, step);

            String footer = footer(step);
            text(g, footer, 28, 708, 17, true, INK);
        } finally {
            g.dispose();
        }
    }

    private void drawStation(Graphics2D g, Floyd.Step step) {
        int width = getWidth();
        Point2D.Double[] points = {
                new Point2D.Double(width * .08, 265), new Point2D.Double(width * .26, 265),
                new Point2D.Double(width * .48, 205), new Point2D.Double(width * .72, 265),
                new Point2D.Double(width * .48, 355), new Point2D.Double(width * .89, 355)
        };
        Map<Room, Point2D.Double> positions = new IdentityHashMap<>();
        for (int i = 0; i < station.rooms().size(); i++) positions.put(station.rooms().get(i), points[i]);

        for (Room room : station.rooms()) {
            Point2D.Double from = positions.get(room);
            if (room.next() != null) {
                arrow(g, from, positions.get(room.next()), RADIUS + 4);
            } else {
                Point2D.Double end = new Point2D.Double(from.x + 68, from.y);
                arrow(g, from, end, 10);
                text(g, "∅", (int) end.x - 3, (int) end.y + 6, 21, false, MUTED);
            }
        }
        for (Room room : station.rooms()) {
            Point2D.Double point = positions.get(room);
            int x = (int) point.x;
            int y = (int) point.y;
            g.setColor(Color.WHITE);
            g.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
            g.setColor(LINE);
            g.setStroke(new BasicStroke(2));
            g.drawOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
            centered(g, room.name(), x, y + 8, 24, true, INK);
            if (room == station.head()) centered(g, "Start", x, y + 52, 14, false, MUTED);
            if (room == result.entry() && step.phase() != Floyd.Phase.DETECTION) {
                text(g, "Ringens indgang", x + RADIUS + 10, y - 15, 14, true, BLUE);
            }
            if (room.name().equals("F") && station.rooms().get(4).next() != room) {
                centered(g, "Ikke nåelig fra A", x, y + 52, 14, false, MUTED);
            }
        }
        pointer(g, positions.get(step.first()), "1", -13, BLUE);
        pointer(g, positions.get(step.second()), "2", 13, ORANGE);
    }

    private void drawTable(Graphics2D g, Floyd.Step current) {
        int[] columns = {40, 170, 350, 540};
        String[] headers = {"Iteration", current.phase().firstLabel(), current.phase().secondLabel(), "Hændelse"};
        for (int i = 0; i < headers.length; i++) text(g, headers[i], columns[i], 536, 15, true, MUTED);
        int y = 571;
        for (Floyd.Step step : steps) {
            if (step.phase() != current.phase()) continue;
            boolean selected = step.iteration() == current.iteration();
            if (selected) {
                g.setColor(new Color(228, 238, 251));
                g.fillRoundRect(28, y - 21, getWidth() - 56, 31, 8, 8);
            }
            boolean visible = step.iteration() <= current.iteration();
            Color color = visible ? INK : MUTED;
            String iteration = step.iteration() == 0 ? "Start" : Integer.toString(step.iteration());
            text(g, iteration, columns[0], y, 16, selected, color);
            text(g, visible ? station.label(step.first()) : "—", columns[1], y, 16, selected, color);
            text(g, visible ? station.label(step.second()) : "—", columns[2], y, 16, selected, color);
            text(g, visible ? step.note() : "—", columns[3], y, 14, false, color);
            y += 33;
        }
    }

    private String footer(Floyd.Step step) {
        if (index == steps.size() - 1) {
            return result.hasCycle()
                    ? "Ring: ja    Mødested: " + station.label(result.meeting()) + "    Indgang: "
                    + station.label(result.entry()) + "    Ringlængde: " + result.cycleLength() + "    Halelængde: " + result.tailLength()
                    : "Ingen ring: den hurtige markør kan ikke tage to skridt mere.";
        }
        return switch (step.phase()) {
            case DETECTION -> "Markør 1 flytter ét rum pr. iteration. Markør 2 flytter to.";
            case ENTRY -> "Begge flytter ét rum. Antallet af flytninger er halens længde.";
            case LENGTH -> "Markør 1 bliver stående. Markør 2 tæller en hel omgang.";
        };
    }

    private void arrow(Graphics2D g, Point2D.Double from, Point2D.Double to, int endRadius) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double length = Math.hypot(dx, dy);
        double ux = dx / length;
        double uy = dy / length;
        double x1 = from.x + ux * (RADIUS + 3);
        double y1 = from.y + uy * (RADIUS + 3);
        double x2 = to.x - ux * endRadius;
        double y2 = to.y - uy * endRadius;
        g.setColor(LINE);
        g.setStroke(new BasicStroke(2));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
        Path2D.Double head = new Path2D.Double();
        head.moveTo(x2, y2);
        head.lineTo(x2 - ux * 11 - uy * 5, y2 - uy * 11 + ux * 5);
        head.lineTo(x2 - ux * 11 + uy * 5, y2 - uy * 11 - ux * 5);
        head.closePath();
        g.fill(head);
    }

    private void pointer(Graphics2D g, Point2D.Double point, String name, int offset, Color color) {
        if (point != null) badge(g, (int) point.x + offset, (int) point.y - 49, name, color);
    }

    private void badge(Graphics2D g, int x, int y, String name, Color color) {
        g.setColor(color);
        g.fillOval(x - 11, y - 11, 22, 22);
        centered(g, name, x, y + 5, 14, true, Color.WHITE);
    }

    private void centered(Graphics2D g, String value, int x, int y, int size, boolean bold, Color color) {
        g.setFont(BASE.deriveFont(bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        g.drawString(value, x - g.getFontMetrics().stringWidth(value) / 2, y);
    }

    private void text(Graphics2D g, String value, int x, int y, int size, boolean bold, Color color) {
        g.setFont(BASE.deriveFont(bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        g.drawString(value, x, y);
    }
}
