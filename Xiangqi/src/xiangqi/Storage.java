/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

import java.util.ArrayList;

/**
 *
 * @author gpopo
 */
public class Storage implements IStorage {

    private ArrayList<Player> players;
    private ArrayList<String> gameLogs;

    public Storage() {
        this.players  = new ArrayList<>();
        this.gameLogs = new ArrayList<>();
    }

    @Override
    public void createPlayer(Player player) {
        players.add(player);
    }

    @Override
    public Player getPlayer(String username) {
        for (Player p : players) {
            if (p.getUsername().equalsIgnoreCase(username)) return p;
        }
        return null;
    }

    @Override
    public ArrayList<Player> getAllPlayers() {
        return players;
    }

    @Override
    public boolean updatePlayer(Player updated) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getUsername().equalsIgnoreCase(updated.getUsername())) {
                players.set(i, updated);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deletePlayer(String username) {
        Player p = getPlayer(username);
        if (p != null) { players.remove(p); return true; }
        return false;
    }

    @Override
    public boolean usernameExists(String username) {
        return getPlayer(username) != null;
    }

    @Override
    public void saveGameLog(String log) {
        gameLogs.add(log);
    }

    @Override
    public ArrayList<String> getLogsByPlayer(String username) {
        ArrayList<String> result = new ArrayList<>();
        for (int i = gameLogs.size() - 1; i >= 0; i--) {
            if (gameLogs.get(i).contains(username)) result.add(gameLogs.get(i));
        }
        return result;
    }
}
