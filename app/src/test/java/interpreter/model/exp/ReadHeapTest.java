package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {
    private IDictionary<String, IValue> symTable;
    private IHeap heap;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();
    }

    @Test
    void readsValueFromValidAddress() throws MyException {
        int addr = heap.allocate(new IntValue(42));
        symTable.put("v", new RefValue(addr, new IntType()));

        IExp rh = new ReadHeapExp(new VarExp("v"));
        assertEquals(new IntValue(42), rh.eval(symTable, heap));
    }

    @Test
    void nonReferenceExpressionThrows() {
        IExp rh = new ReadHeapExp(new ValueExp(new IntValue(5)));
        assertThrows(ExpressionException.class, () -> rh.eval(symTable, heap));
    }

    @Test
    void addressNotInHeapThrows() {
        symTable.put("v", new RefValue(10, new IntType()));
        IExp rh = new ReadHeapExp(new VarExp("v"));
        assertThrows(ExpressionException.class, () -> rh.eval(symTable, heap));
    }
}