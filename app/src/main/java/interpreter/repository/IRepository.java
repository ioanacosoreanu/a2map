package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

public interface IRepository {
    PrgState getCrtPrg();
    void addPrg(PrgState prg);
    void logPrgStateExec() throws MyException;
    void logPrgStateExec(PrgState prgState) throws MyException;
}