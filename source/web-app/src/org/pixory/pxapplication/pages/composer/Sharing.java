// $Id: Sharing.java,v 1.4 2005/01/17 14:59:31 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.io.File;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXShare;

import org.pixory.pxapplication.PXNavigator;

public class Sharing extends ApplicationComposerPage
{
	private static final Log LOG = LogFactory.getLog( Sharing.class);

	private List _tableRows;
	/**
	 * this guy is pushed-pulled by the Table
	 */
	private PXShare _tableRow;

	public boolean getHasShares()
	{
		boolean getHasShares = false;
		List someRows = this.getTableRows();

		if ((someRows != null) && (someRows.size() > 0))
		{
			getHasShares = true;
		}

		return getHasShares;
	}

	public List getTableRows()
	{
		if (_tableRows == null)
		{
			_tableRows = this.getShares();
		}
		return _tableRows;
	}

	public PXShare getTableRow()
	{
		return _tableRow;
	}

	public void setTableRow(PXShare tableRow)
	{
		_tableRow = tableRow;
	}

	public void selectAlbum(IRequestCycle cycle_)
	{
		LOG.debug( "row: " + _tableRow);

		PXAlbumFace albumFace = _tableRow.getAlbum();
		File albumPath = albumFace.getAlbumPath();

		if (albumPath != null)
		{
			PXFilePath filePath = new PXFilePath( albumPath);
			PXNavigator navigator = this.getNavigator();
			
			navigator.selectSubjectAndPage(filePath, "AlbumSharingEditor", cycle_);
		}
	}

	public void selectContact(IRequestCycle cycle_)
	{
		LOG.debug( "row: " + _tableRow);
		PXIdentity contact = _tableRow.getSharee();
	
		if (contact != null)
		{
			PXNavigator navigator = this.getNavigator();

			navigator.selectSubjectAndPage(contact, "IdentityShares", cycle_);
		}
	}

	private List getShares()
	{
		return PXShare.getEffectiveSharesWithContacts();
	}

	public void detach()
	{
		_tableRows = null;
		_tableRow = null;

		super.detach();
	}
}