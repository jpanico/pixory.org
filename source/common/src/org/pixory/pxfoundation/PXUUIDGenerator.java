// $Id: PXUUIDGenerator.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.net.InetAddress;

import net.sf.hibernate.id.UUIDHexGenerator;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * N.B. this is stolen directly from Hibernate
 * 
 * The base class for ID generators that use a UUID algorithm. This class
 * implements the algorithm, subclasses define the ID format.
 * 
 * @see UUIDHexGenerator
 */

public abstract class PXUUIDGenerator extends Object
{
	private static final Log LOG = LogFactory.getLog( PXUUIDGenerator.class);

	private static final int jvm = (int) (System.currentTimeMillis() >>> 8);
	private static int ip;

	private static short counter = (short) 0;

	static
	{

		try
		{
			ip = toInt( InetAddress.getLocalHost().getAddress());
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
			ip = 0;
		}
	}

	protected PXUUIDGenerator()
	{
	}

	/**
	 * Unique across JVMs on this machine (unless they load this class in the
	 * same quater second - very unlikely)
	 */
	protected int getJVM()
	{
		return jvm;
	}

	/**
	 * Unique in a millisecond for this JVM instance (unless there are >
	 * Short.MAX_VALUE instances created in a millisecond)
	 */
	protected short getCount()
	{
		synchronized (PXUUIDGenerator.class)
		{
			if (counter < 0)
			{
				counter = 0;
			}
			return counter++;
		}
	}

	/**
	 * Unique in a local network
	 */
	protected int getIP()
	{
		return ip;
	}

	/**
	 * Unique down to millisecond
	 */
	protected short getHiTime()
	{
		return (short) (System.currentTimeMillis() >>> 32);
	}

	protected int getLoTime()
	{
		return (int) System.currentTimeMillis();
	}

	private static int toInt(byte[] bytes)
	{
		int result = 0;
		for (int i = 0; i < 4; i++)
		{
			result = (result << 8) - Byte.MIN_VALUE + (int) bytes[i];
		}
		return result;
	}

}