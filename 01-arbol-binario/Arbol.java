class Arbol {
    Nodo raiz;
    public Arbol(){
        this.raiz=null;
    }

  public boolean vacio() {
        return this.raiz == null;
    }

    // Método de inserción básico para poder probar la estructura
    public void insertar(String nombre) {
        this.raiz = insertarRecursivo(this.raiz, nombre);
    }

    private Nodo insertarRecursivo(Nodo actual, String nombre) {
        if (actual == null) {
            return new Nodo(nombre);
        }
        // En un BST: menores a la izquierda, mayores a la derecha
        if (nombre.compareTo(actual.nombre) < 0) {
            actual.izq=insertarRecursivo(actual.izq, nombre);
        } else if (nombre.compareTo(actual.nombre)>0) {
            actual.der=insertarRecursivo(actual.der, nombre);
        }
        return actual;
    }

    public Nodo buscarNodo(String nombre) {
        return buscarRecursivo(this.raiz, nombre);
    }

    private Nodo buscarRecursivo(Nodo actual, String nombre) {
        if (actual == null) {
            return null;
        }

        if (actual.nombre.equals(nombre)) {
            return actual;
        }

        if (nombre.compareTo(actual.nombre) < 0) {
            return buscarRecursivo(actual.izq, nombre);
        }

        return buscarRecursivo(actual.der, nombre);
    }
}