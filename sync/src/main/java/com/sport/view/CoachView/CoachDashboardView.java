package com.sport.view.CoachView;

public class CoachDashboardView implements Runnable {

    @Override
    public void run() {
        new CoachMainLayout().run();
    }
}
