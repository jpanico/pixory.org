// $Id: Sharing.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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
import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXShare;

import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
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
			String targetPath = PXNavigator.getTargetPathForFilePath( filePath);
			PXNavigator navigator = this.getNavigator();

			navigator.selectNodeAtPath( PXNavigationTree.PHOTOS_ROOT_NODE_NAME
				+ PXNavigationNode.PATH_SEPARATOR
				+ PXNavigationTree.BYALBUM_NODE_NAME
				+ PXNavigationNode.PATH_SEPARATOR
				+ PXNavigationTree.SHARING_NODE_NAME, targetPath, cycle_);
		}
	}

	public void selectContact(IRequestCycle cycle_)
	{
		LOG.debug( "row: " + _tableRow);
		PXIdentity contact = _tableRow.getSharee();
		String contactName = contact.getName();

		if (contactName != null)
		{
			String navigationPath = null;
			String targetPath = null;

			if (contact instanceof PXPerson)
			{
				navigationPath = PXNavigationTree.CONTACTS_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.INDIVIDUALS_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.SHARING_NODE_NAME;

				targetPath = PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY
					+ PXNavigator.TARGET_PATH_DELIMETER + contactName;
			}
			else if (contact instanceof PXGroup)
			{
				navigationPath = PXNavigationTree.CONTACTS_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.GROUPS_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.SHARING_NODE_NAME;

				targetPath = PXNavigationTree.GROUPS_PATH_ROOT_LABEL_KEY
					+ PXNavigator.TARGET_PATH_DELIMETER + contactName;
			}

			PXNavigator navigator = this.getNavigator();

			navigator.selectNodeAtPath( navigationPath, targetPath, cycle_);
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