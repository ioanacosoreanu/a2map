package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class Repository implements IRepository {
    private final List<PrgState> prgList = new ArrayList<>();
    private final String logFilePath;

    public Repository(PrgState initialPrg, String logFilePath) {
        this.prgList.add(initialPrg);
        this.logFilePath = logFilePath;
    }

    @Override
    public PrgState getCrtPrg() {
        return prgList.getFirst(); // sau prgList.get(0)
    }

    @Override
    public void addPrg(PrgState prg) {
        prgList.add(prg);
    }

    @Override
    public void logPrgStateExec() throws MyException {
        logPrgStateExec(getCrtPrg());
    }

    @Override
    public void logPrgStateExec(PrgState prgState) throws MyException {
        try (PrintWriter logFile = new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)))) {
            logFile.println("ExeStack:");
            logFile.println(prgState.getExeStack());

            logFile.println("SymTable:");
            prgState.getSymTable().toMap()
                    .forEach((key, val) -> logFile.println(key + " --> " + val));

            logFile.println("Out:");
            for (int i = 0; i < prgState.getOut().size(); i++) {
                logFile.println(prgState.getOut().get(i));
            }

            logFile.println("FileTable:");
            prgState.getFileTable().toMap().keySet()
                    .forEach(logFile::println);

            // Nou în A4: secțiunea Heap sortată crescător după adresă cu TreeMap
            logFile.println("Heap:");
            new TreeMap<>(prgState.getHeap().getContent())
                    .forEach((addr, val) -> logFile.println(addr + " --> " + val));


        } catch (IOException e) {
            throw new MyException("Could not write to log file: " + e.getMessage());
        }
    }
}