package lms;

public class RaceDemo {

    private static final int INCREMENTS = 1_000_000;

    private static volatile int unsafeCounter = 0;
    private static int safeCounter = 0;

    private static void incrementUnsafe() {
        unsafeCounter++;
    }

    private static synchronized void incrementSafe() {
        safeCounter++;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int run = 1; run <= 5; run++) {
            unsafeCounter = 0;
            safeCounter = 0;

            runWithTwoThreads(RaceDemo::incrementUnsafe);
            runWithTwoThreads(RaceDemo::incrementSafe);

            int expected = 2 * INCREMENTS;
            System.out.println("Run " + run);
            System.out.println("Expected      : " + expected);
            System.out.println("Unsynchronized: " + unsafeCounter
                    + (unsafeCounter != expected ? "  <-- updates were lost" : ""));
            System.out.println("Synchronized  : " + safeCounter);
            System.out.println();
        }
    }

    private static void runWithTwoThreads(Runnable increment) throws InterruptedException {
        Runnable work = () -> {
            for (int i = 0; i < INCREMENTS; i++) {
                increment.run();
            }
        };
        Thread first = new Thread(work);
        Thread second = new Thread(work);
        first.start();
        second.start();
        first.join();
        second.join();
    }
}