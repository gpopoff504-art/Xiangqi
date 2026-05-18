/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

import java.time.LocalDate;

/**
 *
 * @author gpopo
 */
public class Player {
    private String username;
    private String password;
    private int points;
    private LocalDate joinDate;
    private boolean active;

    public Player(String username, String password) {
        this.username = username;
        this.password = password;
        this.points   = 0;
        this.joinDate = LocalDate.now();
        this.active   = true;
    }

    public String getUsername()    { return username; }
    public String getPassword()    { return password; }
    public int getPoints()         { return points; }
    public LocalDate getJoinDate() { return joinDate; }
    public boolean isActive()      { return active; }

    public void setPassword(String password) { this.password = password; }
    public void setPoints(int points)        { this.points = points; }
    public void setActive(boolean active)    { this.active = active; }

    public void addPoints(int pts) { this.points += pts; }

    @Override
    public String toString() {
        return username + "," + password + "," + points + "," + joinDate + "," + active;
    }
}
