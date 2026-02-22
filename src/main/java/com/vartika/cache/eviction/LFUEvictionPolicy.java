package com.vartika.cache.eviction;

import java.util.HashMap;
import java.util.Map;

public class LFUEvictionPolicy<K> implements EvictionPolicy<K> {
	private final Map<K, Integer> frequencyMap = new HashMap<>();
	
	@Override
	public void onPut(K key) {
		frequencyMap.put(key, 1);
	}
	
	@Override
	public void onGet(K key) {
		frequencyMap.put(key, frequencyMap.getOrDefault(key, 0) + 1);
	}
	
	@Override
	public K evict() {
		K leastFrequentKey = null;
		int minFreq = Integer.MAX_VALUE;
		for (Map.Entry<K, Integer> entry : frequencyMap.entrySet()) {
			if (entry.getValue() < minFreq) {
				minFreq = entry.getValue();
				leastFrequentKey = entry.getKey();
			}
		}
		if (leastFrequentKey != null) {
			frequencyMap.remove(leastFrequentKey);
		}
		return leastFrequentKey;
	}
}