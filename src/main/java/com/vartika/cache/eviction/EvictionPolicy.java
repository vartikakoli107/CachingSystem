package com.vartika.cache.eviction;

// strategy Pattern for eviction
public interface EvictionPolicy<K> {
	void onPut(K key);
	
	void onGet(K key);
	
	K evict();
}
