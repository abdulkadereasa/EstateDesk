package project;

/**
 * Binary Search Tree implementation for storing and managing properties.
 * Properties are ordered alphabetically by name.
 */
public class BinaryTree {
    private Node root;
    private int size;

    public BinaryTree() {
        this.root = null;
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Adds a property to the tree.
     */
    public void addNode(Property property) {
        if (property == null) {
            throw new IllegalArgumentException("Property cannot be null");
        }
        Node newNode = new Node(property);
        if (root == null) {
            root = newNode;
            size = 1;
            return;
        }
        addNode(newNode, root);
        size++;
    }

    private void addNode(Node newNode, Node current) {
        if (newNode.getPropertyName().compareTo(current.getPropertyName()) < 0) {
            if (current.hasLeft()) {
                addNode(newNode, current.left());
            } else {
                current.setLeft(newNode);
            }
        } else {
            if (current.hasRight()) {
                addNode(newNode, current.right());
            } else {
                current.setRight(newNode);
            }
        }
    }

    /**
     * Returns a comma-separated string of all property names in order.
     */
    public String inOrderTraversal() {
        if (root == null) {
            return "Empty Tree!";
        }
        StringBuilder sb = new StringBuilder();
        inOrder(root, sb);
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        if (node.hasLeft()) {
            inOrder(node.left(), sb);
        }
        sb.append(node.getPropertyName()).append(", ");
        if (node.hasRight()) {
            inOrder(node.right(), sb);
        }
    }

    /**
     * Finds a property by name.
     */
    public Property find(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return find(name, root);
    }

    private Property find(String name, Node node) {
        if (node == null) {
            return null;
        }
        int cmp = name.compareTo(node.getPropertyName());
        if (cmp == 0) {
            return node.getProperty();
        }
        if (cmp < 0) {
            return find(name, node.left());
        }
        return find(name, node.right());
    }

    /**
     * Prints the tree structure to console.
     */
    public void printTree() {
        printTree(root, 0);
    }

    private void printTree(Node node, int depth) {
        if (node == null) {
            return;
        }
        if (node.hasRight()) {
            printTree(node.right(), depth + 1);
        }
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
        System.out.println(node.getPropertyName());
        if (node.hasLeft()) {
            printTree(node.left(), depth + 1);
        }
    }

    /**
     * Deletes a property by name from the tree.
     * Returns true if a node was removed.
     */
    public boolean delete(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        boolean[] removed = new boolean[1];
        root = delete(root, name, removed);
        if (removed[0]) {
            size--;
        }
        return removed[0];
    }

    private Node delete(Node node, String name, boolean[] removed) {
        if (node == null) return null;

        int cmp = name.compareTo(node.getPropertyName());
        if (cmp < 0) {
            node.setLeft(delete(node.left(), name, removed));
        } else if (cmp > 0) {
            node.setRight(delete(node.right(), name, removed));
        } else {
            // Found node to delete
            removed[0] = true;
            // No children
            if (!node.hasLeft() && !node.hasRight()) {
                return null;
            }
            // One child
            if (!node.hasLeft()) {
                return node.right();
            }
            if (!node.hasRight()) {
                return node.left();
            }
            // Two children: replace with inorder successor (smallest in right subtree)
            Node successor = findMin(node.right());
            node.setProperty(successor.getProperty());
            boolean[] tmp = new boolean[1];
            node.setRight(delete(node.right(), successor.getPropertyName(), tmp));
        }
        return node;
    }

    private Node findMin(Node node) {
        Node current = node;
        while (current != null && current.hasLeft()) {
            current = current.left();
        }
        return current;
    }
}