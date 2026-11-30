package aed.tp2;

import java.util.ArrayList;
public class AirMiles implements SistemaAirMiles {
    private infoUsuario masAcumulador;
    private infoUsuario masCanjeador;
    private ABB<Handle<infoUsuario>> usuarios;
    private MaxHeap<infoUsuario> heapDisponibles;
    private Trie<promo> promos;
    
    public AirMiles() {
            usuarios = new ABB<Handle<infoUsuario>>(); //ABB de handles
            promos = new Trie<promo>();  //Trie para las promos       
            heapDisponibles = new MaxHeap<infoUsuario>((u1, u2) -> u1.compareTo(u2)); //El heap se ordena con el compareTo de infoUsuario (millas disponibles, desempata por id)
            masCanjeador = null; 
            masAcumulador = null;
            promos.nuevaClave("NoPromo", new promo("noPromo", 1.0, 0)); //Creo la noPromo
        }

    private Handle<infoUsuario> buscarHandle(int id){ //Recupero el handle del usuario buscándolo en el ABB por su id 
        return usuarios.obtener(id);
    } 

    public void registrarUsuario(int id) {
        infoUsuario nuevo = new infoUsuario(id, 0); 
        Handle<infoUsuario> h = heapDisponibles.encolar(nuevo); //Creo el handle del nuevo usuario y lo guardo en el heap
        usuarios.insertar(id, h); //Guardo el handle en el ABB
        if(masAcumulador == null){ //Si es el primer usuario, es automáticamente el mas acumulador y canjeador
            masAcumulador = nuevo;
            masCanjeador = nuevo;
        }
    }

    public void registrarUsuarioConReferidor(int id, int ref) {        
        infoUsuario nuevo = new infoUsuario(id, 500); 
        Handle<infoUsuario> h = heapDisponibles.encolar(nuevo); 
        usuarios.insertar(id,h);
        Handle<infoUsuario> hRef = buscarHandle(ref); 
        infoUsuario uRef = hRef.valor(); //Accedo al usuario del handle
        uRef.disponibles += 500; 
        uRef.totales += 500; 
        hRef.modificar(uRef); //Actualizo la posición del referidor en el heap teniendo en cuenta sus nuevas millas
        if (uRef.totales > masAcumulador.totales){ 
            masAcumulador = uRef;
        }
    }

    public void acumularMillas(int id, double distancia, String nombrePromo) {
        Handle<infoUsuario> h = buscarHandle(id); 
        infoUsuario u = h.valor();
        promo p = promos.obtener(nombrePromo); //Busco la promo de nombrePromo
        if (p == null){
            p = promos.obtener("NoPromo"); 
        }
        double millasGanadas = distancia * p.factor * u.factorCategoria(); 
        if ( p.tieneTope && p.tope < millasGanadas) { // si no hay suficiente tope, se ignora
            millasGanadas=distancia*u.factorCategoria();}

        else if (p.tieneTope){ 
                p.tope-=millasGanadas;
                if (p.tope ==0){
                promos.borrar(p.nombre); //Si se agotó el tope, borro la promo
            }
        }
        u.disponibles += millasGanadas; 
        u.totales += millasGanadas;
        h.modificar(u); //Actualizo la posición del usuario en el heap según sus nuevas millas disponibles
        if (u.totales > masAcumulador.totales){
            masAcumulador = u;
        }
    }

    public void canjearMillas(int id, double cantidad) {
        Handle<infoUsuario> h = buscarHandle(id); 
        infoUsuario u = h.valor(); 
        u.disponibles -= cantidad; 
        u.gastadas += cantidad; 
        h.modificar(u); 
        if (u.gastadas > masCanjeador.gastadas){ 
            masCanjeador = u;
        }
    }

