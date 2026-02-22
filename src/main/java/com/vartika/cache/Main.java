package com.vartika.cache;

import com.vartika.cache.core.Cache;
import com.vartika.cache.core.SegmentedCache;
import com.vartika.cache.decorator.LoggingCacheDecorator;
import com.vartika.cache.decorator.MetricsCacheDecorator;
import com.vartika.cache.eviction.LRUEvictionPolicy;

public class Main {
	public static void main(String[] args) throws InterruptedException {
		int totalCapacity = 6;
		int segments = 3;
		long ttlMillis = 5000;
		// Step 1: LRU Policy
		LRUEvictionPolicy<Integer> lruPolicy = new LRUEvictionPolicy<>();
		// Step 2: Segmented Cache (core)
		Cache<Integer, String> segmentedCache =
				new SegmentedCache<>(
						totalCapacity,
						ttlMillis,
						segments,
						lruPolicy
				);
		// Step 3: Metrics Decorator
		MetricsCacheDecorator<Integer, String> metricsCache =
				new MetricsCacheDecorator<>(segmentedCache);
		// Step 4: Logging Decorator (outermost)
		Cache<Integer, String> cache =
				new LoggingCacheDecorator<>(metricsCache);
		cache.put(1, "One");
		cache.put(2, "Two");
		cache.put(3, "Three");
		cache.get(1);  // Hit
		cache.get(4);  // Miss
		cache.put(4, "Four"); // LRU eviction may happen
		System.out.println("Current Size: " + cache.size());
		Thread.sleep(6000);
		cache.get(1); // Might be expired
		System.out.println("Hit Count: " + metricsCache.getHitCount());
		System.out.println("Miss Count: " + metricsCache.getMissCount());
		System.out.println("Put Count: " + metricsCache.getPutCount());
	}
}