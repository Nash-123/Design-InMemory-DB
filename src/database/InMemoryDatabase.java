package database;

import java.util.*;

public class InMemoryDatabase {

    static class Pair{
        int existingvalue;
        Long existingexpiryTime;

        public Pair(int value, Long expiryTime) {
            this.existingvalue = value;
            this.existingexpiryTime = expiryTime;
        }
    }

    private final HashMap<String, HashMap<String, Integer>> dataStore;
    private final List<String> list;

    private final HashMap<String, HashMap<String,Pair>> ttlDataStore;

    // Snapshot storage -> {"IncrementCOunter1" : snapshot1 , "IncrementCounter2" : snapshot2}
    private final HashMap<Integer, HashMap<String,HashMap<String, Pair>>> snapshotDataStore;

    private int backupIdCounter;

    public InMemoryDatabase() {
        this.dataStore = new HashMap<>();
        this.list = new ArrayList<>();
        this.ttlDataStore = new HashMap<>();
        this.snapshotDataStore = new HashMap<>();

        this.backupIdCounter = 0;
    }

    public String setOrInc(String key, String field, int value) {

        dataStore.putIfAbsent(key,new HashMap<>());

        int getVal = dataStore.get(key).getOrDefault(field,0);
        int newVal = getVal + value;

        dataStore.get(key).put(field,newVal);

        return Integer.valueOf(newVal).toString();
    }

    public String get(String key, String field) {

        if(key == null || !dataStore.containsKey(key) || !dataStore.get(key).containsKey(field)){
            return "";
        }

        return String.valueOf(dataStore.get(key).get(field));
    }


    public boolean delete(String key, String field) {

        if(key == null || !dataStore.containsKey(key) || !dataStore.get(key).containsKey(field)){
            return false;
        }

        dataStore.get(key).remove(field);
        dataStore.remove(key);
        return true;
    }

    public List<String> fetch(String field, int value) {

        for(String key : dataStore.keySet()){
            if(dataStore.get(key).getOrDefault(field,0) == value){
                list.add(key);
            }
        }
        Collections.sort(list);

        return list;
    }

    public String setOrIncWithTtl( String key, String field, int value, long currentTime, long ttl ) {

        long expiryTime = currentTime + ttl;

        ttlDataStore.putIfAbsent(key,new HashMap<>());

        Pair pair = ttlDataStore.get(key).getOrDefault(field,new Pair(0,0L));
        int newVal = pair.existingvalue;
        long newExpiryTime = pair.existingexpiryTime;

        if(currentTime > pair.existingexpiryTime){
            newVal = value;
            newExpiryTime = expiryTime;
        }

        ttlDataStore.get(key).put(field,new Pair(newVal,newExpiryTime));

        return Integer.valueOf(newVal).toString();

    }

    public String get( String key, String field, long currentTime ) {

        Pair pair = ttlDataStore.get(key).getOrDefault(field,new Pair(0,0L));
        int getVal = pair.existingvalue;
        long getExpiryTime = pair.existingexpiryTime;

        if(currentTime > getExpiryTime){
            return "";
        }

        return Integer.valueOf(getVal).toString();



    }

    public int backup() {

        backupIdCounter++;

        HashMap<String, HashMap<String,Pair>> tempSnapshot = new HashMap<>();

        for(String key : ttlDataStore.keySet()){

            HashMap<String,Pair> fetchMap = ttlDataStore.get(key);

            HashMap<String, Pair> copiedFields = new HashMap<>();

            for(String field : fetchMap.keySet()){
                Pair pair = fetchMap.get(field);
                int value = pair.existingvalue;
                long expiryTime = pair.existingexpiryTime;

                copiedFields.put(field, new Pair(value,expiryTime));
            }

            tempSnapshot.put(key,copiedFields);
        }

        snapshotDataStore.put(backupIdCounter,tempSnapshot);
        return backupIdCounter;
    }

    public void restore(int backupId) {

        if(!snapshotDataStore.containsKey(backupId)){
            return;
        }

        HashMap<String, HashMap<String,Pair>> snapshot = snapshotDataStore.get(backupId);


        ttlDataStore.clear();


        for(String key : snapshot.keySet()){

            HashMap<String,Pair> fields = snapshot.get(key);

            HashMap<String, Pair> copiedFields = new HashMap<>();

            for(String field : fields.keySet()){
                Pair pt = fields.get(field);
                int value = pt.existingvalue;
                long expiryTime = pt.existingexpiryTime;

                copiedFields.put(field, new Pair(value,expiryTime));
            }

            ttlDataStore.put(key,copiedFields);
        }

    }
}
