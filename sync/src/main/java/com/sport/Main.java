package com.sport;

import com.sport.controller.AdminController.AdminController;

import javafx.application.Application;

public class Main {

    public static void main(String[] args) {

        System.out.println("Hello world!");
        System.out.println("hello ");
        Application.launch(AdminController.class, args);
        Application.launch(Homepage.class, args);

    }
