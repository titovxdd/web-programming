package org.example.model.entity;

public class AreaVersion {
    private float x_offset;
    private float y_offset;
    private double rotation;
    private int baseVariant;
    private boolean published;


    public AreaVersion() {
    }
    public AreaVersion(float x_offset, float y_offset, double rotation){
        this.x_offset = x_offset;
        this.y_offset = y_offset;
        this.rotation = rotation;
    }

    public float getX_offset() {return x_offset;}
    public float getY_offset() {return y_offset;}
    public double getRotation() {return rotation;}
    public int getBaseVariant() {return baseVariant;}
}