    public void transferirMillas(int origen, int destino, double cantidad) {
        Handle<infoUsuario> hOrigen = buscarHandle(origen); 
        Handle<infoUsuario> hDestino = buscarHandle(destino);
        infoUsuario uOrigen = hOrigen.valor(); 
        infoUsuario uDestino = hDestino.valor();
        uOrigen.disponibles -= cantidad; //Origen pierde cantidad de disponibles y la gana de gastadas
        uOrigen.gastadas += cantidad;
        uDestino.disponibles += cantidad; //Destino gana cantidad de disponibles
        hOrigen.modificar(uOrigen); //Actualizo la posición de ambos en el heap
        hDestino.modificar(uDestino);
        if(uOrigen.gastadas > masCanjeador.gastadas){ 
            masCanjeador = uOrigen;
        }
        if (uOrigen.socio == null){ //Actualizo el estado de exclusividad de destino y origen, en caso de que no tuvieran socio o tuvieran un socio diferente
            uOrigen.socio = uDestino;
        } else if (uOrigen.socio != uDestino){
            uOrigen.esExclusivo = false;
        }
        if (uDestino.socio == null){
            uDestino.socio = uOrigen;
        } else if (uDestino.socio != uOrigen){
            uDestino.esExclusivo = false;
        }
    }

    public double consultarSaldo(int id) {
        return buscarHandle(id).valor().disponibles; //Busco el handle del id y devuelvo sus disponibles
    }

    public String consultarCategoria(int id) {
       return buscarHandle(id).valor().categoria(); 
    }

    public int[] rankingMillas(int n) {
        int k = n; //Guardo a priori n como cantidad de usuarios a devolver
        if (k > heapDisponibles.cardinal()){ 
            k = heapDisponibles.cardinal(); //Si me piden más usuarios de los que tengo, devuelvo todos
        }
        int[] res = new int[k]; 
        ArrayList<Handle<infoUsuario>> sacados = new ArrayList<Handle<infoUsuario>>(); //Creo una estructura que me permita guardar los usuarios que voy a desencolar del heap para poder volverlos a meter luego
        for(int i = 0; i <= k - 1; i++){ //Guardo todos los usuarios que necesito en mis 2 estructuras auxiliares
            Handle<infoUsuario> h = heapDisponibles.desencolar();
            res[i] = h.valor().id;
            sacados.add(h);
        }
        for(int i = 0; i <= k - 1; i++){ //Vuevlo a meter en el heap a todos los usuarios que saqué
            heapDisponibles.reEncolar(sacados.get(i));
        }
        return res;
    }

    public void iniciarPromocion(String nombre, double factor) {
        promos.nuevaClave(nombre, new promo(nombre, factor, 0)); 
    }

    public void iniciarPromocionConTope(String nombre, double factor, double tope) {
        promos.nuevaClave(nombre, new promo(nombre, factor, tope)); //Defino la nueva promo, al tener tope automáticamente se asigna True a tieneTope
    }

    public void finalizarPromocion(String nombre) {
        promos.borrar(nombre); 
    }

    public int elMasAcumulador() {
        return masAcumulador.id; 
    }

    public int elMasCanjeador() {
        return masCanjeador.id; 
    }

    public int[][] paresTransferidoresExclusivos() {
        ArrayList<int[]> listaPares = new ArrayList<int[]>(); 
        ABB<Handle<infoUsuario>>.ABB_Iterador it = usuarios.iterador(); //Solicito el iterador de usuarios para recorrerlo por completo
        while(it.haySiguiente()){
            infoUsuario u = it.siguiente().valor(); //Guardo el usuario del handle actual del iterador
            if (u.socio != null && (u.esExclusivo && u.socio.esExclusivo) && u.socio.socio == u && u.id < u.socio.id){ //reviso que sean exclusivos, y que no esten ya en la lista.
                listaPares.add(new int[]{u.id, u.socio.id});
            }
        }
        int[][] res = new int[listaPares.size()][2];
        for (int i = 0; i < listaPares.size(); i++){ //Agrego todos los pares a la matriz res para devolverla
            res[i] = listaPares.get(i);
        }
        return res;
    }
}
