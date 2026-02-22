package com.vartika.cache.eviction;

import java.util.HashMap;
import java.util.Map;

public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {
	private final Map<K, DoublyLinkedListNode<K>> nodeMap = new HashMap<>();
	private DoublyLinkedListNode<K> head;
	private DoublyLinkedListNode<K> tail;
	
	@Override
	public void onPut(K key) {
		if (nodeMap.containsKey(key)) {
			moveToHead(nodeMap.get(key));
			printState();
			return;
		}
		DoublyLinkedListNode newNode = new DoublyLinkedListNode<>(key);
		nodeMap.put(key, newNode);
		addToHead(newNode);
		printState();
	}
	
	@Override
	public void onGet(K key) {
		DoublyLinkedListNode<K> node = nodeMap.get(key);
		if (node != null) {
			moveToHead(node);
		}
		printState();
	}
	
	@Override
	public K evict() {
		if (tail == null) {
			return null;
		}
		K key = tail.key;
		removeNode(tail);
		nodeMap.remove(key);
		printState();
		return key;
	}
	
	private void moveToHead(DoublyLinkedListNode<K> node) {
		// whereEver this key exist, just remove that and move to head
		removeNode(node);
		addToHead(node);
	}
	
	private void addToHead(DoublyLinkedListNode<K> node) {
		node.prev = null;
		node.next = head;
		if (head != null) {
			head.prev = node;
		}
		head = node;
		if (tail == null) {
			tail = head;
		}
	}
	
	private void removeNode(DoublyLinkedListNode<K> node) {
		if (node.prev != null) {
			node.prev.next = node.next;
		} else {
			head = node.next;
		}
		if (node.next != null) {
			node.next.prev = node.prev;
		} else {
			tail = node.prev;
		}
	}
	
	private void printState() {
		DoublyLinkedListNode<K> temp = head;
		while (temp != null) {
			System.out.print(temp.key + " ");
			temp = temp.next;
		}
		System.out.println();
	}
}
