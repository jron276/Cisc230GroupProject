package project;

public class Player{
    
    private String name;
    private int health;
    private double cash;

    public Player(String name) {
        this.name = name;
        health = 100;
        cash = 0;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public double getCash() {
        return cash;
    }

    public void heal(int amount) {
        health += amount;
    }

    public void recieveDamage(int damage) {
        health -= damage;
    }

    public void giveCash(int amount) {
        cash += amount;
    }

    public void resetHealth() {
        health = 100;
    }

    @Override 
    public String toString() {
        return "Name: " + name + "Health Remaining: " + health;
    }
} 