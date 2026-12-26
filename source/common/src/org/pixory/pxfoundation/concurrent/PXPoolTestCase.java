// $Id: PXPoolTestCase.java,v 1.1 2004/11/23 03:47:12 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxfoundation.concurrent;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXPoolTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXPoolTestCase.class);

	private static final int NOT_STARTED_STATUS = 0;

	private static final int STARTED_STATUS = 1;

	private static final int SUCESS_STATUS = 2;

	private static final int FAILURE_STATUS = 3;

	private static final int INTERRUPTED_STATUS = 4;

	private int _testThreadStatus = NOT_STARTED_STATUS;

	public PXPoolTestCase(String name)
	{
		super( name);
	}

	public void testGetItems() throws InterruptedException
	{
		TestPool aPool = new TestPool( 3);
		TestThread aTestThread = new TestThread( aPool, 3, true, 0);
		Object[] someObjects = aPool.getItems( 3);

		_testThreadStatus = NOT_STARTED_STATUS;
		aTestThread.start();

		while (_testThreadStatus == NOT_STARTED_STATUS)
		{
			Thread.sleep( 10);
		}

		assertTrue( _testThreadStatus == STARTED_STATUS);

		assertTrue( aPool.returnItem( someObjects[0]));

		Thread.sleep( 20);
		assertTrue( _testThreadStatus == STARTED_STATUS);

		assertTrue( !aPool.returnItem( someObjects[0]));

		Thread.sleep( 20);
		assertTrue( _testThreadStatus == STARTED_STATUS);

		assertTrue( aPool.returnItem( someObjects[1]));

		Thread.sleep( 20);
		assertTrue( _testThreadStatus == STARTED_STATUS);

		assertTrue( aPool.returnItem( someObjects[2]));

		while (_testThreadStatus == STARTED_STATUS)
		{
			Thread.sleep( 10);
		}
		assertTrue( _testThreadStatus == SUCESS_STATUS);
	}

	public void testGetItem() throws InterruptedException
	{
		TestPool aPool = new TestPool( 3);
		TestThread aTestThread = new TestThread( aPool, 1, true, 0);
		Object anObject = aPool.getItem();

		_testThreadStatus = NOT_STARTED_STATUS;
		aTestThread.start();

		while (_testThreadStatus == NOT_STARTED_STATUS)
		{
			Thread.sleep( 10);
		}
		while (_testThreadStatus == STARTED_STATUS)
		{
			Thread.sleep( 10);
		}
		assertTrue( _testThreadStatus == SUCESS_STATUS);

		assertNotNull( aPool.getItem());
		assertNull( aPool.getItem( 100));
	}

	public void testPoolInterrupt() throws InterruptedException
	{
		TestPool aPool = new TestPool( 3);
		TestThread aTestThread = new TestThread( aPool, 3, true, 0);
		Object anObject = aPool.getItem();

		_testThreadStatus = NOT_STARTED_STATUS;
		aTestThread.start();

		while (_testThreadStatus == NOT_STARTED_STATUS)
		{
			Thread.sleep( 10);
		}
		assertTrue( _testThreadStatus == STARTED_STATUS);

		aTestThread.interrupt();
		while (_testThreadStatus == STARTED_STATUS)
		{
			Thread.sleep( 10);
		}
		assertTrue( _testThreadStatus == INTERRUPTED_STATUS);

	}

	private class TestPool extends PXPool
	{
		int idCounter = 0;

		private TestPool(int count)
		{
			super( count);
		}

		protected Object createObject()
		{
			LOG.info( "creating: " + idCounter);

			return Integer.toString( idCounter++);
		}

	}

	private class TestThread extends Thread
	{

		private PXPool _pool;

		private int _acquisitionCount;

		private boolean _block;

		private long _timeout;

		public TestThread(
			PXPool pool,
			int acquisitionCount,
			boolean block,
			long timeout)
		{
			_pool = pool;
			_acquisitionCount = acquisitionCount;
			_block = block;
			_timeout = timeout;
		}

		public void run()
		{
			try
			{
				PXPoolTestCase.this._testThreadStatus = STARTED_STATUS;

				if (_block)
				{
					Object[] someItems = _pool.getItems( _acquisitionCount);
					if ((someItems != null)
						&& (someItems.length == _acquisitionCount))
					{
						PXPoolTestCase.this._testThreadStatus = SUCESS_STATUS;
					}
					else
					{
						PXPoolTestCase.this._testThreadStatus = FAILURE_STATUS;
					}
				}
				else
				{
					Object[] someItems = _pool.getItems( _acquisitionCount, _timeout);
					if ((someItems != null)
						&& (someItems.length == _acquisitionCount))
					{
						PXPoolTestCase.this._testThreadStatus = SUCESS_STATUS;
					}
					else
					{
						PXPoolTestCase.this._testThreadStatus = FAILURE_STATUS;
					}
				}
			}
			catch (InterruptedException anException)
			{
				PXPoolTestCase.this._testThreadStatus = INTERRUPTED_STATUS;
			}
			catch (Exception anException)
			{
				PXPoolTestCase.this._testThreadStatus = FAILURE_STATUS;

				fail( anException.toString());
			}
		}
	}

}