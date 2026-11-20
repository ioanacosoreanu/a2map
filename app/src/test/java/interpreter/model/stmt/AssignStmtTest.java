package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssignStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new NopStmt());
    }

    @Test
    void assignsValueToDeclaredVariable() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        new AssignStmt("x", new ValueExp(new IntValue(42))).execute(state);

        assertEquals(new IntValue(42), state.getSymTable().lookup("x"));
    }

    @Test
    void undeclaredVariableThrows() {
        IStmt assign = new AssignStmt("x", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> assign.execute(state));
    }

    @Test
    void typeMismatchThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        IStmt wrongAssign = new AssignStmt("x", new ValueExp(new BoolValue(true)));

        assertThrows(StatementException.class, () -> wrongAssign.execute(state));
    }
}