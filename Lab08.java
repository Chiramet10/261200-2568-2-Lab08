// Lab08.java
// Multiple turtles using Threads (1 turtle = 1 thread)

public class Lab08 {

    // ---- Worker that controls ONE Turtle in ONE Thread ----
    static class TurtleWorker implements Runnable {
        private final Turtle t;
        private final int job;

        TurtleWorker(Turtle t, int job) {
            this.t = t;
            this.job = job;
        }

        @Override
        public void run() {
            // Give each turtle its own style
            t.speed(10);     // fast animation
            t.width(2);

            switch (job) {
                case 1 -> drawSpiralBackground(t);
                case 2 -> drawStar(t, 5, 140);
                case 3 -> drawFlower(t, 12, 55);
                case 4 -> drawFrame(t, 380);
                default -> { /* no-op */ }
            }
        }

        // Small helper to show concurrency more clearly
        private void nap(long ms) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException ignored) {
            }
        }

        private void drawSpiralBackground(Turtle t) {
            t.up();
            t.setPosition(-180, -140);   // ✅ fixed: goTo -> setPosition
            t.down();
            t.penColor("lightgray");

            for (int i = 0; i < 260; i++) {
                t.forward(2 + i * 0.6);
                t.left(18);
                if (i % 10 == 0) nap(5);
            }
        }

        private void drawStar(Turtle t, int points, double size) {
            t.penColor("gold");
            t.width(4);
            t.up();
            t.setPosition(120, 120);     // ✅ fixed
            t.down();

            // classic star turn = 180 - 180/points (for odd points)
            double turn = 180.0 - (180.0 / points);
            for (int i = 0; i < points; i++) {
                t.forward(size);
                t.right(turn);
                nap(15);
            }
        }

        private void drawFlower(Turtle t, int petals, double radius) {
            t.penColor("hotpink");
            t.width(3);
            t.up();
            t.setPosition(-60, 60);      // ✅ fixed
            t.down();

            for (int p = 0; p < petals; p++) {
                // petal = 2 arcs
                arc(t, radius, 60);
                t.left(120);
                arc(t, radius, 60);
                t.left(360.0 / petals);
                nap(10);
            }

            // center dot
            t.dot("red", 18);
        }

        private void arc(Turtle t, double r, double angleDeg) {
            // approximate an arc with small segments
            int steps = (int) Math.max(10, angleDeg);
            double stepAngle = angleDeg / steps;
            double stepLen = 2.0 * Math.PI * r * (stepAngle / 360.0);

            for (int i = 0; i < steps; i++) {
                t.forward(stepLen);
                t.left(stepAngle);
            }
        }

        private void drawFrame(Turtle t, double size) {
            t.penColor("black");
            t.width(2);
            t.up();
            t.setPosition(-190, -190);   // ✅ fixed
            t.down();

            for (int i = 0; i < 4; i++) {
                t.forward(size);
                t.left(90);
                nap(20);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Create multiple turtles (each in its own thread)
        Turtle t1 = new Turtle();
        Turtle t2 = new Turtle();
        Turtle t3 = new Turtle();
        Turtle t4 = new Turtle();

        Thread th1 = new Thread(new TurtleWorker(t1, 1), "turtle-spiral");
        Thread th2 = new Thread(new TurtleWorker(t2, 2), "turtle-star");
        Thread th3 = new Thread(new TurtleWorker(t3, 3), "turtle-flower");
        Thread th4 = new Thread(new TurtleWorker(t4, 4), "turtle-frame");

        th1.start();
        th2.start();
        th3.start();
        th4.start();

        // Wait until all turtles finish drawing
        th1.join();
        th2.join();
        th3.join();
        th4.join();

        // Save the canvas to an image file (PNG/JPG)
        Turtle.save("output.png");

        // Optional:
        // Turtle.exit();
    }
}