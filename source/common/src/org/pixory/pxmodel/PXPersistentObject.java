// $Id: PXPersistentObject.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

/**
 * the superclass for all Hibernate persisted objects. Hibernate does not
 * require id to be a visible property, but I make it so because it can be handy
 * to vend these suckers to the control layer
 */
public abstract class PXPersistentObject extends Object
{
	private String _id; //identifier
	private Boolean _isDeleted; //persistent

	public PXPersistentObject(String id)
	{
		this.setId( id);
		this.setIsDeleted( Boolean.FALSE);
	}

	public String getId()
	{
		return _id;
	}

	public void setId(String id)
	{
		_id = id;
	}

	public Boolean getIsDeleted()
	{
		return _isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted)
	{
		_isDeleted = isDeleted;
	}

	/**
	 * N.B. persistent objects without ids can never be equals
	 */
	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object.getClass() == this.getClass())
		{
			PXPersistentObject aPersistentObject = (PXPersistentObject) object;
			String anObjectId = aPersistentObject.getId();
			String thisId = this.getId();

			if ((thisId != null) && (anObjectId != null))
			{
				equals = thisId.equals( anObjectId);
			}
		}
		return equals;
	}

	public int hashCode()
	{
		String theId = this.getId();

		return (theId == null ? super.hashCode() : 37 + theId.hashCode());
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( super.toString());
		toStringBuffer.append( "[");
		toStringBuffer.append( this.getId() + "]");

		return toStringBuffer.toString();
	}
}