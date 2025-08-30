package ru.vgreshnov.pro;

import java.util.LinkedList;
import java.util.concurrent.CountDownLatch;

public class ThreadPool {
    private final LinkedList<Runnable> linkedList;
    private Consumer[] consumers;
    private Object lock = new Object(); // Объект синхронизации
    private volatile Boolean isShutdown = false;
    private CountDownLatch latch = new CountDownLatch(0);

    class Consumer extends Thread {
        private LinkedList<Runnable> linkedList;

        public Consumer(String name, LinkedList<Runnable> linkedList) {
            super(name);
            this.linkedList = linkedList;
        }

        @Override
        public void run() {
            while (true) { // Бесконечный цикл для получения задач
                try {
                    Runnable task = getTask();
                    if (task == null) {
                        continue;
                    }
                    System.out.println(Thread.currentThread().getName() + ": run task: " + task);
                    Thread.sleep(500); // Имитация выполнения задачи
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break; // Прерываем цикл при исключении
                }
            }
        }

        public Runnable getTask() throws InterruptedException {
            synchronized (lock) {
                while (linkedList.size() == 0) {
                    System.out.println(Thread.currentThread().getName() + ": wait task...");
                    lock.wait(); // Поток ждет, пока задача не появится
                }
                Runnable task = linkedList.getFirst();
                linkedList.removeFirst();
                task.run();
                latch.countDown(); // Уменьшаем счетчик перед добавлением в очередь
                //System.out.println("latch.niz=" + latch);
                return task;
            }
        }
    }

    public ThreadPool(int consumerSize) {
        this.linkedList = new LinkedList<>();
        consumers = new Consumer[consumerSize];

        for (int i = 0; i < consumerSize; i++) {
            consumers[i] = new Consumer("consumerThread" + i, linkedList);
            System.out.println("run consumer : " + consumers[i].getName());
            consumers[i].start();
        }
    }

    public void execute(Runnable v) {
        try {
            if (isShutdown) {
                throw new IllegalStateException("Pool of threads now is shutdown, new tasks not accepted.");
            } else {
                addTask(v);
                latch = new CountDownLatch((int) (latch.getCount() + 1));
                //System.out.println("latch.2=" + latch);
            }
        } catch (IllegalStateException e) {
            Thread.currentThread().interrupt();
            System.err.println("Thread interrupted. " + e.getMessage());
        }
    }

    public void shutdown() {
        for (Consumer thread : consumers) {
            thread.interrupt();
            isShutdown = true;
        }
    }

    public void awaitTermination() throws InterruptedException {
        latch.await(); // Блокируется до завершения всех задач
    }

    // Метод для добавления задач
    public void addTask(Runnable task) {
        synchronized (lock) {
            linkedList.addLast(task);
            System.out.println(Thread.currentThread().getName() + ": add task: " + task);
            lock.notifyAll(); // Уведомляем все ожидающие потоки
        }
    }

}
