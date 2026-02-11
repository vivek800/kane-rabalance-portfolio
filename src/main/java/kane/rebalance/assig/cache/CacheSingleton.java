package kane.rebalance.assig.cache;

 
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CacheSingleton {

     
    private static CacheSingleton instance;

     
    private final Map<String, Object> cacheMap = new ConcurrentHashMap<>();

     private CacheSingleton() {}

     public static synchronized CacheSingleton getInstance() {
        if (instance == null) {
            instance = new CacheSingleton();
        }
        return instance;
    }

     public void put(String key, Object value)
     {
        cacheMap.put(key, value);
     }

     public Object get(String key)
     {
        return cacheMap.get(key);
     }

     public void remove(String key)
     {
        cacheMap.remove(key);
     }

     public void clear() {
        cacheMap.clear();
    }
}
