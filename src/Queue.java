import java.util.LinkedList;

public class Queue {
    private final java.util.Queue<Runnable> tasks;
    private volatile boolean isStopped = false;

    public Queue() {
        this.tasks = new LinkedList<>();
    }

    public synchronized void stopWaiting() {
        isStopped = true;
        notifyAll();
    }

    public synchronized void addTask(Runnable task) {
        if (isStopped) return;
        tasks.offer(task);
        notify();
    }

    public synchronized Runnable getTask() throws InterruptedException {
        while (tasks.isEmpty()) {
            if (isStopped) return null;
            wait();
        }
        return tasks.poll();
    }

    public synchronized int getSize() {
        return tasks.size();
    }
}