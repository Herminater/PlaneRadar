package com.example.flyradar_backend;
import java.lang.Math;

import java.util.Random;

public class Plane {

    private int id;
    private int health;
    private int attack;
    private int pos_x;
    private int pos_y;
    private int dir;
    private int vel;
    private Random randomGenerate;

    public Plane(Integer ID){
        System.out.println("Making new plane");
        randomGenerate = new Random();
        health = randomGenerate.nextInt(100000);
        attack = randomGenerate.nextInt(1000);
        pos_x = randomGenerate.nextInt(100);
        pos_y = randomGenerate.nextInt(100);
        vel = 10;
        dir = 0; 
        id = ID;
        
    }

    public int getHealth(){
        return health;
    }
    public int getAttack(){
        return attack;
    }public int getPosX(){
        return pos_x;
    }public int getPosY(){
        return pos_y;
    }

    public void setPosX(int x){
        if (x<0){
            return;
        }
        if (x>100){
            x = 100;
        }
        pos_x = x;
    }

    public void setPosY(int y){
        if (y<0){
            return;
        }   
        if (y>100){
            y = 100;
        }
        pos_y = y;
    }

    public void setVel(int v){
        vel = v % 10;
    }

    public void move(){
        int xMove =(int) Math.round(Math.cos(dir));
        int yMove =(int) Math.round(Math.sin(dir));
        setPosX(pos_x+vel*xMove);
        setPosY(pos_y+vel*yMove);

    }   


    public void turn(double rad){
        if (rad<0){
            return;
        }
        System.out.println("Turning");
        dir += rad;
        while (rad >= 2*Math.PI){
            rad -= 2*Math.PI;
        }
    }

    public void randomMove(){
        double rangeMin = -2*Math.PI;
        double rangeMax = 2*Math.PI;
        double randomTurn = rangeMin + (rangeMax - rangeMin) * randomGenerate.nextDouble();
        turn(randomTurn);
        move();
    }

    @Override
    public String toString(){
        return "HA";
    }

    public int getId(){
        return id;
    }
}
