// $Id: PXPool.java,v 1.1 2004/11/23 03:47:12 jpanico Exp $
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

package org.pixory.pxfoundation.concurrent;

import java.util.ArrayList;
import java.util.HashSet;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * variation on theme from "Concurrent Programming in Java, 2nd edition Doug Lea
 */
public abstract class PXPool extends Object
{
	private static final Log LOG = LogFactory.getLog( PXPool.class);

	protected final PXSemaphore _available;

	protected ArrayList _items = new ArrayList();

	protected HashSet _busy = new HashSet();

	public PXPool(int size)
	{
		_available = new PXSemaphore( size);
	}

	public Object getItem() throws InterruptedException
	{
		_available.acquire( 1);

		return this.doGet();
	}

	public Object getItem(long timeout) throws InterruptedException
	{
		Object getItem = null;

		if (_available.attempt( 1, timeout))
		{
			getItem = this.doGet();
		}
		return getItem;
	}

	public Object[] getItems(int count) throws InterruptedException
	{
		Object[] getItems = null;

		if (count > 0)
		{
			_available.acquire( count);

			getItems = this.doGets( count);
		}
		return getItems;
	}

	public Object[] getItems(int count, long timeout)
		throws InterruptedException
	{
		Object[] getItems = null;

		if (count > 0)
		{
			if (_available.attempt( count, timeout))
			{
				getItems = this.doGets( count);
			}
		}
		return getItems;
	}

	public boolean returnItem(Object item)
	{
		boolean returnItem = false;

		if (item != null)
		{
			if (doReturn( item))
			{
				_available.release( 1);

				returnItem = true;
			}
		}
		else
		{
			LOG.warn( "attempt to return null item");
		}
		return returnItem;
	}

	public boolean returnItems(Object[] items)
	{
		boolean returnItems = false;

		if ((items != null) && (items.length > 0))
		{
			returnItems = true;
			for (int i = 0; i < items.length; i++)
			{
				if (doReturn( items[i]))
				{
					_available.release( 1);
				}
				else
				{
					returnItems = false;
				}
			}
		}
		else
		{
			LOG.warn( "attempt to return no items");
		}

		return returnItems;
	}

	protected synchronized Object doGet()
	{
		Object doGet = null;

		if (_items.size() > 0)
		{
			doGet = _items.remove( _items.size() - 1);
		}
		else
		{
			doGet = this.createObject();
		}

		_busy.add( doGet); // put in set to check returns

		return doGet;
	}

	protected synchronized Object[] doGets(int count)
	{
		Object[] doGets = null;

		if (count > 0)
		{
			doGets = new Object[count];

			for (int i = 0; i < count; i++)
			{
				doGets[i] = this.doGet();
			}
		}
		return doGets;
	}

	protected synchronized boolean doReturn(Object object)
	{
		boolean doReturn = false;

		if (_busy.remove( object))
		{
			_items.add( object); // put back into available item list
			doReturn = true;
		}

		return doReturn;
	}

	/**
	 * template method that subclasses override to provide the objects for the
	 * pool via lazy creation
	 */
	protected abstract Object createObject();

}