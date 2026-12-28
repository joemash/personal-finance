package com.finance.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class SequentialIdGeneratorTest {
   
    @Test
    void testIdGeneratesWhenCalled(){
        SequentialIdGenerator idGenerator = new SequentialIdGenerator("ACC");
        assertEquals("ACC-001", idGenerator.generateId());
        assertEquals("ACC-002", idGenerator.generateId());
    }
}
