// $Id: PXImageBufferPool.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pximage;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.concurrent.PXPool;

public class PXImageBufferPool extends PXPool
{
	private static final Log LOG = LogFactory.getLog( PXImageBufferPool.class);

	public static final int POOL_SIZE = 2;
	public static final int BUFFER_SIZE = 2000;
	public static final int MAX_FAMILIES_PER_BUFFER = 2;

	public static final PXImageBufferPool _instance = new PXImageBufferPool();

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------
	private PXImageBufferPool()
	{
		super( POOL_SIZE);
	}

	public static PXImageBufferPool getInstance()
	{
		return _instance;
	}

	/**
	 * this is here for pretty naming and typing only
	 */
	public PXBufferedImageSet[] getBuffers(int count, long timeout)
		throws InterruptedException
	{
		PXBufferedImageSet[] getBuffers = null;
		Object[] someBuffers = super.getItems( count, timeout);

		if (someBuffers != null)
		{
			getBuffers = new PXBufferedImageSet[someBuffers.length];
			System.arraycopy( someBuffers, 0, getBuffers, 0, someBuffers.length);
			someBuffers = null;
		}
		return getBuffers;
	}

	public boolean returnBuffers(PXBufferedImageSet[] buffers)
	{
		return super.returnItems( buffers);
	}

	/**
	 * template method that subclasses override to provide the objects for the
	 * pool via lazy creation
	 *  
	 */
	protected Object createObject()
	{
		return new PXBufferedImageSet( MAX_FAMILIES_PER_BUFFER, BUFFER_SIZE);
	}

}