package com.finance.util;

import java.util.Objects;

public class SequentialIdGenerator implements IdGenerator {
    /*
    Why is counter an instance variable rather than a local variable?
    If you declared it inside generateId():
    Every invocation would initialise it to zero, meaning you'd always get ACC-001.
    By declaring it at class level, the object retains its state between method calls.
    */
    private final String prefix; 
    private int counter = 0;


    // Give the generator its prefix through its constructor and retain it in an instance field.
    // Now the generator owns both the prefix and the counter.
    public SequentialIdGenerator(String prefix){
        Objects.requireNonNull(prefix, "Prefix cannot be null");
        this.prefix = prefix;
    }



    @Override
    public String generateId() {
        counter++;
        return String.format("%s-%03d", prefix, counter);
    }
}