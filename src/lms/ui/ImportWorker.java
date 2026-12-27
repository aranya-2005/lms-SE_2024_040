package lms.ui;

import lms.service.LibraryController;

import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ImportWorker extends SwingWorker<Integer, Integer> {

    private static final String[][] SAMPLE_BOOKS = {
            {"S001", "Design Patterns", "Erich Gamma"},
            {"S002", "The Pragmatic Programmer", "Andrew Hunt"},
            {"S003", "Code Complete", "Steve McConnell"},
            {"S004", "Java Concurrency in Practice", "Brian Goetz"},
            {"S005", "Domain-Driven Design", "Eric Evans"},
            {"S006", "Clean Architecture", "Robert C. Martin"},
            {"S007", "Head First Design Patterns", "Eric Freeman"},
            {"S008", "Algorithms", "Robert Sedgewick"},
            {"S009", "Operating System Concepts", "Abraham Silberschatz"},
            {"S010", "Database System Concepts", "Abraham Silberschatz"}
    };

    private final LibraryController controller;
    private final JProgressBar progressBar;
    private final IntConsumer onSuccess;
    private final Consumer<String> onError;

    public ImportWorker(LibraryController controller, JProgressBar progressBar,
                        IntConsumer onSuccess, Consumer<String> onError) {
        this.controller = controller;
        this.progressBar = progressBar;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Integer doInBackground() throws Exception {
        int added = 0;
        for (int i = 0; i < SAMPLE_BOOKS.length; i++) {
            String[] book = SAMPLE_BOOKS[i];
            if (!controller.hasItem(book[0])) {          // skip ids that already exist
                controller.addItem("Book", book[0], book[1], book[2]);
                added++;
            }
            Thread.sleep(400);                            // simulate slow work
            publish((i + 1) * 100 / SAMPLE_BOOKS.length);
        }
        return added;
    }

    @Override
    protected void process(List<Integer> percents) {
        progressBar.setValue(percents.get(percents.size() - 1));
    }

    @Override
    protected void done() {
        try {
            int added = get();
            progressBar.setString("Imported " + added + " book(s)");
            onSuccess.accept(added);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            onError.accept(e.getCause().getMessage());
        }
    }
}