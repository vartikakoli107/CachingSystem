package com.vartika.cache.eviction;

//internal implementation do not make it public
class DoublyLinkedListNode<K> {
	K key;
	DoublyLinkedListNode<K> prev;
	DoublyLinkedListNode<K> next;
	
	DoublyLinkedListNode(K key) {
		this.key = key;
	}
}
