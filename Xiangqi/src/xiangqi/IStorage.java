/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package xiangqi;

import java.util.ArrayList;

/**
 *
 * @author gpopo
 */
public interface IStorage {
    void createPlayer(Player player);
    Player getPlayer(String username);
    ArrayList<Player> getAllPlayers();
    boolean updatePlayer(Player player);
    boolean deletePlayer(String username);
    boolean usernameExists(String username);

    void saveGameLog(String log);
    ArrayList<String> getLogsByPlayer(String username);
}
