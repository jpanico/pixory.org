// $Id: PXEmailAddress.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.SZQualifier;

/**
 */
public class PXEmailAddress extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXEmailAddress.class);

	static final SZQualifier PRIMARY_QUALIFIER = new SZQualifier.KeyValue(
		"isPrimary",
		SZQualifier.Equal,
		Boolean.TRUE);

	private String _address; //persistent
	private Boolean _isPrimary;
	private PXPerson _person;

	public PXEmailAddress()
	{
		this( null);
	}

	public PXEmailAddress(String address)
	{
		super( null);

		this.setAddress( address);
		this.setIsPrimary( Boolean.FALSE);
	}

	//	====================================================
	//	Instance method(s) Persistent bean properties
	//	----------------------------------------------------

	public String getAddress()
	{
		return _address;
	}

	public void setAddress(String address)
	{
		_address = address;
	}

	public Boolean getIsPrimary()
	{
		return _isPrimary;
	}

	public void setIsPrimary(Boolean isPrimary)
	{
		_isPrimary = isPrimary;
	}

	public PXPerson getPerson()
	{
		return _person;
	}

	public void setPerson(PXPerson person)
	{
		_person = person;
	}
}