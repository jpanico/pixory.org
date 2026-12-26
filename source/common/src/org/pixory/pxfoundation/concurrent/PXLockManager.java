// $Id: PXLockManager.java,v 1.1 2004/11/23 03:47:12 jpanico Exp $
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

import java.util.HashMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

/**
 * manages thread access to external resources. Each external resource is
 * represented by a 'key' (the key can be the resource or just stand in for the
 * resource). Clients request to lock a key. Key comparison is based on
 * equality, not identity. Only 1 Thread at a time may posess the lock for a
 * given key. When a Thread requests the lock for a key that is already locked
 * by another Thread, the requestor blocks until the other thread releases its
 * lock. There is also a non-blocking method-- tryLock(..). Locking is
 * reentrant. The Manager detects dead Threads and releases locks held by those
 * Threads.
 * 
 * N.B. The locking scheme supported by this class is cooperative. Nothing is
 * ever actually locked. Every user of the external resource must first actively
 * acquire a lock from here in order for protection to be afforded.
 * 
 * N.B. This is not a high performance implementation.
 */
public class PXLockManager extends Object
{
	private static final Log LOG = LogFactory.getLog( PXLockManager.class);

	public static final long TIMEOUT_NONE = 0;
	/** in ms */
	private static final int WAIT_SLEEP_TIME = 100;

	private HashMap _lockMap = new HashMap();

	public PXLockManager()
	{
	}

	/** timeout is in ms */
	public boolean lock(Object key, long timeout) throws InterruptedException
	{
		boolean lock = false;

		if (key != null)
		{
			long elapsed = 0;
			while (!(lock = this.tryLock( key)))
			{
				Thread.sleep( WAIT_SLEEP_TIME);
				if (timeout > TIMEOUT_NONE)
				{
					elapsed += WAIT_SLEEP_TIME;
					if (elapsed >= timeout)
					{
						break;
					}
				}
			}
		}
		return lock;
	}

	public synchronized boolean tryLock(Object key)
	{
		boolean tryLock = false;

		if (key != null)
		{
			LockEntry anEntry = (LockEntry) _lockMap.get( key);
			if ((anEntry == null) || (anEntry._owner.isAlive() == false))
			{
				_lockMap.put( key, new LockEntry( Thread.currentThread()));
				tryLock = true;

				if ((anEntry != null) && (anEntry._owner.isAlive() == false))
				{
					LOG.info( "dead Thread detected: " + anEntry._owner);
				}
			}
			else if (anEntry._owner == Thread.currentThread())
			{
				anEntry._count++;
				tryLock = true;
			}
		}
		return tryLock;
	}

	/**
	 * @throws IllegalArgumentException
	 *            if attempt unlock with key you don't own the lock for
	 */
	public synchronized boolean unlock(Object key)
		throws IllegalArgumentException
	{
		boolean unlock = false;

		if (key != null)
		{
			LockEntry anEntry = (LockEntry) _lockMap.get( key);
			if ((anEntry != null) && (anEntry._owner == Thread.currentThread()))
			{
				anEntry._count--;
				if (anEntry._count == 0)
				{
					_lockMap.remove( key);
				}
				unlock = true;
			}
			else
			{
				throw new IllegalArgumentException(
					"attempt by Thread to unlock key it doesn't have locked");
			}
		}
		return unlock;
	}

	public synchronized String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( _lockMap.entrySet());
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	private static final class LockEntry extends Object
	{
		private static final Log LOG = LogFactory.getLog( LockEntry.class);

		protected Thread _owner;
		protected int _count;

		protected LockEntry(Thread owner)
		{
			_owner = owner;
			_count = 1;
		}

		public String toString()
		{
			StringBuffer toStringBuffer = new StringBuffer();

			toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
			toStringBuffer.append( "[");
			toStringBuffer.append( "thread=");
			toStringBuffer.append( _owner);
			toStringBuffer.append( ", count=");
			toStringBuffer.append( _count);
			toStringBuffer.append( "]");

			return toStringBuffer.toString();
		}
	}
}