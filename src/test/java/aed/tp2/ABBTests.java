package aed.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ABBTests {
    private ABB<String> am;

    @BeforeEach
    void setUp() {
        am = new ABB<String>();
    }

    @Test 
    void nuevoABB(){
        assertNotNull(am);
        assertEquals(0, am.cardinal());
    }

    @Test
    void insertar_obtener_izquierda_a_derecha(){
        am.insertar(10 ,"prueba1");
        am.insertar(20 ,"prueba2");
        am.insertar(30 ,"prueba3");
        assertEquals(3, am.cardinal());
        assertTrue(am.pertenece(20));
        assertEquals("prueba1", am.obtener(10));
        assertEquals("prueba2", am.obtener(20));
        assertEquals("prueba3", am.obtener(30));
        assertFalse(am.pertenece(40));
    }

    @Test 
    void inssertar_izquierdaYderecha_eliminar_izquierdaYderecha(){
        am.insertar(20 ,"prueba2");
        am.insertar(10 ,"prueba1");
        am.insertar(30 ,"prueba3");
        assertEquals(3, am.cardinal());
        am.eliminar(10);
        assertEquals(2, am.cardinal());
        assertFalse(am.pertenece(10));
        am.eliminar(30);
        assertFalse(am.pertenece(30));
        assertEquals(1, am.cardinal());
        am.eliminar(20);
        assertEquals(0, am.cardinal());
    }

    @Test 
    void sobreescribir_claves(){
        am.insertar(10,"prueba1");
        assertEquals("prueba1", am.obtener(10));
        am.insertar(10, "prueba2");
        assertEquals(1, am.cardinal());
        assertEquals("prueba2", am.obtener(10));
    }

    @Test
    void minimo_maximo(){
        am.insertar(1000 ,"prueba1");
        am.insertar(267,"prueba2");
        am.insertar(3069,"prueba3");
        assertEquals(3, am.cardinal());
        assertEquals("prueba3", am.maximo());
        assertEquals("prueba2", am.minimo());
        am.eliminar(1000);
        assertEquals("prueba3", am.maximo());
        assertEquals("prueba2", am.minimo());
    }

    @Test
    void iterador(){
        am.insertar(10 ,"prueba1");
        am.insertar(20 ,"prueba2");
        am.insertar(30 ,"prueba3");
        ABB.ABB_Iterador it = am.iterador();
        assertTrue(it.haySiguiente());
        assertEquals("prueba1", it.siguiente());
        assertEquals("prueba2", it.siguiente());
        assertEquals("prueba3", it.siguiente());
        assertFalse(it.haySiguiente());
    }
}

