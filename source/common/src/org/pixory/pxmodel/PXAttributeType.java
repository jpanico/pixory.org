// $Id: PXAttributeType.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
package org.pixory.pxmodel;

import java.util.Date;

import net.sf.hibernate.PersistentEnum;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A typesafe enum used to tell what type an Attribute may hold Attribute are
 * mono-typed This pattern is a Hibernate recognized value type
 */
public class PXAttributeType extends Object implements PersistentEnum
{
	private static final Log LOG = LogFactory.getLog( PXAttributeType.class);

	private static final int STRING_CODE = 0;
	private static final int BOOLEAN_CODE = 1;
	private static final int INT_CODE = 2;
	private static final int FLOAT_CODE = 3;
	private static final int DATE_CODE = 4;

	public static final PXAttributeType STRING = new PXAttributeType(
		STRING_CODE);
	public static final PXAttributeType BOOLEAN = new PXAttributeType(
		BOOLEAN_CODE);
	public static final PXAttributeType INT = new PXAttributeType( INT_CODE);
	public static final PXAttributeType FLOAT = new PXAttributeType( FLOAT_CODE);
	public static final PXAttributeType DATE = new PXAttributeType( DATE_CODE);

	private final int _code; //identifier

	private PXAttributeType(int code)
	{
		_code = code;
	}

	public static PXAttributeType fromInt(int code)
	{
		PXAttributeType fromInt = null;

		switch (code)
		{
			case STRING_CODE:
				fromInt = STRING;
			break;
			case BOOLEAN_CODE:
				fromInt = BOOLEAN;
			break;
			case INT_CODE:
				fromInt = INT;
			break;
			case FLOAT_CODE:
				fromInt = FLOAT;
			break;
			case DATE_CODE:
				fromInt = DATE;
			break;
			default:
				throw new RuntimeException( "Unknown PXAttributeType code: " + code);
		}

		return fromInt;
	}

	public int toInt()
	{
		return _code;
	}

	/**
	 * dynamic type checking of arguments; we leave the door open for possibility
	 * of later coercions
	 * 
	 * @return
	 */
	public boolean acceptsObject(Object object)
	{
		boolean acceptsObject = false;

		if (object != null)
		{
			switch (_code)
			{
				case STRING_CODE:
					if (object instanceof String)
						;
					{
						acceptsObject = true;
					}
				break;
				case BOOLEAN_CODE:
					if (object instanceof Boolean)
						;
					{
						acceptsObject = true;
					}
				break;
				case INT_CODE:
					if (object instanceof Integer)
						;
					{
						acceptsObject = true;
					}
				break;
				case FLOAT_CODE:
					if (object instanceof Float)
						;
					{
						acceptsObject = true;
					}
				break;
				case DATE_CODE:
					if (object instanceof Date)
						;
					{
						acceptsObject = true;
					}
				break;
				default:
					throw new RuntimeException( "Unknown PXAttributeType code: "
						+ _code);
			}
		}
		else
		{
			acceptsObject = true;
		}

		return acceptsObject;
	}
}