package org.payroc.Service;

import java.util.concurrent.atomic.AtomicLong;

public class IDManager {
    private static volatile IDManager instance;
    private AtomicLong id;

    private IDManager(Long startingValue) {
        this.id = new AtomicLong(startingValue);
    }
    public Long getId() {
        return id.getAndIncrement();
    }
    public static IDManager getInstance(Long startingValue) {
        if (instance == null) {
            synchronized (IDManager.class) {
                if (instance == null) {
                    instance = new IDManager(startingValue);
                }
            }
        }
        return instance;
    }
}
