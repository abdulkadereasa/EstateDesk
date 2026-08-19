package project;

/**
 * Represents a node in the binary search tree.
 * Each node contains a Property and references to left and right children.
 */
public class Node {
    private Property property;
    private Node left;
    private Node right;

    public Node(Property property) {
        if (property == null) {
            throw new IllegalArgumentException("Property cannot be null");
        }
        this.property = property;
        this.left = null;
        this.right = null;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        if (property == null) {
            throw new IllegalArgumentException("Property cannot be null");
        }
        this.property = property;
    }

    public String getPropertyName() {
        return property.getName();
    }

    public boolean hasLeft() {
        return left != null;
    }

    public boolean hasRight() {
        return right != null;
    }

    public Node left() {
        return left;
    }

    public Node right() {
        return right;
    }

    public void setLeft(Node left) {
        this.left = left;
    }

    public void setRight(Node right) {
        this.right = right;
    }
}