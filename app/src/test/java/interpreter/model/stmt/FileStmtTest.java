package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileStmtTest {
    private PrgState state;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new NopStmt());
    }

    @Test
    void openReadAndCloseFileSuccessfully() throws Exception {
        Path testFile = tempDir.resolve("test_junit.in");
        Files.write(testFile, List.of("15", "50"));

        new VarDeclStmt("varf", new StringType()).execute(state);
        new AssignStmt("varf", new ValueExp(new StringValue(testFile.toString()))).execute(state);
        new VarDeclStmt("varc", new IntType()).execute(state);

        // 1. Open
        new OpenRFileStmt(new VarExp("varf")).execute(state);
        assertTrue(state.getFileTable().isDefined(new StringValue(testFile.toString())));

        // 2. Read prima linie -> 15
        new ReadFileStmt(new VarExp("varf"), "varc").execute(state);
        assertEquals(new IntValue(15), state.getSymTable().lookup("varc"));

        // 3. Read a doua linie -> 50
        new ReadFileStmt(new VarExp("varf"), "varc").execute(state);
        assertEquals(new IntValue(50), state.getSymTable().lookup("varc"));

        // 4. Read la finalul fișierului (EOF) -> 0
        new ReadFileStmt(new VarExp("varf"), "varc").execute(state);
        assertEquals(new IntValue(0), state.getSymTable().lookup("varc"));

        // 5. Close
        new CloseRFileStmt(new VarExp("varf")).execute(state);
        assertFalse(state.getFileTable().isDefined(new StringValue(testFile.toString())));
    }

    @Test
    void fileErrorsThrowExceptions() throws Exception {
        Path testFile = tempDir.resolve("dup.in");
        Files.write(testFile, List.of("10"));

        new VarDeclStmt("varf", new StringType()).execute(state);
        new AssignStmt("varf", new ValueExp(new StringValue(testFile.toString()))).execute(state);
        new VarDeclStmt("varc", new IntType()).execute(state);

        // Read înainte de Open -> eroare
        assertThrows(MyException.class, () -> new ReadFileStmt(new VarExp("varf"), "varc").execute(state));

        // Open de două ori același fișier -> eroare
        new OpenRFileStmt(new VarExp("varf")).execute(state);
        assertThrows(MyException.class, () -> new OpenRFileStmt(new VarExp("varf")).execute(state));

        // Close de două ori -> eroare
        new CloseRFileStmt(new VarExp("varf")).execute(state);
        assertThrows(MyException.class, () -> new CloseRFileStmt(new VarExp("varf")).execute(state));

        // Open pe un fișier inexistent -> eroare
        assertThrows(MyException.class, () -> new OpenRFileStmt(new ValueExp(new StringValue("nu_exista.in"))).execute(state));
    }
}