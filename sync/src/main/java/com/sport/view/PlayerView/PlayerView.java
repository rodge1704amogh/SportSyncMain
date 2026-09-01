package com.sport.view.PlayerView;

public class PlayerView implements Runnable {
    @Override
    public void run() {
        new PlayerLoginView().run();
    }
}