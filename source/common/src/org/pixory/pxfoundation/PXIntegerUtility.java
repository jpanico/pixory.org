// $Id: PXIntegerUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

public class PXIntegerUtility extends Object
{

	private PXIntegerUtility()
	{
	}

	/*
	 * @return a new Integer that is the result of adding the summand to the
	 * target
	 */
	public static Integer add(Integer target, int summand)
	{
		Integer add = null;

		if (target != null)
		{
			add = new Integer( target.intValue() + summand);
		}
		return add;
	}
}