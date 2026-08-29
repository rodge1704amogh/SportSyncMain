package com.sport.view.BusinessView;

public class PartnerDashboardView implements Runnable {

    @Override
    public void run() {
        new PartnerMainLayout().run();
    }
}
