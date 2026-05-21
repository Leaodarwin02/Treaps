import java.util.Random;
// Clase que representa un nodo del Treap
class TreapNode {
    int key;         // La llave (BST)
    int priority;    // La prioridad aleatoria (Max-Heap)
    TreapNode left, right;
    // Constructor: El usuario define la llave y el sistema asigna una prioridad aleatoria
    public TreapNode(int key) {
        this.key = key;
        this.priority = new Random().nextInt(1000); // Prioridad aleatoria entre 0 y 999
        this.left = this.right = null;
    }
}
public class Treap {
    private TreapNode root;
    // --- ROTACIONES ---
    // Rotación a la derecha (se usa para subir el hijo izquierdo)
    private TreapNode rotateRight(TreapNode y) {
        TreapNode x = y.left;
        TreapNode T2 = x.right;
        // Se realiza la rotación
        x.right = y;
        y.left = T2;
        return x; // Retorna la nueva raíz local del subárbol
    }
    // Rotación a la izquierda (se usa para subir el hijo derecho)
    private TreapNode rotateLeft(TreapNode x) {
        TreapNode y = x.right;
        TreapNode T2 = y.left;
        // Se realiza la rotación
        y.left = x;
        x.right = T2;
        return y; // Retorna la nueva raíz local del subárbol
    }
    // --- BÚSQUEDA ---
    // La búsqueda ignora las prioridades y funciona igual que en un BST normal (O(log n))
    public boolean search(int key) {
        return searchRec(root, key);
    }
    private boolean searchRec(TreapNode root, int key) {
        if (root == null) return false;
        if (root.key == key) return true;
        if (key < root.key) {
            return searchRec(root.left, key);
        }
        return searchRec(root.right, key);
    }
    // --- INSERCIÓN ---
    public void insert(int key) {
        root = insertRec(root, key);
    }
    private TreapNode insertRec(TreapNode root, int key) {
        // 1. Caso base: Si la posición está vacía, creamos el nuevo nodo
        if (root == null) {
            return new TreapNode(key);
        }
        // 2. Inserción estándar de BST
        if (key < root.key) {
            root.left = insertRec(root.left, key);
            // Si se rompe la propiedad de Max-Heap, rotamos a la derecha
            if (root.left.priority > root.priority) {
                root = rotateRight(root);
            }
        } else if (key > root.key) {
            root.right = insertRec(root.right, key);
            // Si se rompe la propiedad de Max-Heap, rotamos a la izquierda
            if (root.right.priority > root.priority) {
                root = rotateLeft(root);
            }
        }
        return root;
    }
    // --- ELIMINACIÓN (DELETE) ---
    public void delete(int key) {
        root = deleteRec(root, key);
    }
    private TreapNode deleteRec(TreapNode root, int key) {
        // 1. Caso base: El elemento no existe en el árbol
        if (root == null) {
            return null;
        }
        // 2. Buscar el nodo a eliminar (navegación BST)
        if (key < root.key) {
            root.left = deleteRec(root.left, key);
        } else if (key > root.key) {
            root.right = deleteRec(root.right, key);
        } 
        // 3. ¡Nodo encontrado! Aquí aplicamos la lógica de eliminación del Treap
        else {
            // Caso A: El nodo es una hoja (no tiene hijos)
            if (root.left == null && root.right == null) {
                root = null;
            }
            // Caso B: El nodo tiene un solo hijo
            else if (root.left == null) {
                root = root.right; // Se reemplaza por el hijo derecho
            } else if (root.right == null) {
                root = root.left;  // Se reemplaza por el hijo izquierdo
            }
            // Caso C: El nodo tiene ambos hijos
            else {
                // Comparamos prioridades de los hijos para decidir hacia dónde rotar
                // Queremos mantener arriba la prioridad más alta (Max-Heap)
                if (root.left.priority > root.right.priority) {
                    // Rotamos a la derecha para bajar el nodo actual a la derecha
                    root = rotateRight(root);
                    // Continuamos eliminando el nodo de forma recursiva en el subárbol derecho
                    root.right = deleteRec(root.right, key);
                } else {
                    // Rotamos a la izquierda para bajar el nodo actual a la izquierda
                    root = rotateLeft(root);
                    // Continuamos eliminando el nodo de forma recursiva en el subárbol izquierdo
                    root.left = deleteRec(root.left, key);
                }
            }
        }
        return root;
    }
    // --- MÉTODOS DE IMPRESIÓN ---
    // Recorrido Inorden (Muestra las llaves ordenadas de menor a mayor)
    public void inorder() {
        inorderRec(root);
        System.out.println();
    }
    private void inorderRec(TreapNode root) {
        if (root != null) {
            inorderRec(root.left);
            System.out.print("[K:" + root.key + " P:" + root.priority + "] ");
            inorderRec(root.right);
        }
    }
    // Método para imprimir la estructura del árbol de forma gráfica en la consola
    public void display() {
        printTree(root, "", true);
    }
    private void printTree(TreapNode node, String indent, boolean last) {
        if (node != null) {
            System.out.print(indent);
            if (last) {
                System.out.print("└── ");
                indent += "    ";
            } else {
                System.out.print("├── ");
                indent += "│   ";
            }
            System.out.println("K:" + node.key + " (P:" + node.priority + ")");
            printTree(node.left, indent, false);
            printTree(node.right, indent, true);
        }
    }
    // --- MÉTODO PRINCIPAL DE PRUEBA ---
    public static void main(String[] args) {
        Treap treap = new Treap();
        System.out.println("=== 1. INSERCIÓN DE ELEMENTOS ===");
        // Insertamos datos
        int[] datos = {50, 30, 70, 20, 40, 60, 80};
        System.out.print("Insertando: ");
        for (int d : datos) {
            System.out.print(d + " ");
            treap.insert(d);
        }
        System.out.println("\n\nEstructura actual del Treap (Gráfico):");
        treap.display();
        System.out.println("\nRecorrido Inorden (Las llaves 'K' deben salir ordenadas):");
        treap.inorder();
        System.out.println("\n=== 2. BÚSQUEDA ===");
        System.out.println("¿Existe el 30?: " + treap.search(30));
        System.out.println("¿Existe el 95?: " + treap.search(95));
        System.out.println("\n=== 3. ELIMINACIÓN DE ELEMENTOS ===");
        System.out.println("Eliminando el 50 (probablemente la raíz o nodo con hijos)...");
        treap.delete(50);
        System.out.println("Eliminando el 20 (un nodo hoja o simple)...");
        treap.delete(20);
        System.out.println("\nEstructura final del Treap tras las eliminaciones:");
        treap.display();
        System.out.println("\nRecorrido Inorden final:");
        treap.inorder();
    }
}
