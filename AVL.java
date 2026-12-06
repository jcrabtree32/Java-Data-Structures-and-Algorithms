import java.util.Collection;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Your implementation of an AVL.
 *
 * @author Joel Crabtree
 * @version 1.0
 * @userid jcrabtree32
 * @GTID 903811858
 *
 * Collaborators: LIST ALL COLLABORATORS YOU WORKED WITH HERE
 *
 * Resources: LIST ALL NON-COURSE RESOURCES YOU CONSULTED HERE
 */
public class AVL<T extends Comparable<? super T>> {

    // Do not add new instance variables or modify existing ones.
    private AVLNode<T> root;
    private int size;

    /**
     * Constructs a new AVL.
     *
     * This constructor should initialize an empty AVL.
     *
     * Since instance variables are initialized to their default values, there
     * is no need to do anything for this constructor.
     */
    public AVL() {
        // DO NOT IMPLEMENT THIS CONSTRUCTOR!
    }

    /**
     * Constructs a new AVL.
     *
     * This constructor should initialize the AVL with the data in the
     * Collection. The data should be added in the same order it is in the
     * Collection.
     *
     * @param data the data to add to the tree
     * @throws java.lang.IllegalArgumentException if data or any element in data
     *                                            is null
     */
    public AVL(Collection<T> data) {
        if (data == null || data.contains(null)) {
            throw new IllegalArgumentException("The data cannot be null");
        }

        for (T element : data) {
            if (element == null) {
                throw new IllegalArgumentException("The data cannot contain any null element");
            }
            add(element);
        }

    }

    /**
     * Returns the height of a passed in node, returns -1 if node is null
     * @param node passed in node
     * @return the height of the passed in node
     */
    private int getHeight(AVLNode<T> node) {
        if (node == null) {
            return -1;
        } else {
            return node.getHeight();
        }
    }

    /**
     * Updates the pointers of a node
     * @param node the node to be updated
     */
    private void update(AVLNode<T> node) {
        int leftHeight = getHeight(node.getLeft());
        int rightHeight = getHeight(node.getRight());
        node.setBalanceFactor(leftHeight - rightHeight);
        node.setHeight(Math.max(leftHeight, rightHeight) + 1);
    }

    /**
     * Balances the AVL node by performing rotations
     * @param curr the node to be balanced
     * @return the node after being rotated
     */
    private AVLNode<T> balance(AVLNode<T> curr) {
        if (Math.abs(curr.getBalanceFactor()) >= 2) {
            if (curr.getBalanceFactor() > 0) {
                if (curr.getLeft().getBalanceFactor() < 0) {
                    curr.setLeft(leftRotate(curr.getLeft()));
                }
                curr = rightRotate(curr);
            } else {
                if (curr.getRight().getBalanceFactor() > 0) {
                    curr.setRight(rightRotate(curr.getRight()));
                }
                curr = leftRotate(curr);
            }
        }
        return curr;
    }

    /**
     * Performs a left rotation on a node
     * @param curr the node being rotated
     * @return the parent node
     */
    private AVLNode<T> leftRotate(AVLNode<T> curr) {
        AVLNode<T> a = curr;
        AVLNode<T> b = curr.getRight();
        a.setRight(b.getLeft());
        b.setLeft(a);
        update(a);
        update(b);
        return b;
    }

    /**
     * Performs a right rotation on a node
     * @param curr the node being rotated
     * @return the parent node
     */
    private AVLNode<T> rightRotate(AVLNode<T> curr) {
        AVLNode<T> a = curr;
        AVLNode<T> b = curr.getLeft();
        a.setLeft(b.getRight());
        b.setRight(a);
        update(a);
        update(b);
        return b;
    }

    /**
     * Adds the element to the tree.
     *
     * Start by adding it as a leaf like in a regular BST and then rotate the
     * tree as necessary.
     *
     * If the data is already in the tree, then nothing should be done (the
     * duplicate shouldn't get added, and size should not be incremented).
     *
     * Remember to recalculate heights and balance factors while going back
     * up the tree after adding the element, making sure to rebalance if
     * necessary.
     *
     * Hint: Should you use value equality or reference equality?
     *
     * @param data the data to add
     * @throws java.lang.IllegalArgumentException if data is null
     */
    public void add(T data) {
        if (data == null) {
            throw new IllegalArgumentException("The data cannot be null");
        }
        root = addHelper(root, data);

    }

    /**
     * Adds the specified data to the tree recursively.
     *
     * @param curr the current node being processed
     * @param data the data to add
     * @return the updated node
     */
    private AVLNode<T> addHelper(AVLNode<T> curr, T data) {

        if (curr == null) {
            size++;
            return new AVLNode<T>(data);
        }

        if (curr.getData().compareTo(data) < 0) {
            curr.setRight(addHelper(curr.getRight(), data));
        }

        if (curr.getData().compareTo(data) > 0) {
            curr.setLeft(addHelper(curr.getLeft(), data));
        }

        update(curr);
        return balance(curr);
    }

