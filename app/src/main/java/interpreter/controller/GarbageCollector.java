package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class GarbageCollector {
    private GarbageCollector() {}


    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues) {
        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }

    /** UNSAFE: păstrează doar adresele referite direct din SymTable. */
    public static Map<Integer, IValue> unsafeGarbageCollector(Set<Integer> symTableAddr,
                                                              Map<Integer, IValue> heap) {
        return heap.entrySet().stream()
                .filter(e -> symTableAddr.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /** Calculează toate adresele accesibile (direct din SymTable sau tranzitiv prin Heap). */
    public static Set<Integer> reachableAddresses(Set<Integer> roots, Map<Integer, IValue> heap) {
        Set<Integer> reachable = new HashSet<>(roots);
        reachable.remove(0);

        //  Repetam cautarea cat timp  descoperim cel putin o adresa noua
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<Integer> newlyFound = new HashSet<>();
            for (Integer addr : reachable) {
                // Luam val stocata în Heap la acea adresa
                IValue val = heap.get(addr);
                if (val instanceof RefValue ref && ref.address() != 0 && !reachable.contains(ref.address())) {
                    newlyFound.add(ref.address());
                }
            } //  Daca am gasit cel putin o adresa nouă în aceasta runda:
            if (!newlyFound.isEmpty()) {
                reachable.addAll(newlyFound); // o adaugam în multimea finala
                changed = true;
            }
        }
        return reachable;
    }
/**
 * Varianta SAFE Garbage Collector:
 * păstrează în Heap doar intrările a căror adresă se află în mulțimea 'reachable'.
 */
    public static Map<Integer, IValue> safeGarbageCollector(Set<Integer> symTableAddr,
                                                            Map<Integer, IValue> heap) {
        Set<Integer> reachable = reachableAddresses(symTableAddr, heap);
        return heap.entrySet().stream()
                .filter(e -> reachable.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}