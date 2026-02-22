package com.vartika.cache.decorator;

import com.vartika.cache.core.Cache;

import java.util.concurrent.atomic.AtomicLong;

public class MetricsCacheDecorator<K, V> implements Cache<K, V> {
	private final Cache<K, V> cache;
	private final AtomicLong hitCount = new AtomicLong();
	private final AtomicLong missCount = new AtomicLong();
	private final AtomicLong putCount = new AtomicLong();
	
	public MetricsCacheDecorator(Cache<K, V> cache) {
		this.cache = cache;
	}
	
	@Override
	public void put(K key, V value) {
		putCount.incrementAndGet();
		cache.put(key, value);
	}
	
	@Override
	public V get(K key) {
		V value = cache.get(key);
		if (value == null) {
			missCount.incrementAndGet();
		} else {
			hitCount.incrementAndGet();
		}
		return value;
	}
	
	@Override
	public void remove(K key) {
		cache.remove(key);
	}
	
	@Override
	public int size() {
		return cache.size();
	}
	
	@Override
	public void clear() {
		cache.clear();
	}
	
	public long getHitCount() {
		return hitCount.get();
	}
	
	public long getMissCount() {
		return missCount.get();
	}
	
	public long getPutCount() {
		return putCount.get();
	}
}