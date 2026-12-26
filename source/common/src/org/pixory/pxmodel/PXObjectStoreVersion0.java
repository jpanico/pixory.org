// $Id: PXObjectStoreVersion0.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.Arrays;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * The first version of the db, where there is only PXAlbumFace persistent class
 * and no PXSystem yet.
 */
public class PXObjectStoreVersion0 extends PXObjectStoreVersion
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreVersion0.class);

	private static PXObjectStoreVersion0 _instance = new PXObjectStoreVersion0();

	private List _addedPersistentClasses = Arrays.asList( new Object[] { PXAlbumFace.class });

	private PXObjectStoreVersion0()
	{
	}

	public static PXObjectStoreVersion0 getInstance()
	{
		return _instance;
	}

	List getAddedPersistentClasses()
	{
		return _addedPersistentClasses;
	}

}