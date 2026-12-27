package sectorvisual;

public record Option(String key, String title, String[] ids, String[] names) {
    public String currentName() {
        String v = Config.get(this);
        for (int i = 0; i < ids.length; i++) if (ids[i].equals(v)) return names[i];
        return names[0];
    }

    public void next(int step) {
        String v = Config.get(this);
        int index = 0;
        for (int i = 0; i < ids.length; i++) if (ids[i].equals(v)) index = i;
        Config.set(key, ids[Math.floorMod(index + step, ids.length)]);
    }
}
