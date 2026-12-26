// $Id: SZNull.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
//
//	===========================================================================
//
//	Title: SZNull.java
//	Description: [Description]
//	Author: Raphael Szwarc <zoe_info@mac.com>
//	Creation Date: Sat Sep 08 2001
//	Legal: Copyright (C) 2001 Raphael Szwarc. All Rights Reserved.
//
//	---------------------------------------------------------------------------
//

package org.pixory.pxfoundation;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.io.ObjectStreamException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public final class SZNull extends Object implements Comparable, Externalizable
{
	private static final Log LOG = LogFactory.getLog( SZNull.class);

	//	===========================================================================
	//	Constant(s)
	//	---------------------------------------------------------------------------

	private static final long serialVersionUID = 9144395214029823347L;

	//	===========================================================================
	//	Class variable(s)
	//	---------------------------------------------------------------------------

	private static final SZNull _nullValue = new SZNull();

	//	===========================================================================
	//	Instance variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------

	private SZNull()
	{
		super();
	}

	//	===========================================================================
	//	Class method(s)
	//	---------------------------------------------------------------------------

	public static SZNull nullValue()
	{
		return _nullValue;
	}

	//	===========================================================================
	//	Instance method(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Comparable method(s)
	//	---------------------------------------------------------------------------
	//
	public int compareTo(Object anObject)
	{
		if (SZNull.nullValue() == anObject)
		{
			return 0;
		}

		return 1;
	}

	//	===========================================================================
	//	Externalizable method(s)
	//	---------------------------------------------------------------------------

	public void writeExternal(ObjectOutput anOutputStream) throws IOException
	{
	}

	public void readExternal(ObjectInput anInputStream) throws IOException,
		ClassNotFoundException
	{
	}

	private Object readResolve() throws ObjectStreamException
	{
		return SZNull.nullValue();
	}

}