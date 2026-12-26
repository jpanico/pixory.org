// $Id: PXListUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXListUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXListUtility.class);

	private PXListUtility()
	{
	}

	/**
	 * 
	 * @return true if target is a sublist of the source; equality is considered
	 *         a sublist.
	 */
	public static boolean isSubList(List source, List target)
	{
		boolean isSubList = false;

		if ((source != null) && (target != null))
		{
			int aTargetSize = target.size();
			int aSourceSize = source.size();

			if (aTargetSize <= aSourceSize)
			{
				int i = 0;
				for (; i < aTargetSize; i++)
				{
					boolean anEquals = false;
					Object aSourceElement = source.get( i);
					Object aTargetElement = target.get( i);

					if (aSourceElement != null)
					{
						if (aTargetElement != null)
						{
							if (aSourceElement.equals( aTargetElement))
							{
								anEquals = true;
							}
						}
					}
					else
					{
						if (aTargetElement == null)
						{
							anEquals = true;
						}
					}

					if (!anEquals)
					{
						break;
					}
				}

				if (i == aTargetSize)
				{
					isSubList = true;
				}
			}
		}
		return isSubList;
	}

	/**
	 * @throws IllegalArgumentException
	 *            if one of the arguments is not a sublist of the other.
	 */
	public static List getDifference(List source, List target)
	{
		List getDifference = null;
		List aSubList = null;
		List aSuperList = null;

		if (isSubList( source, target))
		{
			aSubList = target;
			aSuperList = source;
		}
		else if (isSubList( target, source))
		{
			aSubList = source;
			aSuperList = target;
		}

		if (aSubList != null)
		{
			int aSubSize = aSubList.size();
			int aSuperSize = aSuperList.size();

			if (aSuperSize > aSubSize)
			{
				getDifference = new ArrayList( aSuperSize - aSubSize);
				for (int i = aSubSize; i < aSuperSize; i++)
				{
					getDifference.add( aSuperList.get( i));
				}
			}
		}
		else
		{
			String aMessage = "One argument must be a subList of the other";
			throw new IllegalArgumentException( aMessage);
		}

		return getDifference;
	}

	public static Object getLast(List target_)
	{
		Object getLast = null;

		if (target_ != null)
		{
			int targetSize = target_.size();
			if (targetSize > 0)
			{
				getLast = target_.get( targetSize - 1);
			}
		}
		return getLast;
	}

	/**
	 * add toAdd_ to the target_ List if it is not already in that List.
	 * 
	 * @return if and only if toAdd_ was added to target_
	 */
	public static boolean addUnique(List target_, Object toAdd_)
	{
		boolean addUnique = false;

		if (target_ != null)
		{
			if (!target_.contains( toAdd_))
			{
				addUnique = target_.add( toAdd_);
			}
		}
		return addUnique;
	}
}