// $Id: PXLockManagerTestCase.java,v 1.1 2004/11/23 03:47:12 jpanico Exp $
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

public class PXLockManagerTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXLockManagerTestCase.class);

	private static final String TEST_KEY = "test";

	private PXLockManager _lockManager = new PXLockManager();

	public PXLockManagerTestCase(String name)
	{
		super( name);
	}

	public void testLockManager() throws InterruptedException
	{
		assertTrue( _lockManager.tryLock( TEST_KEY));
		assertTrue( _lockManager.unlock( TEST_KEY));

		assertTrue( _lockManager.lock( TEST_KEY, PXLockManager.TIMEOUT_NONE));
		assertTrue( _lockManager.unlock( TEST_KEY));

		try
		{
			_lockManager.unlock( TEST_KEY);
			fail( "expecting IllegalArgumentException");
		}
		catch (IllegalArgumentException e)
		{
		}

		BlockingTestThread aTestThread = new BlockingTestThread(
			PXLockManager.TIMEOUT_NONE);

		aTestThread.start();
		Thread.yield();
		Thread.sleep( 100);

		assertTrue( !aTestThread.isAlive());
		assertTrue( _lockManager.tryLock( TEST_KEY));
		assertTrue( _lockManager.unlock( TEST_KEY));

		assertTrue( _lockManager.tryLock( TEST_KEY));

		aTestThread = new BlockingTestThread( PXLockManager.TIMEOUT_NONE);
		aTestThread.start();
		Thread.yield();
		Thread.sleep( 100);
		// he's blocked
		assertTrue( aTestThread.isAlive());

		assertTrue( _lockManager.unlock( TEST_KEY));
		Thread.yield();
		Thread.sleep( 200);
		assertTrue( !aTestThread.isAlive());

		assertTrue( _lockManager.tryLock( TEST_KEY));

		NonBlockingTestThread anNBTestThread = new NonBlockingTestThread();
		anNBTestThread.start();
		Thread.yield();
		Thread.sleep( 100);
		assertTrue( !aTestThread.isAlive());
		assertTrue( _lockManager.unlock( TEST_KEY));

		// test the timeout
		assertTrue( _lockManager.tryLock( TEST_KEY));
		aTestThread = new BlockingTestThread( 100);
		aTestThread.start();
		Thread.yield();
		Thread.sleep( 500);
		assertTrue( !aTestThread.isAlive());
		assertTrue( _lockManager.unlock( TEST_KEY));

		LockHoldingThread aLHThread = new LockHoldingThread();
		aLHThread.start();
		while (aLHThread.isAlive())
		{
			Thread.yield();
			Thread.sleep( 100);
		}
		// ok, he should be dead by now
		assertTrue( _lockManager.tryLock( TEST_KEY));
		assertTrue( _lockManager.unlock( TEST_KEY));

	}

	private class BlockingTestThread extends Thread
	{

		private long _timeout;

		public BlockingTestThread(long timeout)
		{
			_timeout = timeout;
		}

		public void run()
		{
			try
			{
				boolean aHasLock = _lockManager.lock( TEST_KEY, _timeout);

				if (aHasLock)
				{
					_lockManager.unlock( TEST_KEY);
				}
			}
			catch (Exception anException)
			{
				fail( anException.toString());
			}
		}
	}

	private class NonBlockingTestThread extends Thread
	{

		public void run()
		{
			try
			{

				boolean aHasLock = _lockManager.tryLock( TEST_KEY);

				if (aHasLock)
				{
					_lockManager.unlock( TEST_KEY);
				}
			}
			catch (Exception anException)
			{
				fail( anException.toString());
			}
		}
	}

	private class LockHoldingThread extends Thread
	{

		public void run()
		{
			try
			{
				_lockManager.lock( TEST_KEY, PXLockManager.TIMEOUT_NONE);

			}
			catch (Exception anException)
			{
				fail( anException.toString());
			}
		}
	}
}