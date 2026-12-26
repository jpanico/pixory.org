// $Id: PXIntegerIterator.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.util.Iterator;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * iterates over an ascending sequence of Integer objects, starting with 0 and
 * up to numValues -1. Useful for some Iterator based traversals, like Tapestry
 * Foreach
 */
public class PXIntegerIterator extends Object implements Iterator
{
	private static final Log LOG = LogFactory.getLog( PXIntegerIterator.class);

	private int _lastValue;
	private int _currentIndex = 0;

	public PXIntegerIterator(int numValues)
	{
		if (numValues >= 0)
		{
			_lastValue = numValues - 1;
		}
		else
		{
			String aMessage = "numValues must be > 0";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public boolean hasNext()
	{
		return (_currentIndex <= _lastValue);
	}

	public Object next()
	{
		return new Integer( _currentIndex++);
	}

	public void remove()
	{
		throw new UnsupportedOperationException();
	}
}