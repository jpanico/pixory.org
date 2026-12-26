// $Id: PXSemaphore.java,v 1.1 2004/11/23 03:47:12 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * variation on the theme from "Concurrent Programming in Java, 2nd edition Doug
 * Lea
 * 
 * the semantic here is a little different, because here there is a total (max)
 * number of permits which is constant over the lifetime of the Semaphore
 * 
 * N.B. internally, atomically acquires all requested permits in a single block,
 * rather than nibbling away in smaller increments. This should be less deadlock
 * prone
 *  
 */
public class PXSemaphore extends Object
{
	private static final Log LOG = LogFactory.getLog( PXSemaphore.class);

	protected long _currentPermits; // current number of available permits

	protected long _totalPermits; // the full number of permits

	public PXSemaphore(long permits)
	{
		if (permits > 0)
		{
			_totalPermits = permits;
			_currentPermits = _totalPermits;
		}
		else
		{
			String aMessage = "permits must be > 0";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public synchronized void release(int releaseCount)
	{
		if ((releaseCount > 0)
			&& ((releaseCount + _currentPermits) <= _totalPermits))
		{
			_currentPermits += releaseCount;
			notify();
		}
		else
		{
			LOG.warn( "attempt to release invalid number of permits");
		}
	}

	public void acquire(int acquisitionCount) throws InterruptedException
	{
		if ((acquisitionCount > 0) && (acquisitionCount <= _totalPermits))
		{
			if (Thread.interrupted())
			{
				throw new InterruptedException();
			}

			synchronized (this)
			{
				try
				{
					while (_currentPermits < acquisitionCount)
					{
						wait();
					}
					_currentPermits -= acquisitionCount;
				}
				catch (InterruptedException ie)
				{
					notify();
					throw ie;
				}
			}
		}
		else
		{
			LOG.warn( "attempt to acquire invalid number of permits");
		}
	}

	public boolean attempt(int acquisitionCount, long msecs)
		throws InterruptedException
	{
		if ((acquisitionCount > 0) && (acquisitionCount <= _totalPermits))
		{
			if (Thread.interrupted())
			{
				throw new InterruptedException();
			}

			synchronized (this)
			{
				if (_currentPermits >= acquisitionCount)
				{ // Same as acquire but messier
					_currentPermits -= acquisitionCount;
					return true;
				}
				else if (msecs <= 0) // avoid timed wait if not needed
				{
					return false;
				}
				else
				{
					try
					{
						long startTime = System.currentTimeMillis();
						long waitTime = msecs;

						for (;;)
						{
							wait( waitTime);
							if (_currentPermits >= acquisitionCount)
							{
								_currentPermits -= acquisitionCount;
								return true;
							}
							else
							{ // Check for time-out
								long now = System.currentTimeMillis();
								waitTime = msecs - (now - startTime);
								if (waitTime <= 0)
									return false;
							}
						}
					}
					catch (InterruptedException ie)
					{
						notify();
						throw ie;
					}
				}
			}
		}
		else
		{
			LOG.warn( "attempt to acquire invalid number of permits");
		}
		return false;
	}
}