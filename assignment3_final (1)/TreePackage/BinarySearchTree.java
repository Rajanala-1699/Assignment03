package TreePackage;

import java.util.Iterator;

public class BinarySearchTree<T extends Comparable<? super T>>
		extends BinaryTree<T>
		implements SearchTreeInterface<T>
{
	public BinarySearchTree()
	{
		super();
	}

	public BinarySearchTree(T rootData)
	{
		super(rootData);
	}

	public boolean contains(T entry)
	{
		return getEntry(entry) != null;
	}

	public T getEntry(T entry)
	{
		return findEntry(getRootNode(), entry);
	}

	private T findEntry(BinaryNode<T> node, T entry)
	{
		if (node == null)
			return null;

		int cmp = entry.compareTo(node.getData());

		if (cmp == 0)
			return node.getData();
		else if (cmp < 0)
			return findEntry(node.getLeftChild(), entry);
		else
			return findEntry(node.getRightChild(), entry);
	}

	public T add(T newEntry)
	{
		if (isEmpty())
		{
			setRootNode(new BinaryNode<>(newEntry));
			return null;
		}
		return addEntry(getRootNode(), newEntry);
	}

	// step 26 - adjusted to fix parent refs and threads when adding
	private T addEntry(BinaryNode<T> node, T newEntry)
	{
		int cmp = newEntry.compareTo(node.getData());

		if (cmp == 0)
		{
			T old = node.getData();
			node.setData(newEntry);
			return old;
		}
		else if (cmp < 0)
		{
			if (node.hasLeftChild())
				return addEntry(node.getLeftChild(), newEntry);

			// inserting as left child
			BinaryNode<T> newNode = new BinaryNode<>(newEntry);
			node.setLeftChild(newNode);
			newNode.setParent(node);

			// new node's inorder successor is node (its parent)
			newNode.setThread(node);

			// the predecessor of node was threading to node, redirect it to newNode
			BinaryNode<T> pred = getPredecessorNoLeftChild(node);
			if (pred != null)
				pred.setThread(newNode);

			return null;
		}
		else
		{
			if (node.hasRightChild())
				return addEntry(node.getRightChild(), newEntry);

			// inserting as right child
			BinaryNode<T> newNode = new BinaryNode<>(newEntry);
			node.setRightChild(newNode);
			newNode.setParent(node);

			// new node inherits node's old thread
			newNode.setThread(node.getThread());
			// node now threads to new node
			node.setThread(newNode);

			return null;
		}
	}

	// find the predecessor of a node that has no left child
	// climb up until we find an ancestor we came from via a right link
	private BinaryNode<T> getPredecessorNoLeftChild(BinaryNode<T> node)
	{
		BinaryNode<T> child = node;
		BinaryNode<T> parent = node.getParent();

		while (parent != null && parent.getLeftChild() == child)
		{
			child = parent;
			parent = parent.getParent();
		}
		return parent;
	}

	public T remove(T entry)
	{
		ReturnObject old = new ReturnObject(null);
		BinaryNode<T> newRoot = removeEntry(getRootNode(), entry, old);
		setRootNode(newRoot);
		return old.get();
	}

	private BinaryNode<T> removeEntry(BinaryNode<T> node, T entry, ReturnObject old)
	{
		if (node == null)
			return null;

		int cmp = entry.compareTo(node.getData());

		if (cmp < 0)
		{
			BinaryNode<T> newLeft = removeEntry(node.getLeftChild(), entry, old);
			node.setLeftChild(newLeft);
			if (newLeft != null)
				newLeft.setParent(node);
		}
		else if (cmp > 0)
		{
			BinaryNode<T> newRight = removeEntry(node.getRightChild(), entry, old);
			node.setRightChild(newRight);
			if (newRight != null)
				newRight.setParent(node);
		}
		else
		{
			old.set(node.getData());
			node = removeNode(node);
		}
		return node;
	}

	// step 27 - fix parent refs and threads when removing
	private BinaryNode<T> removeNode(BinaryNode<T> node)
	{
		if (node.hasLeftChild() && node.hasRightChild())
		{
			// two children - replace with inorder predecessor data then remove it
			BinaryNode<T> pred = findLargest(node.getLeftChild());
			node.setData(pred.getData());

			BinaryNode<T> newLeft = removeLargest(node.getLeftChild());
			node.setLeftChild(newLeft);
			if (newLeft != null)
				newLeft.setParent(node);

			return node;
		}

		// 0 or 1 child - fix predecessor thread before removing
		fixThread(node);

		if (node.hasRightChild())
		{
			BinaryNode<T> child = node.getRightChild();
			child.setParent(node.getParent());
			return child;
		}
		else if (node.hasLeftChild())
		{
			BinaryNode<T> child = node.getLeftChild();
			child.setParent(node.getParent());
			return child;
		}

		return null;
	}

	// redirect the inorder predecessor's thread before node is removed
	private void fixThread(BinaryNode<T> node)
	{
		BinaryNode<T> pred = getInorderPredecessor(node);
		if (pred == null)
			return;

		if (node.hasRightChild())
			pred.setThread(node.getRightChild().getLeftmostInSubtree());
		else
			pred.setThread(node.getThread());
	}

	private BinaryNode<T> getInorderPredecessor(BinaryNode<T> node)
	{
		if (node.hasLeftChild())
		{
			// rightmost node in left subtree
			BinaryNode<T> pred = node.getLeftChild();
			while (pred.hasRightChild())
				pred = pred.getRightChild();
			return pred;
		}

		// no left child - climb up until we came from a right link
		BinaryNode<T> child = node;
		BinaryNode<T> parent = node.getParent();
		while (parent != null && parent.getLeftChild() == child)
		{
			child = parent;
			parent = parent.getParent();
		}
		return parent;
	}

	private BinaryNode<T> findLargest(BinaryNode<T> node)
	{
		while (node.hasRightChild())
			node = node.getRightChild();
		return node;
	}

	private BinaryNode<T> removeLargest(BinaryNode<T> node)
	{
		if (node.hasRightChild())
		{
			BinaryNode<T> newRight = removeLargest(node.getRightChild());
			node.setRightChild(newRight);
			if (newRight != null)
				newRight.setParent(node);

			if (node.hasRightChild())
				node.setThread(node.getRightChild().getLeftmostInSubtree());

			return node;
		}

		fixThread(node);

		if (node.hasLeftChild())
		{
			BinaryNode<T> child = node.getLeftChild();
			child.setParent(node.getParent());
			return child;
		}
		return null;
	}

	private class ReturnObject
	{
		private T item;

		ReturnObject(T item)
		{
			this.item = item;
		}

		T get()
		{
			return item;
		}

		void set(T v)
		{
			item = v;
		}
	}
}
