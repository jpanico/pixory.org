// $Id: PXFixedDepthList.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004-2005 Joe Panico
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License, version 2, as 
// published by the Free Software Foundation.
//
// This program is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
package org.pixory.pxfoundation;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * a linked list that can have no more than maxElements total elements. If an
 * element is added that would cause the size to exceed maxElements, an element
 * is pushed off the tail
 */
public class PXFixedDepthList extends LinkedList
{
	private static final Log LOG = LogFactory.getLog( PXFixedDepthList.class);

	private int _maxElements;

	public PXFixedDepthList(int maxElements)
	{
		if (maxElements >= 0)
		{
			_maxElements = maxElements;
		}
		else
		{
			throw new IllegalArgumentException( "");
		}
	}

	public int getMaxElements()
	{
		return _maxElements;
	}

	/** moves the element at position index to position 0 */
	public void moveFirst(int index)
	{
		if ((index > -1) && (index < this.size()))
		{
			Object anElement = this.remove( index);

			super.addFirst( anElement);
		}
		else
		{
			throw new ArrayIndexOutOfBoundsException( index);
		}
	}

	public void add(int index, Object element)
	{
		super.add( index, element);
		if (this.size() > _maxElements)
		{
			this.removeLast();
		}
	}

	public boolean add(Object element)
	{
		boolean add = false;

		if (this.size() < _maxElements)
		{
			add = super.add( element);
		}
		return add;
	}

	public boolean addAll(Collection collection)
	{
		boolean addAll = false;

		if ((this.size() < _maxElements) && (collection != null))
		{
			Iterator anElementIterator = collection.iterator();
			while ((this.size() < _maxElements) && (anElementIterator.hasNext()))
			{
				if (super.add( anElementIterator.next()))
				{
					addAll = true;
				}
			}
		}
		return addAll;
	}

	public boolean addAll(int index, Collection collection)
	{
		boolean addAll = false;

		if (collection != null)
		{
			Iterator anElementIterator = collection.iterator();
			while (anElementIterator.hasNext())
			{
				this.add( index, anElementIterator.next());
				addAll = true;
			}
		}
		return addAll;
	}

	public void addFirst(Object element)
	{
		super.addFirst( element);
		if (this.size() > _maxElements)
		{
			this.removeLast();
		}
	}

	public void addLast(Object element)
	{
		this.add( element);
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( "PXFixedDepthList@");
		aBuffer.append( Integer.toHexString( hashCode()));

		aBuffer.append( "[maxElements=");
		aBuffer.append( _maxElements);

		aBuffer.append( ']');

		return aBuffer.toString();
	}

}