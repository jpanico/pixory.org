// $Id: PXSystem.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * persistent class that contains global attributes of the Pixory system (Meta
 * data). There is only 1 row, so there is 1 and only 1 instance of this class
 */
public class PXSystem extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXSystem.class);

	private Integer _schemaVersion; //persistent
	private Date _creationDate; //persistent
	private Date _schemaUpdateDate; //persistent

	public PXSystem()
	{
		this( null);
	}

	public PXSystem(String id)
	{
		super( id);
	}

	//	====================================================
	//	Instance method(s) Persistent bean properties
	//	----------------------------------------------------

	public Integer getSchemaVersion()
	{
		return _schemaVersion;
	}

	public void setSchemaVersion(Integer schemaVersion)
	{
		_schemaVersion = schemaVersion;
	}

	public Date getSchemaUpdateDate()
	{
		return _schemaUpdateDate;
	}

	public void setSchemaUpdateDate(Date schemaUpdateDate)
	{
		_schemaUpdateDate = schemaUpdateDate;
	}

	public Date getCreationDate()
	{
		return _creationDate;
	}

	public void setCreationDate(Date creationDate)
	{
		_creationDate = creationDate;
	}
}