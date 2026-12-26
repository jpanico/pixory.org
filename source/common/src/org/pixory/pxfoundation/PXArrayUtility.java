// $Id: PXArrayUtility.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXArrayUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXArrayUtility.class);

	private PXArrayUtility()
	{
	}

	/**
	 * indexes same as in List.sublist(...), that is toIndex is exclusive
	 */
	public static byte[] subarray(byte[] target_, int fromIndex_, int toIndex_)
	{
		byte[] subarray = null;

		if (target_ != null)
		{
			if ((fromIndex_ >= 0) && (toIndex_ <= target_.length)
				&& (fromIndex_ < toIndex_))
			{
				int length = toIndex_ - fromIndex_;

				subarray = new byte[length];
				System.arraycopy( target_, fromIndex_, subarray, 0, length);
			}
			else
			{
				throw new ArrayIndexOutOfBoundsException( "fromIndex: " + fromIndex_
					+ " toIndex: " + toIndex_);
			}
		}
		return subarray;
	}

	/**
	 * N.B. startIndex is inclusive, BUT endIndex is exclusive
	 */
	public static ArrayList arrayListFromArray(
		Object[] target_,
		int startIndex_,
		int endIndex_)
	{
		ArrayList arrayListFromArray = null;
		if (target_ != null)
		{
			if ((startIndex_ >= 0) && (startIndex_ < endIndex_)
				&& (endIndex_ <= target_.length))
			{
				arrayListFromArray = new ArrayList();
				if (target_.length > 0)
				{
					for (int i = startIndex_; i < endIndex_; i++)
					{
						arrayListFromArray.add( target_[i]);
					}
				}
			}
			else
			{
				throw new ArrayIndexOutOfBoundsException();
			}
		}
		return arrayListFromArray;
	}
}