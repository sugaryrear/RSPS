package io.xeros.model.world.objects;

import io.xeros.model.entity.player.Player;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PersonalObjectManager {
    private static PersonalObjectManager instance;
    private final Map<Player, List<PersonalObject>> personalObjects = new ConcurrentHashMap<>();

    public static PersonalObjectManager getInstance() {
        if (instance == null) {
            instance = new PersonalObjectManager();
        }
        return instance;
    }

    public void addPersonalObject(Player player, int objectId, int x, int y, int height, int face, int type) {
        PersonalObject obj = new PersonalObject(objectId, x, y, height, face, type, player);
        personalObjects.computeIfAbsent(player, k -> new ArrayList<>()).add(obj);
        obj.spawn();
    }

    public void removePersonalObject(Player player, int x, int y, int height) {
        List<PersonalObject> objects = personalObjects.get(player);
        if (objects != null) {
            objects.stream()
                    .filter(obj -> obj.getX() == x && obj.getY() == y && obj.getHeight() == height)
                    .findFirst()
                    .ifPresent(obj -> {
                        obj.remove();
                        objects.remove(obj);
                    });
        }
    }

    public void loadPlayerObjects(Player player) {
        List<PersonalObject> objects = personalObjects.get(player);
        if (objects != null) {
            objects.forEach(PersonalObject::spawn);
        }
    }

    public void clearPlayerObjects(Player player) {
        List<PersonalObject> objects = personalObjects.remove(player);
        if (objects != null && !objects.isEmpty()) {
            objects.forEach(PersonalObject::remove);
            objects.clear();
        }
    }
    public boolean hasObject(Player player, int x, int y, int height) {
        List<PersonalObject> objects = personalObjects.get(player);
        if (objects != null) {
            return objects.stream()
                    .anyMatch(obj -> obj.getX() == x && obj.getY() == y && obj.getHeight() == height);
        }
        return false;
    }
}