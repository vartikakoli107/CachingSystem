package com.vartika.cache.core;

import com.vartika.cache.eviction.EvictionPolicy;

import java.util.concurrent.locks.ReentrantLock;

public class CacheSegment<K, V> {
	private final InMemoryCache<K, V> cache;
	private final ReentrantLock lock = new ReentrantLock();
	
	// Constructor must match SegmentedCache call
	public CacheSegment(int capacity, long ttlMillis, EvictionPolicy<K> evictionPolicy) {
		this.cache = new InMemoryCache<>(capacity, evictionPolicy, ttlMillis);
	}
	
	public void put(K key, V value) {
		lock.lock();
		try {
			cache.put(key, value);
		} finally {
			lock.unlock();
		}
	}
	
	public V get(K key) {
		lock.lock();
		try {
			return cache.get(key);
		} finally {
			lock.unlock();
		}
	}
	
	public void remove(K key) {
		lock.lock();
		try {
			cache.remove(key);
		} finally {
			lock.unlock();
		}
	}
	
	public int size() {
		lock.lock();
		try {
			return cache.size();
		} finally {
			lock.unlock();
		}
	}
	
	public void clear() {
		lock.lock();
		try {
			cache.clear();
		} finally {
			lock.unlock();
		}
	}
}