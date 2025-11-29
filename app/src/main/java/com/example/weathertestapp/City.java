package com.example.weathertestapp;

public class City {
    private String name;
    private float currentTemp;
    private String condition;
    private float minTemp;
    private float maxTemp;
    private String localTime;
    private boolean dataLoaded = false;

    public City(String name) {
        this.name = name;
        this.currentTemp = 0.0f;
        this.condition = "Đang tải...";
        this.minTemp = 0.0f;
        this.maxTemp = 0.0f;
        this.localTime = "xx:xx";
    }


    public String getName() { return name; }
    public float getCurrentTemp() { return currentTemp; }
    public String getCondition() { return condition; }
    public float getMinTemp() { return minTemp; }
    public float getMaxTemp() { return maxTemp; }
    public String getLocalTime() { return localTime; }
    public boolean isDataLoaded() { return dataLoaded; }


    public void setCurrentTemp(float currentTemp) { this.currentTemp = currentTemp; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setMinTemp(float minTemp) { this.minTemp = minTemp; }
    public void setMaxTemp(float maxTemp) { this.maxTemp = maxTemp; }
    public void setLocalTime(String localTime) { this.localTime = localTime; }
    public void setDataLoaded(boolean dataLoaded) { this.dataLoaded = dataLoaded; }

}