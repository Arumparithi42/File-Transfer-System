package DataBase;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class PeerStorage implements Serializable {
    private static final String FILE_PATH = "peers.dat";
    private Map<String, String> peerMap; // key: "ip:port", value: username

    public PeerStorage() {
        load();
    }

    @SuppressWarnings("unchecked")
    public void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            peerMap = (Map<String, String>) ois.readObject();
        } catch (Exception e) {
            peerMap = new HashMap<>();
        }
    }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(peerMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void upsertPeer(String ip, int port, String username) {
        peerMap.put(ip + ":" + port, username);
        save();
    }

    public String getPeerUsername(String ip, int port) {
        return peerMap.get(ip + ":" + port);
    }
}
