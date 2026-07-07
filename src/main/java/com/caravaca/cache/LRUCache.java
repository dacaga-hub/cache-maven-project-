package com.caravaca.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LRUCache<K, V> {

    private final int capacity;
    private final Map<K, Node<K,V>> map;
    private final Node<K, V> head;
    private final Node<K, V> tail;


    public LRUCache(int capacity){

        if(capacity <= 0){
            throw new IllegalArgumentException("capacity must be positive, got" + capacity);
        }
        this.capacity = capacity;
        this.map = new HashMap<>();
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    public void put(K key, V value){
        //existing key
        if(map.containsKey(key)){
            Node<K,V> node = map.get(key);
            node.value = value;
            remove(node);
            addFirst(node);
            return;
        }
        //new key, no space
        if(map.size() >= capacity){
            Node<K,V> oldNode = tail.prev;
            remove(oldNode);
            map.remove(oldNode.key);
        }
        //new key, there's space
        Node<K,V> node = new Node<>(key, value);
        map.put(key, node);
        addFirst(node);
    }

    public V get(K key){

        if(!map.containsKey(key)){
            return null;
        }else{
            Node<K,V> node = map.get(key);
            remove(node);
            addFirst(node);
            return node.value;
        }
    }

    public void addFirst(Node<K,V> node){
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    public void remove(Node<K,V> node){
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
}
