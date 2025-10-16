package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 通用 key-value VO
 *
 * @param <K> the type parameter
 * @param <V> the type parameter
 * @author jinxin25
 * @date 2019 -01-07 09:44
 */
public class KeyValue<K, V> {

    /**
     * key
     */
    private K key;

    /**
     * value
     */
    private V value;

    /**
     * Gets key.
     *
     * @return the key
     */
    public K getKey() {
        return key;
    }

    /**
     * Sets key.
     *
     * @param key the key
     */
    public void setKey(K key) {
        this.key = key;
    }

    /**
     * Gets value.
     *
     * @return the value
     */
    public V getValue() {
        return value;
    }

    /**
     * Sets value.
     *
     * @param value the value
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Instantiates a new Key value.
     */
    public KeyValue() {
    }

    /**
     * Instantiates a new Key value.
     *
     * @param key   the key
     * @param value the value
     */
    public KeyValue(K key, V value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String toString() {
        return "KeyValue{" +
                "key=" + key +
                ", value=" + value +
                '}';
    }
}
