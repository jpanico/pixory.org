// $Id: PXObjectStoreVersion3.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * This version does not introduce any new classes-- it merely introduces new
 * persistent properties (columns) to the PXAlbumFace entity. Those are:
 * creationDate, lastUpdateDate. Of course, those new properties are not
 * captured here; only in the updated hibernate model.
 */
public class PXObjectStoreVersion3 extends PXObjectStoreVersion
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreVersion3.class);

	private static PXObjectStoreVersion3 _instance = new PXObjectStoreVersion3();

	private PXObjectStoreVersion3()
	{
	}

	public static PXObjectStoreVersion3 getInstance()
	{
		return _instance;
	}

	List getAddedPersistentClasses()
	{
		return null;
	}

}