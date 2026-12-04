package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    @Test
    void refTypeDefaultValueAndNestedEquals() {
        RefType refInt = new RefType(new IntType());
        assertEquals(new RefValue(0, new IntType()), refInt.defaultValue());

        RefType refRefInt1 = new RefType(new RefType(new IntType()));
        RefType refRefInt2 = new RefType(new RefType(new IntType()));
        assertEquals(refRefInt1, refRefInt2);
        assertNotEquals(refInt, refRefInt1);
    }

    @Test
    void heapAllocateReturnsSequentialAddressesAndMissingAddressThrows() throws ADTException {
        IHeap heap = new MyHeap();
        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));

        assertEquals(new IntValue(20), heap.get(2));
        heap.update(2, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(2));

        assertThrows(ADTException.class, () -> heap.get(99));
        assertThrows(ADTException.class, () -> heap.update(99, new IntValue(1)));
    }
}