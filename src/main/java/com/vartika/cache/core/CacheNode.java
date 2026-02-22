package com.vartika.cache.core;

// this will store metadata
public class CacheNode<K, V> {
	private final K key;
	private final V value;
	private final long expiryTime;
	
	public CacheNode(K key, V value, long ttlM) {
		this.key = key;
		this.value = value;
		this.expiryTime = ttlM > 0 ? System.currentTimeMillis() + ttlM : Long.MAX_VALUE;
	}
	
	public boolean isExpired() {
		return System.currentTimeMillis() > expiryTime;
	}
	
	public V getValue() {
		return value;
	}
	
	public K getKey() {
		return key;
	}
}
