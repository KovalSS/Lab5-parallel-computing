import java.util.ArrayList;

public class ThreadPool {
    private final Queue taskQueue;
    private final ArrayList<Worker> workers;
    private volatile boolean isShutdown = false;

    public ThreadPool(int numThreads) {
        taskQueue = new Queue();
        workers = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            Worker worker = new Worker(taskQueue, "Worker-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    public void submit(Runnable task) {
        if (!isShutdown) {
            taskQueue.addTask(task);
        }
    }

    public void shutdown() {
        isShutdown = true;
        taskQueue.stopWaiting();
        for (Worker w : workers) {
            try { w.join(); } catch (InterruptedException e) {}
        }
    }
}