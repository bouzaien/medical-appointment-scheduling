package ui;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.testfx.util.WaitForAsyncUtils;
import support.AppTest;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Not a check: plays a short tour of the app and saves one frame every ~80 ms to target/video/
 * (open dialogs drawn over the window, plus a cursor), for the demo video on the portfolio.
 * Run with: mvn test -Dvideo -Dtest=DemoVideoTest, then encode the frames (see frames.txt).
 */
@EnabledIfSystemProperty(named = "video", matches = ".*")
class DemoVideoTest extends AppTest {

    @Test
    void recordTheTour() throws Exception {
        Recorder rec = new Recorder(stage, new File("target/video"));
        rec.start();
        try {
            pause(1500);
            // find a patient and fix her first name
            slowWrite("search", "knight");
            pause(800);
            clickOn("Isaiah Knight");
            pause(1500);
            press("edit");
            pause(900);
            type("firstNameField", "Isaac");
            pause(700);
            dialogPress("ok");
            pause(1800);
            interact(() -> this.<javafx.scene.control.TextField>inTab("search").clear());
            pause(600);

            // doctors and visits
            openTab("Doctors");
            pause(700);
            clickOn("Callie Torres");
            pause(1800);
            openTab("Visits");
            pause(700);
            clickOn((javafx.scene.Node) inTab("new"));
            pause(900);
            interact(() -> {
                this.<javafx.scene.control.ChoiceBox<String>>inDialog("patientChoice").getSelectionModel().select("Ramirez Sara");
                this.<javafx.scene.control.ChoiceBox<String>>inDialog("doctorChoice").getSelectionModel().select("Torres Callie");
            });
            pause(700);
            type("priceField", "30");
            pause(700);
            dialogPress("ok");
            pause(1500);

            // prescriptions, then dark mode
            openTab("Prescriptions");
            pause(700);
            clickOn("Ventoline");
            pause(1800);
            clickOn("#darkMode");
            pause(1500);
            openTab("Patients");
            pause(700);
            clickOn("Ellen Dempsey");
            pause(2200);
        } finally {
            rec.stop();
        }
    }

    private void pause(long ms) {
        sleep(ms, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void slowWrite(String fieldId, String text) {
        clickOn((javafx.scene.Node) inTab(fieldId));
        for (char c : text.toCharArray()) {
            write(c);
            sleep(110, TimeUnit.MILLISECONDS);
        }
    }

    /** Captures the main window (and any dialog on top of it) at a fixed rate. */
    static class Recorder {
        private final Stage main;
        private final File dir;
        private final Set<Scene> tracked = Collections.newSetFromMap(new WeakHashMap<>());
        private volatile boolean running;
        private double mouseX = -100, mouseY = -100;
        private boolean pressed;
        private int frame;
        private long startedAt;
        private Thread thread;

        Recorder(Stage main, File dir) throws Exception {
            this.main = main;
            this.dir = dir;
            if (dir.exists()) for (File f : dir.listFiles()) f.delete();
            dir.mkdirs();
        }

        void start() {
            running = true;
            startedAt = System.nanoTime();
            thread = new Thread(() -> {
                while (running) {
                    long t = System.nanoTime();
                    CountDownLatch done = new CountDownLatch(1);
                    Platform.runLater(() -> { try { capture(); } catch (Exception e) { e.printStackTrace(); } finally { done.countDown(); } });
                    try {
                        done.await(2, TimeUnit.SECONDS);
                        long left = 80 - (System.nanoTime() - t) / 1_000_000;
                        if (left > 0) Thread.sleep(left);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            });
            thread.setDaemon(true);
            thread.start();
        }

        void stop() throws Exception {
            running = false;
            thread.join(3000);
            double seconds = (System.nanoTime() - startedAt) / 1e9;
            // frames.txt: how many frames over how long, so the encoder keeps real-time speed
            Files.writeString(new File(dir, "frames.txt").toPath(),
                    String.format(java.util.Locale.ROOT, "frames=%d%nseconds=%.2f%nfps=%.3f%n", frame, seconds, frame / seconds));
        }

        private void track(Scene scene) {
            if (scene == null || !tracked.add(scene)) return;
            scene.addEventFilter(MouseEvent.ANY, e -> {
                mouseX = e.getScreenX();
                mouseY = e.getScreenY();
                if (e.getEventType() == MouseEvent.MOUSE_PRESSED) pressed = true;
                if (e.getEventType() == MouseEvent.MOUSE_RELEASED) pressed = false;
            });
        }

        private void capture() throws Exception {
            Scene scene = main.getScene();
            track(scene);
            BufferedImage img = SwingFXUtils.fromFXImage(scene.getRoot().snapshot(null, null), null);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double ox = main.getX() + scene.getX(), oy = main.getY() + scene.getY();
            List<Window> windows = List.copyOf(Window.getWindows());
            for (Window w : windows) {
                if (w == main || !(w instanceof Stage) || !w.isShowing() || w.getScene() == null) continue;
                track(w.getScene());
                BufferedImage d = SwingFXUtils.fromFXImage(w.getScene().getRoot().snapshot(null, null), null);
                // dim the window behind, then draw the dialog where it sits (kept inside the frame)
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, img.getWidth(), img.getHeight());
                g.setComposite(AlphaComposite.SrcOver);
                int x = (int) Math.round(w.getX() + w.getScene().getX() - ox);
                int y = (int) Math.round(w.getY() + w.getScene().getY() - oy);
                x = Math.max(0, Math.min(img.getWidth() - d.getWidth(), x));
                y = Math.max(0, Math.min(img.getHeight() - d.getHeight(), y));
                g.setColor(new Color(0, 0, 0, 60));
                g.fillRoundRect(x - 3, y - 1, d.getWidth() + 6, d.getHeight() + 6, 14, 14);
                g.drawImage(d, x, y, null);
            }
            // the cursor
            int cx = (int) Math.round(mouseX - ox), cy = (int) Math.round(mouseY - oy);
            int r = pressed ? 8 : 11;
            g.setColor(new Color(30, 30, 30, 90));
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setStroke(new BasicStroke(2f));
            g.setColor(Color.WHITE);
            g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
            g.dispose();
            // JPEG frames (opaque RGB): what the ffmpeg bundled with Playwright reads
            BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D r2 = rgb.createGraphics();
            r2.drawImage(img, 0, 0, null);
            r2.dispose();
            ImageIO.write(rgb, "jpg", new File(dir, String.format("frame-%05d.jpg", frame++)));
        }
    }
}
