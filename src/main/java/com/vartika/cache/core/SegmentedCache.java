package com.vartika.cache.core;

import com.vartika.cache.eviction.EvictionPolicy;

public class SegmentedCache<K, V> implements Cache<K, V> {
	private final int numberOfSegments;
	private final CacheSegment<K, V>[] segments;
	
	@SuppressWarnings("unchecked")
	public SegmentedCache(int totalCapacity, long ttlMillis, int numberOfSegments,
	                      EvictionPolicy<K> evictionPolicy) {
		this.numberOfSegments = numberOfSegments;
		this.segments = new CacheSegment[numberOfSegments];
		int capacityPerSegment = totalCapacity / numberOfSegments;
		for (int i = 0; i < numberOfSegments; i++) {
			segments[i] = new CacheSegment<>(capacityPerSegment, ttlMillis, evictionPolicy);
		}
	}
	
	private int getSegmentIndex(K key) {
		return (key.hashCode() & 0x7fffffff) % numberOfSegments;
	}
	
	private CacheSegment<K, V> getSegment(K key) {
		return segments[getSegmentIndex(key)];
	}
	
	@Override
	public void put(K key, V value) {
		getSegment(key).put(key, value);
	}
	
	@Override
	public V get(K key) {
		return getSegment(key).get(key);
	}
	
	@Override
	public void remove(K key) {
		getSegment(key).remove(key);
	}
	
	@Override
	public int size() {
		int total = 0;
		for (CacheSegment<K, V> segment : segments) {
			total += segment.size();
		}
		return total;
	}
	
	@Override
	public void clear() {
		for (CacheSegment<K, V> segment : segments) {
			segment.clear();
		}
	}
}