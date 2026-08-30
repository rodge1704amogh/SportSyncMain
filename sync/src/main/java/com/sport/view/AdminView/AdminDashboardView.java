package com.sport.view.AdminView;

public class AdminDashboardView implements Runnable {

    @Override
    public void run() {
        new AdminMainLayout().run();
    }
}
