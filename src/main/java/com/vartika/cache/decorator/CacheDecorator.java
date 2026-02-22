package com.vartika.cache.decorator;

import com.vartika.cache.core.Cache;

public abstract class CacheDecorator<K, V> implements Cache<K, V> {
	protected final Cache<K, V> cache;
	
	public CacheDecorator(Cache<K, V> cache) {
		this.cache = cache;
	}
	
	@Override
	public void put(K key, V value) {
		cache.put(key, value);
	}
	
	@Override
	public V get(K key) {
		return cache.get(key);
	}
	
	@Override
	public void remove(K key) {
		cache.remove(key);
	}
	
	@Override
	public void clear() {
		cache.clear();
	}
	
	@Override
	public int size() {
		return cache.size();
	}
}