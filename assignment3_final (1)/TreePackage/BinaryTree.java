package TreePackage;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Stack;

public class BinaryTree<T> implements BinaryTreeInterface<T>
{
	protected BinaryNode<T> root;

	public BinaryTree()
	{
		root = null;
	}

	public BinaryTree(T rootData)
	{
		root = new BinaryNode<>(rootData);
	}

	public BinaryTree(T rootData, BinaryTree<T> leftTree, BinaryTree<T> rightTree)
	{
		initializeTree(rootData, leftTree, rightTree);
	}

	public void setTree(T rootData)
	{
		root = new BinaryNode<>(rootData);
	}

	public void setTree(T rootData, BinaryTreeInterface<T> leftTree, BinaryTreeInterface<T> rightTree)
	{
		initializeTree(rootData, (BinaryTree<T>) leftTree, (BinaryTree<T>) rightTree);
	}

	private void initializeTree(T rootData, BinaryTree<T> leftTree, BinaryTree<T> rightTree)
	{
		root = new BinaryNode<>(rootData);

		// step 9/18 - set left child and fix parent + thread
		if (leftTree != null && !leftTree.isEmpty())
		{
			BinaryNode<T> newLeft = leftTree.root.copy(root);
			root.setLeftChild(newLeft);
			newLeft.linkSubtreeThreadOut(root); // step 18
		}

		// step 9/19 - set right child and fix parent + thread
		if (rightTree != null && !rightTree.isEmpty())
		{
			BinaryNode<T> newRight = rightTree.root.copy(root);
			root.setRightChild(newRight);
			root.setThread(newRight.getLeftmostInSubtree()); // step 19
		}

		if (leftTree != null && leftTree != rightTree)
			leftTree.clear();
		if (rightTree != null)
			rightTree.clear();
	}

	public T getRootData()
	{
		if (isEmpty())
			throw new EmptyTreeException();
		return root.getData();
	}

	public boolean isEmpty()
	{
		return root == null;
	}

	public void clear()
	{
		root = null;
	}

	public int getHeight()
	{
		if (root == null)
			return 0;
		return root.getHeight();
	}

	public int getNumberOfNodes()
	{
		if (root == null)
			return 0;
		return root.getNumberOfNodes();
	}

	protected void setRootData(T data)
	{
		root.setData(data);
	}

	protected void setRootNode(BinaryNode<T> node)
	{
		root = node;
	}

	protected BinaryNode<T> getRootNode()
	{
		return root;
	}

	public Iterator<T> getInorderIterator()
	{
		return new InorderIterator();
	}

	public Iterator<T> getPreorderIterator()
	{
		return new PreorderIterator();
	}

	public Iterator<T> getPostorderIterator()
	{
		throw new UnsupportedOperationException();
	}

	public Iterator<T> getLevelOrderIterator()
	{
		throw new UnsupportedOperationException();
	}

	// step 20 - original InorderIterator commented out, replaced with threaded version
	/*
	private class InorderIterator implements Iterator<T>
	{
		private Stack<BinaryNode<T>> nodeStack;
		private BinaryNode<T> currentNode;

		public InorderIterator()
		{
			nodeStack = new Stack<>();
			currentNode = root;
		}

		public boolean hasNext()
		{
			return !nodeStack.isEmpty() || currentNode != null;
		}

		public T next()
		{
			BinaryNode<T> nextNode = null;
			while (currentNode != null)
			{
				nodeStack.push(currentNode);
				currentNode = currentNode.getLeftChild();
			}
			if (!nodeStack.isEmpty())
			{
				nextNode = nodeStack.pop();
				currentNode = nextNode.getRightChild();
			}
			else
				throw new NoSuchElementException();
			return nextNode.getData();
		}

		public void remove()
		{
			throw new UnsupportedOperationException();
		}
	}
	*/

	// step 21 - no stack needed, uses thread links instead
	private class InorderIterator implements Iterator<T>
	{
		private BinaryNode<T> currentNode;

		public InorderIterator()
		{
			currentNode = root;
			// step 23 - go to first node
			if (currentNode != null)
				goToFirst();
		}

		// step 22 - move to leftmost node (first in inorder traversal)
		private void goToFirst()
		{
			while (currentNode.hasLeftChild())
				currentNode = currentNode.getLeftChild();
		}

		// step 24
		public boolean hasNext()
		{
			return currentNode != null;
		}

		// step 25 - use thread to move to next node instead of stack
		public T next()
		{
			if (!hasNext())
				throw new NoSuchElementException();

			T result = currentNode.getData();

			if (currentNode.hasRightChild())
			{
				currentNode = currentNode.getRightChild();
				while (currentNode.hasLeftChild())
					currentNode = currentNode.getLeftChild();
			}
			else
			{
				currentNode = currentNode.getThread();
			}

			return result;
		}

		public void remove()
		{
			throw new UnsupportedOperationException();
		}
	}

	private class PreorderIterator implements Iterator<T>
	{
		private Stack<BinaryNode<T>> nodeStack;

		public PreorderIterator()
		{
			nodeStack = new Stack<>();
			if (root != null)
				nodeStack.push(root);
		}

		public boolean hasNext()
		{
			return !nodeStack.isEmpty();
		}

		public T next()
		{
			if (!hasNext())
				throw new NoSuchElementException();
			BinaryNode<T> next = nodeStack.pop();
			if (next.hasRightChild())
				nodeStack.push(next.getRightChild());
			if (next.hasLeftChild())
				nodeStack.push(next.getLeftChild());
			return next.getData();
		}

		public void remove()
		{
			throw new UnsupportedOperationException();
		}
	}
}
