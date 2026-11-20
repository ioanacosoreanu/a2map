package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VarDeclStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new NopStmt());
    }

    @Test
    void declaresIntBoolAndStringWithDefaultValues() throws MyException {
        new VarDeclStmt("a", new IntType()).execute(state);
        new VarDeclStmt("b", new BoolType()).execute(state);
        new VarDeclStmt("s", new StringType()).execute(state);

        assertEquals(new IntValue(0), state.getSymTable().lookup("a"));
        assertEquals(new BoolValue(false), state.getSymTable().lookup("b"));
        assertEquals(new StringValue(""), state.getSymTable().lookup("s"));
    }

    @Test
    void redeclaringVariableThrows() throws MyException {
        IStmt decl = new VarDeclStmt("a", new IntType());
        decl.execute(state);

        assertThrows(StatementException.class, () -> decl.execute(state));
    }
}