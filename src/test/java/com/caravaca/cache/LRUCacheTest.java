package com.caravaca.cache;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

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

    @Test
    void multiThread() throws InterruptedException, ExecutionException {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        ExecutorService pool = Executors.newFixedThreadPool(10);
        var key = List.of("a","b","c","d","e","f","g");
        List<Future<?>> future = new ArrayList<>();

        for (int i = 0; i < 10000; i++){
            Future<?> f = pool.submit(() -> {
                for (int j = 0; j < 100; j++){
                    String k = key.get(ThreadLocalRandom.current().nextInt(key.size()));
                    cache.put(k, ThreadLocalRandom.current().nextInt(1000));
                    cache.get(k);
                }
            });
            future.add(f);
        }
        pool.shutdown();
        boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue(finished, "threads didn't finished");
        for(Future<?> f : future){
            f.get();
        }
        assertTrue(cache.size() <= 3);
    }
}
