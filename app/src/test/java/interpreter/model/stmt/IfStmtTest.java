package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IfStmtTest {
    private PrgState state;
    private IStmt thenStmt;
    private IStmt elseStmt;

    @BeforeEach
    void setUp() throws MyException {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new NopStmt());
        state.getExeStack().pop();
        thenStmt = new PrintStmt(new ValueExp(new IntValue(1)));
        elseStmt = new PrintStmt(new ValueExp(new IntValue(2)));
    }

    @Test
    void trueConditionPushesThenBranch() throws MyException {
        new IfStmt(new ValueExp(new BoolValue(true)), thenStmt, elseStmt).execute(state);
        assertEquals(thenStmt, state.getExeStack().pop());
    }

    @Test
    void falseConditionPushesElseBranch() throws MyException {
        new IfStmt(new ValueExp(new BoolValue(false)), thenStmt, elseStmt).execute(state);
        assertEquals(elseStmt, state.getExeStack().pop());
    }

    @Test
    void nonBooleanConditionThrows() {
        IStmt invalidIf = new IfStmt(new ValueExp(new IntValue(5)), thenStmt, elseStmt);
        assertThrows(StatementException.class, () -> invalidIf.execute(state));
    }
}