package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RelationalExpTest {
    private IDictionary<String, IValue> symTable;
    private IHeap heap;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();
    }

    private static IExp num(int n) { return new ValueExp(new IntValue(n)); }
    private static IExp bool(boolean b) { return new ValueExp(new BoolValue(b)); }

    @Test
    void relationalOperatorsEvaluateCorrectly() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(Relop.LT, num(2), num(5)).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelationalExp(Relop.LE, num(5), num(5)).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelationalExp(Relop.EQ, num(3), num(3)).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelationalExp(Relop.NE, num(1), num(2)).eval(symTable, heap));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.GT, num(1), num(5)).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelationalExp(Relop.GE, num(5), num(2)).eval(symTable, heap));
    }

    @Test
    void nonIntegerOperandThrows() {
        IExp firstInvalid = new RelationalExp(Relop.LT, bool(true), num(5));
        IExp secondInvalid = new RelationalExp(Relop.EQ, num(5), bool(false));

        assertThrows(MyException.class, () -> firstInvalid.eval(symTable, heap));
        assertThrows(MyException.class, () -> secondInvalid.eval(symTable, heap));
    }
}