    /**
     * Removes and returns the element from the tree matching the given
     * parameter.
     *
     * There are 3 cases to consider:
     * 1: The node containing the data is a leaf (no children). In this case,
     * simply remove it.
     * 2: The node containing the data has one child. In this case, simply
     * replace it with its child.
     * 3: The node containing the data has 2 children. Use the successor to
     * replace the data, NOT predecessor. As a reminder, rotations can occur
     * after removing the successor node.
     *
     * Remember to recalculate heights and balance factors while going back
     * up the tree after removing the element, making sure to rebalance if
     * necessary.
     *
     * Do not return the same data that was passed in. Return the data that
     * was stored in the tree.
     *
     * Hint: Should you use value equality or reference equality?
     *
     * @param data the data to remove
     * @return the data that was removed
     * @throws java.lang.IllegalArgumentException if data is null
     * @throws java.util.NoSuchElementException   if the data is not found
     */
    public T remove(T data) {
        if (data == null) {
            throw new IllegalArgumentException("The data cannot be null");
        }

        AVLNode<T> dummy = new AVLNode<T>(null);
        root = removeHelp(root, data, dummy);
        size--;
        update(dummy);

        return dummy.getData();

    }

    /**
     * Removes and returns the data from the tree matching the parameter recursively.
     *
     * @param curr the current node being processed
     * @param data the data to remove
     * @param dummy a placeholder node for data to be removed
     * @return the data that was removed
     * @throws NoSuchElementException if the data is not in the tree
     */
    private AVLNode<T> removeHelp(AVLNode<T> curr, T data, AVLNode<T> dummy) {
        if (curr == null) {
            throw new NoSuchElementException("The data is not in the tree");
        }

        if (curr.getData().compareTo(data) > 0) {
            curr.setLeft(removeHelp(curr.getLeft(), data, dummy));
        }

        if (curr.getData().compareTo(data) < 0) {
            curr.setRight(removeHelp(curr.getRight(), data, dummy));
        }

        if (curr.getData().equals(data)) {
            dummy.setData(curr.getData());

            if (curr.getRight() == null && curr.getLeft() == null) {
                return null;
            } else if (curr.getRight() == null) {
                return curr.getLeft();
            } else if (curr.getLeft() == null) {
                return curr.getRight();
            } else {
                AVLNode<T> dummy2 = new AVLNode<>(null);
                curr.setRight(removeSucessor(curr.getRight(), dummy2));
                curr.setData(dummy2.getData());
            }
        }
        update(curr);
        return balance(curr);
    }

    /**
     * Finds and removes the leftmost node in the right subtree.
     *
     * Used in the removal process when a node has two children.
     *
     * @param curr the current node
     * @param dummy a placeholder for the removed data
     * @return the updated left subtree after removing the rightmost node
     */
    private AVLNode<T> removeSucessor(AVLNode<T> curr, AVLNode<T> dummy) {
        if (curr.getLeft() == null) {
            dummy.setData(curr.getData());
            return curr.getRight();
        } else {
            curr.setLeft(removeSucessor(curr.getLeft(), dummy));
            update(curr);
            return balance(curr);
        }
    }

    /**
     * Returns the element from the tree matching the given parameter.
     *
     * Do not return the same data that was passed in. Return the data that
     * was stored in the tree.
     *
     * Hint: Should you use value equality or reference equality?
     *
     * @param data the data to search for in the tree
     * @return the data in the tree equal to the parameter
     * @throws java.lang.IllegalArgumentException if data is null
     * @throws java.util.NoSuchElementException   if the data is not in the tree
     */
    public T get(T data) {
        if (data == null) {
            throw new IllegalArgumentException("The data is null");
        }
        return getHelp(root, data).getData();
    }

    /**
     * Returns the data from the tree matching the parameter recursively.
     *
     * @param curr the current node being processed
     * @param data the data to search for
     * @return the data in the tree equal to the parameter
     * @throws NoSuchElementException if the data is not in the tree
     */
    private AVLNode<T> getHelp(AVLNode<T> curr, T data) {
        if (curr == null) {
            throw new NoSuchElementException("The element is not in the tree");
        } else if (curr.getData().compareTo(data) < 0) {
            return getHelp(curr.getRight(), data);
        } else if (curr.getData().compareTo(data) > 0) {
            return getHelp(curr.getLeft(), data);
        }

        return curr;
    }

    /**
     * Returns whether or not data matching the given parameter is contained
     * within the tree.
     *
     * Hint: Should you use value equality or reference equality?
     *
     * @param data the data to search for in the tree.
     * @return true if the parameter is contained within the tree, false
     * otherwise
     * @throws java.lang.IllegalArgumentException if data is null
     */
    public boolean contains(T data) {
        if (data == null) {
            throw new IllegalArgumentException("The data cannot be null");
        }
        return containsHelp(root, data);
    }

    /**
     * Returns whether or not data matching the given parameter is contained within the tree recursively.
     *
     * @param curr the current node being processed
     * @param data the data to search for
     * @return true if the parameter is contained within the tree, false otherwise
     */
    private boolean containsHelp(AVLNode<T> curr, T data) {
        if (curr == null) {
            throw new NoSuchElementException("The element is not in the tree");
        } else if (curr.getData().compareTo(data) < 0) {
            return containsHelp(curr.getRight(), data);
        } else if (curr.getData().compareTo(data) > 0) {
            return containsHelp(curr.getLeft(), data);
        } else {
            return curr.getData().compareTo(data) == 0;
        }
    }

