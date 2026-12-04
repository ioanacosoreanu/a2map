package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    @TempDir
    Path tempDir;

    private PrgState run(IStmt program, Path logPath) throws MyException {
        PrgState state = PrgState.of(program);
        Controller ctrl = new Controller(new Repository(state, logPath.toString()), false);
        ctrl.allStep();
        return state;
    }

    @Test
    void example1PrintsTwoAndWritesLog() throws Exception {
        Path logFile = tempDir.resolve("log1.txt");
        PrgState state = run(Examples.EX1, logFile);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
        assertTrue(Files.exists(logFile) && Files.size(logFile) > 0);
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2, tempDir.resolve("log2.txt"));
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3, tempDir.resolve("log3.txt"));
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example4FileOperationsPrint15And50() throws Exception {
        Path inputFile = tempDir.resolve("test.in");
        Files.write(inputFile, List.of("15", "50"));

        IStmt ex4 = new CompStmt(new VarDeclStmt("varf", new StringType()),
                new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue(inputFile.toString()))),
                        new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))))))))));

        PrgState state = run(ex4, tempDir.resolve("log4.txt"));
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
    }

    @Test
    void example6HeapAllocation() throws Exception {
        PrgState state = run(Examples.EX6, tempDir.resolve("log6.txt"));

        assertEquals(new RefValue(1, new IntType()), state.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getOut().get(1));
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
    }

    @Test
    void example7ReadHeap() throws Exception {
        PrgState state = run(Examples.EX7, tempDir.resolve("log7.txt"));

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(25), state.getOut().get(1));
    }

    @Test
    void example8WriteHeap() throws Exception {
        PrgState state = run(Examples.EX8, tempDir.resolve("log8.txt"));

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(35), state.getOut().get(1));
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void example9SafeGarbageCollectorPrintsTwenty() throws Exception {
        PrgState state = run(Examples.EX9, tempDir.resolve("log9.txt"));

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(20), state.getOut().get(0));
    }

    @Test
    void example10WhileLoopPrintsFourDownToZero() throws Exception {
        PrgState state = run(Examples.EX10, tempDir.resolve("log10.txt"));

        assertEquals(5, state.getOut().size());
        assertEquals(new IntValue(4), state.getOut().get(0));
        assertEquals(new IntValue(3), state.getOut().get(1));
        assertEquals(new IntValue(2), state.getOut().get(2));
        assertEquals(new IntValue(1), state.getOut().get(3));
        assertEquals(new IntValue(0), state.getOut().get(4));
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState state = PrgState.of(new NopStmt());
        try {
            state.getExeStack().pop();
        } catch (MyException ignored) {}

        Controller ctrl = new Controller(new Repository(state, tempDir.resolve("empty.txt").toString()), false);
        assertThrows(StatementException.class, () -> ctrl.oneStep(state));
    }
}