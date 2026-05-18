package com.example.smartpill;
public class Appointment {
    public String title;
    public String date;
    public String status;
    public Appointment(String title, String date, String status) {
        this.title = title;
        this.date = date;
        this.status = status;
    }
}