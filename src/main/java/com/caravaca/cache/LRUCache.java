package com.caravaca.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LRUCache<K, V> {

    private final int capacity;
    private final Map<K, V> map;
    private List<K> list;


    public LRUCache(int capacity){

        if(capacity <= 0){
            throw new IllegalArgumentException("capacity must be positive, got" + capacity);
        }
        this.capacity = capacity;
        this.map = new HashMap<>();
        this.list = new ArrayList<>();
    }

    public void put(K key, V value){

        if(map.containsKey(key)){
            map.put(key, value);
            list.remove(key);
            list.add(key);
            return;
        }

        if(map.size() >= capacity){
            K oldK = list.get(0);
            map.remove(oldK);
            list.remove(oldK);
        }
         map.put(key, value);
        list.add(key);
    }

    public V get(K key){

        if(map.get(key) == null){
            return null;
        }else{
            list.remove(key);
            list.add(key);
            return map.get(key);
        }
    }
}
