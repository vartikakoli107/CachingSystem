package com.vartika.cache.decorator;

import com.vartika.cache.core.Cache;

public class LoggingCacheDecorator<K, V> extends CacheDecorator<K, V> {
	public LoggingCacheDecorator(Cache<K, V> cache) {
		super(cache);
	}
	
	@Override
	public void put(K key, V value) {
		System.out.println("PUT -> Key: " + key);
		super.put(key, value);
	}
	
	@Override
	public V get(K key) {
		V value = super.get(key);
		System.out.println("GET -> Key: " + key + ", Value: " + value);
		return value;
	}
	
	@Override
	public void remove(K key) {
		System.out.println("REMOVE -> Key: " + key);
		super.remove(key);
	}
}