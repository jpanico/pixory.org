// $Id: PXRebuildStoreRunner.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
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

package org.pixory.pxapplication.classes;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXJob;

import org.pixory.pxmodel.PXAlbumManager;
import org.pixory.pxmodel.PXObjectStore;

/**
 * we need a class in the View layer to open/close the view for the AlbumManager
 */
public class PXRebuildStoreRunner extends Object
{
	private static final Log LOG = LogFactory.getLog( PXRebuildStoreRunner.class);

	public void rebuildAlbumStore(PXJob.StatusCheck statusCheck)
	{
		PXAlbumManager theAlbumManager = PXAlbumManager.getInstance();

		if (theAlbumManager != null)
		{
			try
			{
				PXObjectStore.getInstance().viewWillOpen();

				theAlbumManager.rebuildAlbumStore( statusCheck);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
			finally
			{
				try
				{
					PXObjectStore.getInstance().viewHasClosed();
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
				}
			}
		}
	}
}