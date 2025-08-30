package ru.vgreshnov.pro;

class Task implements Runnable {
    private String name;

    @Override
    public void run() {
        System.out.println(name);
    }

    public Task(String name) {
        this.name = name;
    }

}

