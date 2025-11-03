package com.tutorialsninja.steps;

import com.tutorialsninja.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;


public class Hooks {

    @Before
    public void setUp(Scenario scenario) {
        DriverManager.initializeDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        DriverManager.quitDriver();
    }
}
