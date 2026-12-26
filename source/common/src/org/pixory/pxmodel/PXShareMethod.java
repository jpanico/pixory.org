// $Id: PXShareMethod.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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
package org.pixory.pxmodel;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

public class PXShareMethod extends PXPersistentObject
{
	public static final PXShareMethod PUBLIC = new PXShareMethod(
		"1",
		"public",
		"with public");
	public static final PXShareMethod URL = new PXShareMethod(
		"2",
		"url",
		"by anonymous URL");
	public static final PXShareMethod LIST = new PXShareMethod(
		"3",
		"list",
		"with listed contacts");
	public static final PXShareMethod PRIVATE = new PXShareMethod(
		"4",
		"private",
		"with no one");

	public static final PXShareMethod[] SHARE_METHODS = {
		PUBLIC,
		URL,
		LIST,
		PRIVATE };

	private String _name; //persistent
	private String _description; // persistent enum

	public PXShareMethod()
	{
		this( null);
	}

	public PXShareMethod(String id)
	{
		this( id, null, null);
	}

	public PXShareMethod(String id, String name, String description)
	{
		super( id);

		this.setName( name);
		this.setDescription( description);
	}

	//	====================================================
	//	 Persistent bean properties
	//	----------------------------------------------------

	public String getName()
	{
		return _name;
	}

	public void setName(String name)
	{
		_name = name;
	}

	public String getDescription()
	{
		return _description;
	}

	public void setDescription(String description)
	{
		_description = description;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	public String toString()
	{
		return this.getName();
	}

	/**
	 * matches the name property
	 */
	public static PXShareMethod fromString(String nameString)
	{
		PXShareMethod fromString = null;

		if (nameString != null)
		{
			for (int i = 0; i < SHARE_METHODS.length; i++)
			{
				if (nameString.equals( SHARE_METHODS[i].toString()))
				{
					fromString = SHARE_METHODS[i];
					break;
				}
			}
		}
		return fromString;
	}
	/**
	 * Equals method compares not on object identity, but on equality of business key
	 * Which is the name in this case.
	 */
	
	public boolean equals(Object other)
	{
	    if ( !(other instanceof PXShareMethod) ) return false;
	        PXShareMethod castOther = (PXShareMethod) other;
	        return new EqualsBuilder()
	            .append(getName() + getIsDeleted(), castOther.getName() + castOther.getIsDeleted())
	            .isEquals();
	    }

	    public int hashCode() {
	        return new HashCodeBuilder()
	            .append(getName() + getIsDeleted())
	            .toHashCode();
	    }
}