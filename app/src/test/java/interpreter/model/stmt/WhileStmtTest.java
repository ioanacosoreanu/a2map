package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    @TempDir
    Path tempDir;

    private PrgState runLoopWithInitialValue(int startValue, String logName) throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(startValue))),
                        new WhileStmt(
                                new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                new VarExp("v"), new ValueExp(new IntValue(1))))))));

        PrgState state = PrgState.of(program);
        Controller ctrl = new Controller(new Repository(state, tempDir.resolve(logName).toString()), false);
        ctrl.allStep();
        return state;
    }

    @Test
    void whileRunsZeroOneAndMultipleTimes() throws MyException {
        // 0 ori (v = 0)
        PrgState zeroRuns = runLoopWithInitialValue(0, "w0.txt");
        assertEquals(0, zeroRuns.getOut().size());

        // 1 dată (v = 1)
        PrgState oneRun = runLoopWithInitialValue(1, "w1.txt");
        assertEquals(1, oneRun.getOut().size());
        assertEquals(new IntValue(1), oneRun.getOut().get(0));

        // de mai multe ori (v = 3)
        PrgState multiRuns = runLoopWithInitialValue(3, "w3.txt");
        assertEquals(3, multiRuns.getOut().size());
        assertEquals(new IntValue(3), multiRuns.getOut().get(0));
        assertEquals(new IntValue(2), multiRuns.getOut().get(1));
        assertEquals(new IntValue(1), multiRuns.getOut().get(2));
    }

    @Test
    void whileWithNonBooleanConditionThrows() {
        PrgState state = PrgState.of(new NopStmt());
        IStmt invalidLoop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> invalidLoop.execute(state));
    }
}