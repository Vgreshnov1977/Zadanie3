package ru.vgreshnov.pro;

public class MainApp {
    public static void main(String[] args) {

        ThreadPool pool = new ThreadPool(10);

        for (int i = 0; i < 5; i++) {
            Task ss = new Task("task" + i);
            pool.execute(ss);
            if (i == 2) {
                try {
                    pool.awaitTermination();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        pool.shutdown();

        for (int i = 0; i < 5; i++) {
            Task ss = new Task("task" + i);
            pool.execute(ss);
        }
    }
}
