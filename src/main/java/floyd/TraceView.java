package floyd;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TraceView {
    private TraceView() { }

    public static void open() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Floyd · Autopiloten der kører i ring");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(createContent());
            frame.pack();
            frame.setMinimumSize(new Dimension(1100, 820));
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }

    static JPanel createContent() {
        TracePanel trace = new TracePanel(Stations.example(true));
        JButton previous = new JButton("Forrige trin");
        JButton next = new JButton("Næste trin");
        Runnable update = () -> {
            previous.setEnabled(trace.stepIndex() > 0);
            next.setEnabled(trace.stepIndex() < trace.steps().size() - 1);
        };
        previous.addActionListener(event -> {
            trace.setStep(trace.stepIndex() - 1);
            update.run();
        });
        next.addActionListener(event -> {
            trace.setStep(trace.stepIndex() + 1);
            update.run();
        });
        JComboBox<String> examples = new JComboBox<>(new String[]{"Med ring · E → C", "Med udgang · E → F"});
        examples.addActionListener(event -> {
            trace.setStation(Stations.example(examples.getSelectedIndex() == 0));
            update.run();
        });
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        controls.add(examples);
        controls.add(previous);
        controls.add(next);
        JPanel content = new JPanel(new BorderLayout());
        content.add(trace, BorderLayout.CENTER);
        content.add(controls, BorderLayout.NORTH);
        update.run();
        return content;
    }

    /** Eksporterer den rigtige Swing-komponent uden krav om et åbent vindue. */
    public static void exportScreenshots(Path directory) throws Exception {
        Files.createDirectories(directory);
        SwingUtilities.invokeAndWait(() -> {
            TracePanel trace = new TracePanel(Stations.example(true));
            trace.setSize(trace.getPreferredSize());
            for (int i = 0; i < 4; i++) {
                trace.setStep(i);
                save(trace, directory.resolve(String.format("%02d-detektion-trin-%d.png", i + 1, i)));
            }
            int entryEnd = 0;
            for (int i = 0; i < trace.steps().size(); i++) {
                if (trace.steps().get(i).phase() == Floyd.Phase.ENTRY) entryEnd = i;
            }
            trace.setStep(entryEnd);
            save(trace, directory.resolve("05-indgang-c.png"));
            trace.setStep(trace.steps().size() - 1);
            save(trace, directory.resolve("06-ringlaengde-3.png"));
            trace.setStation(Stations.example(false));
            trace.setStep(trace.steps().size() - 1);
            save(trace, directory.resolve("07-uden-ring.png"));
        });
    }

    private static void save(TracePanel trace, Path file) {
        BufferedImage image = new BufferedImage(trace.getWidth(), trace.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            trace.paint(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
