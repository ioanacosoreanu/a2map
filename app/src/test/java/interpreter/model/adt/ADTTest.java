package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ADTTest {

    @Test
    void testStackLifoAndThrowsOnEmpty() throws ADTException {
        IStack<Integer> stack = new MyStack<>();
        assertTrue(stack.isEmpty());

        stack.push(10);
        stack.push(20);

        // Verificam ordinea LIFO (20 a intrat ultimul, iese primul)
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertTrue(stack.isEmpty());

        // Verificam ca arunca exceptie pe stiva goala
        assertThrows(ADTException.class, stack::pop);
    }

    @Test
    void testDictionaryOperationsAndThrowsOnMissingKey() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();
        dict.put("a", 1);

        assertTrue(dict.isDefined("a"));
        assertEquals(1, dict.lookup("a"));

        // Testam si metoda update ceruta in barem
        dict.update("a", 99);
        assertEquals(99, dict.lookup("a"));

        // Verificam exceptia pe cheie inexistenta
        assertThrows(ADTException.class, () -> dict.lookup("b"));
    }

    @Test
    void testListOperations() throws ADTException {
        IList<String> list = new MyList<>();
        assertEquals(0, list.size());

        list.add("primul");
        list.add("al doilea");

        assertEquals(2, list.size());
        assertEquals("primul", list.get(0));
        assertEquals("al doilea", list.get(1));
    }
}