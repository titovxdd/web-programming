package org.example.model.entity;

public class Point {
    public float x;
    public float y;
    public int r;
    public boolean hit;
    public long timestamp;

    public Point() {}

    public Point(int x, int y, int r, boolean hit, long timestamp){
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
    }

    public Point(int x, int y){
        this.x = x;
        this.y = y;
        this.r = 0;
        this.hit = false;
        this.timestamp = 0;
    }

}
