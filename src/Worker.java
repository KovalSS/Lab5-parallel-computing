
public class Worker extends Thread {
    private final Queue taskQueue;

    public Worker(Queue taskQueue, String name) {
        super(name);
        this.taskQueue = taskQueue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Runnable task = taskQueue.getTask();
                if (task == null) break;
                task.run();
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}