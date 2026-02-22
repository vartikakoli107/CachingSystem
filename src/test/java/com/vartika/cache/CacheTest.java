package com.vartika.cache;

import com.vartika.cache.core.Cache;
import com.vartika.cache.core.SegmentedCache;
import com.vartika.cache.eviction.LRUEvictionPolicy;
import com.vartika.cache.decorator.LoggingCacheDecorator;
import com.vartika.cache.decorator.MetricsCacheDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CacheTest {
	
	Cache<String, String> cache;
	
	@BeforeEach
	void setup() {
		// Segmented cache with 3 segments, total capacity 6, TTL 5 seconds
		Cache<String, String> segmentedCache =
				new SegmentedCache<>(6, 5000, 3, new LRUEvictionPolicy<>());
		
		// Wrap with metrics and logging decorators
		cache = new LoggingCacheDecorator<>(new MetricsCacheDecorator<>(segmentedCache));
	}
	
	@Test
	void testPutAndGet() {
		cache.put("A", "Apple");
		cache.put("B", "Banana");
		
		assertEquals("Apple", cache.get("A"));
		assertEquals("Banana", cache.get("B"));
		assertNull(cache.get("C"));
	}
	
	@Test
	void testRemove() {
		cache.put("A", "Apple");
		cache.remove("A");
		assertNull(cache.get("A"));
	}
	
	@Test
	void testLRUEviction() {
		// Fill cache
		cache.put("A", "Apple");
		cache.put("B", "Banana");
		cache.put("C", "Cherry");
		cache.put("D", "Dates");
		cache.put("E", "Elderberry");
		cache.put("F", "Fig");
		
		// Access some keys to make them recently used
		cache.get("B");
		cache.get("D");
		
		// Add new key to trigger eviction
		cache.put("G", "Grapes");
		
		// The least recently used keys (A, C, E, F) may get evicted
		// depending on segment distribution; at least one old key must be gone
		int nullCount = 0;
		if (cache.get("A") == null) nullCount++;
		if (cache.get("C") == null) nullCount++;
		if (cache.get("E") == null) nullCount++;
		if (cache.get("F") == null) nullCount++;
		
		assertTrue(nullCount >= 1, "At least one LRU key should be evicted");
	}
	
	@Test
	void testTTLExpiration() throws InterruptedException {
		cache.put("X", "Xylophone");
		Thread.sleep(6000); // TTL is 5000ms
		
		assertNull(cache.get("X"), "Entry should expire after TTL");
	}
	
	@Test
	void testSizeAndClear() {
		cache.put("A", "Apple");
		cache.put("B", "Banana");
		
		assertEquals(2, cache.size());
		
		cache.clear();
		assertEquals(0, cache.size());
		assertNull(cache.get("A"));
	}
	
	@Test
	void testMetricsDecorator() {
		MetricsCacheDecorator<String, String> metricsCache =
				new MetricsCacheDecorator<>(cache);
		
		metricsCache.put("M1", "Mango");
		metricsCache.put("M2", "Melon");
		
		metricsCache.get("M1");
		metricsCache.get("M3"); // miss
		
		assertEquals(2, metricsCache.getPutCount());
		assertEquals(1, metricsCache.getHitCount());
		assertEquals(1, metricsCache.getMissCount());
	}
}