    /**
     * Returns the height of the root of the tree.
     *
     * Should be O(1).
     *
     * @return the height of the root of the tree, -1 if the tree is empty
     */
    public int height() {
        return heightHelp(root);
    }

    /**
     * Returns the height of the root of the tree recursively.
     *
     * @param curr the current node being processed
     * @return the height of the root of the tree, -1 if the tree is empty
     */
    private int heightHelp(AVLNode<T> curr) {
        int height;

        if (curr == null) {
            height = -1;
            return height;
        }
        if (curr.getRight() == null && curr.getLeft() == null) {
            return 0;
        }

        int heightRight = heightHelp(curr.getRight());
        int heightLeft = heightHelp(curr.getLeft());
        height = Math.max(heightLeft, heightRight) + 1;

        return height;
    }

    /**
     * Clears the tree.
     *
     * Clears all data and resets the size.
     */
    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Find all elements within a certain distance from the given data.
     * "Distance" means the number of edges between two nodes in the tree.
     *
     * To do this, first find the data in the tree. Keep track of the distance
     * of the current node on the path to the data (you can use the return
     * value of a helper method to denote the current distance to the target
     * data - but note that you must find the data first before you can
     * calculate this information). After you have found the data, you should
     * know the distance of each node on the path to the data. With that
     * information, you can determine how much farther away you can traverse
     * from the main path while remaining within distance of the target data.
     *
     * Use a HashSet as the Set you return. Keep in mind that since it is a
     * Set, you do not have to worry about any specific order in the Set.
     * 
     * This must be implemented recursively.
     *
     * Ex:
     * Given the following AVL composed of Integers
     *              50
     *            /    \
     *         25      75
     *        /  \     / \
     *      13   37  70  80
     *    /  \    \      \
     *   12  15    40    85
     *  /
     * 10
     * elementsWithinDistance(37, 3) should return the set {12, 13, 15, 25,
     * 37, 40, 50, 75}
     * elementsWithinDistance(85, 2) should return the set {75, 80, 85}
     * elementsWithinDistance(13, 1) should return the set {12, 13, 15, 25}
     *
     * @param data     the data to begin calculating distance from
     * @param distance the maximum distance allowed
     * @return the set of all data within a certain distance from the given data
     * @throws java.lang.IllegalArgumentException if data is null
     * @throws java.util.NoSuchElementException   is the data is not in the tree
     * @throws java.lang.IllegalArgumentException if distance is negative
     */
    public Set<T> elementsWithinDistance(T data, int distance) {
        if (data == null) {
            throw new IllegalArgumentException("The data cannot be null");
        }
        if (distance < 0) {
            throw new IllegalArgumentException("The distance cannot be negative");
        }

        Set<T> set = new HashSet<>();
        distanceHelper(data, root, set, distance);
        return set;
    }

    /**
     * Finds the distance to the target node and adds parent nodes to the set
     * @param data data being searched from
     * @param curr the current node in the tree
     * @param set set of data
     * @param k the distance parameter
     * @return the distance traveled towards target node
     */
    private int distanceHelper(T data, AVLNode<T> curr, Set<T> set, int k) {
        if (curr == null) {
            throw new NoSuchElementException("Data cannot be null");
        }


        int h = 0;


        if (curr.getData().compareTo(data) > 0) {
            h = 1 + distanceHelper(data, curr.getLeft(), set, k);
            childHelper(curr.getRight(), set, h + 1, k);
        } else if (curr.getData().compareTo(data) < 0) {
            h = 1 + distanceHelper(data, curr.getRight(), set, k);
            childHelper(curr.getLeft(), set, h + 1, k);
        } else {
            set.add(curr.getData());
            childHelper(curr, set, h, k);
            return h;
        }

        if (h <= k) {
            set.add(curr.getData());
        }

        return h;
    }

    /**
     * Adds the children of the current node to the set if needed
     * @param curr the current node in the tree
     * @param set  the set of data
     * @param h   the distance toward target node
     * @param k   the distance parameter
     */
    private void childHelper(AVLNode<T> curr, Set<T> set, int h, int k) {
        if (curr == null) {
            return;
        }
        if (h <= k) {
            set.add(curr.getData());
            h++;
            childHelper(curr.getRight(), set, h, k);
            childHelper(curr.getLeft(), set, h, k);
        }
    }

    /**
     * Returns the root of the tree.
     *
     * For grading purposes only. You shouldn't need to use this method since
     * you have direct access to the variable.
     *
     * @return the root of the tree
     */
    public AVLNode<T> getRoot() {
        // DO NOT MODIFY THIS METHOD!
        return root;
    }

    /**
     * Returns the size of the tree.
     *
     * For grading purposes only. You shouldn't need to use this method since
     * you have direct access to the variable.
     *
     * @return the size of the tree
     */
    public int size() {
        // DO NOT MODIFY THIS METHOD!
        return size;
    }
}