package com.vartika.cache.core;

import com.vartika.cache.eviction.EvictionPolicy;

import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCache<K, V> implements Cache<K, V> {
	private final ConcurrentHashMap<K, CacheNode<K, V>> storage;
	private final EvictionPolicy<K> evictionPolicy;
	private final int capacity;
	private final long ttlMillis;
	
	public InMemoryCache(int capacity,
	                     EvictionPolicy<K> evictionPolicy,
	                     long ttlMillis) {
		this.capacity = capacity;
		this.evictionPolicy = evictionPolicy;
		this.ttlMillis = ttlMillis;
		this.storage = new ConcurrentHashMap<>();
	}
	
	@Override
	public void put(K key, V value) {
		boolean isNewKey = !storage.containsKey(key);
		if (isNewKey && storage.size() >= capacity) {
			K evictKey = evictionPolicy.evict();
			if (evictKey != null) {
				storage.remove(evictKey);
			}
		}
		CacheNode<K, V> node = new CacheNode<>(key, value, ttlMillis);
		storage.put(key, node);
		evictionPolicy.onPut(key);
	}
	
	@Override
	public V get(K key) {
		CacheNode<K, V> node = storage.get(key);
		if (node == null) {
			return null;
		}
		if (node.isExpired()) {
			storage.remove(key);
			return null;
		}
		evictionPolicy.onGet(key);
		return node.getValue();
	}
	
	@Override
	public void remove(K key) {
		storage.remove(key);
	}
	
	@Override
	public int size() {
		return storage.size();
	}
	
	@Override
	public void clear() {
		storage.clear();
	}
}