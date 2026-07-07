package com.caravaca.cache;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LRUCacheTest {

    @Test
    void storeAndRetrieveValue() {
        LRUCache<String, Integer> cache = new LRUCache<> (2);
        cache.put("a", 1);
        assertEquals(1, cache.get("a"));
    }

    @Test
    void expelsOldOneWhenExceedsCapacity() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);  //"a" is the older one
        assertNull(cache.get("a"));
        assertEquals(2, cache.get("b"));
        assertEquals(3, cache.get("c"));
    }

    @Test
    void updateRecencyWhenReading(){
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a",1);
        cache.put("b", 2);
        cache.get("a");  //Refresh "a", now "b" is the candidate to expel
        cache.put("c", 3);
        assertNull(cache.get("b"));
        assertEquals(1, cache.get("a"));
        assertEquals(3, cache.get("c"));
    }

   @Test
    void capacityZeroThrows(){
        assertThrows(IllegalArgumentException.class,
                 () -> new LRUCache<>(0));
    }

    @Test
    void putSameKeyDifferentValue(){
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("a", 4);  //update the value of the same key
        assertEquals(2, cache.get("b"));      //b still alive
        assertEquals(4, cache.get("a"));      //a still alive
    }
}
