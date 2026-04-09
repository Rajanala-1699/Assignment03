package TreePackage;

public class BinaryNode<T>
{
	private T data;
	private BinaryNode<T> leftChild;
	private BinaryNode<T> rightChild;
	private BinaryNode<T> parent; // step 1 - added parent reference
	private BinaryNode<T> thread; // step 10 - added thread reference

	public BinaryNode()
	{
		this(null, null, null, null, null);
	}

	public BinaryNode(T dataPortion)
	{
		this(dataPortion, null, null, null, null);
	}

	// step 3 - modified to call 4 arg constructor
	public BinaryNode(T dataPortion, BinaryNode<T> leftChild, BinaryNode<T> rightChild)
	{
		this(dataPortion, leftChild, rightChild, null, null);
	}

	// step 2 - new 4 arg constructor
	public BinaryNode(T dataPortion, BinaryNode<T> leftChild, BinaryNode<T> rightChild, BinaryNode<T> parent)
	{
		this(dataPortion, leftChild, rightChild, parent, null);
	}

	// step 11 - new 5 arg constructor
	public BinaryNode(T dataPortion, BinaryNode<T> leftChild, BinaryNode<T> rightChild, BinaryNode<T> parent, BinaryNode<T> thread)
	{
		this.data = dataPortion;
		this.leftChild = leftChild;
		this.rightChild = rightChild;
		this.parent = parent;
		this.thread = thread;
	}

	public T getData()
	{
		return data;
	}

	public void setData(T newData)
	{
		data = newData;
	}

	public BinaryNode<T> getLeftChild()
	{
		return leftChild;
	}

	public void setLeftChild(BinaryNode<T> left)
	{
		leftChild = left;
	}

	public boolean hasLeftChild()
	{
		return leftChild != null;
	}

	public BinaryNode<T> getRightChild()
	{
		return rightChild;
	}

	public void setRightChild(BinaryNode<T> right)
	{
		rightChild = right;
	}

	public boolean hasRightChild()
	{
		return rightChild != null;
	}

	public boolean isLeaf()
	{
		return leftChild == null && rightChild == null;
	}

	// step 4 - parent methods
	public BinaryNode<T> getParent()
	{
		return parent;
	}

	public void setParent(BinaryNode<T> p)
	{
		parent = p;
	}

	public boolean hasParent()
	{
		return parent != null;
	}

	// step 13 - thread methods
	public BinaryNode<T> getThread()
	{
		return thread;
	}

	public void setThread(BinaryNode<T> target)
	{
		thread = target;
	}

	public boolean hasThread()
	{
		return thread != null;
	}

	public int getHeight()
	{
		return getHeight(this);
	}

	private int getHeight(BinaryNode<T> node)
	{
		if (node == null)
			return 0;
		return 1 + Math.max(getHeight(node.leftChild), getHeight(node.rightChild));
	}

	public int getNumberOfNodes()
	{
		int leftNum = 0;
		int rightNum = 0;
		if (hasLeftChild())
			leftNum = leftChild.getNumberOfNodes();
		if (hasRightChild())
			rightNum = rightChild.getNumberOfNodes();
		return 1 + leftNum + rightNum;
	}

	// step 14 - links the rightmost node of this subtree to linkTo
	public void linkSubtreeThreadOut(BinaryNode<T> linkTo)
	{
		BinaryNode<T> node = this;
		while (node.hasRightChild())
			node = node.getRightChild();
		node.setThread(linkTo);
	}

	// step 16 - returns leftmost node in this subtree
	public BinaryNode<T> getLeftmostInSubtree()
	{
		BinaryNode<T> node = this;
		while (node.hasLeftChild())
			node = node.getLeftChild();
		return node;
	}

	// step 7 - original copy, parent of root is null
	public BinaryNode<T> copy()
	{
		return copy(null);
	}

	// step 5/6 - duplicate copy that takes a parent argument
	public BinaryNode<T> copy(BinaryNode<T> p)
	{
		BinaryNode<T> newRoot = new BinaryNode<>(data, null, null, p, null);

		if (leftChild != null)
		{
			BinaryNode<T> newLeft = leftChild.copy(newRoot); // step 8
			newRoot.setLeftChild(newLeft);
			newLeft.linkSubtreeThreadOut(newRoot); // step 15
		}

		if (rightChild != null)
		{
			BinaryNode<T> newRight = rightChild.copy(newRoot); // step 8
			newRoot.setRightChild(newRight);
			newRoot.setThread(newRight.getLeftmostInSubtree()); // step 17
		}

		return newRoot;
	}
}
