// $Id: IdentityShares.java,v 1.6 2004/11/17 21:52:23 jpanico Exp $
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
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

public class IdentityShares extends ApplicationComposerPage
{
	private static final Log LOG = LogFactory.getLog( IdentityShares.class);

	private static final String EVENODD_BEAN_NAME = "rowClass";

	private String _targetPath;
	private String _contactName;
	private PXIdentity _contact;
	/**
	 * this guy is pushed-pulled by the Foreach
	 */
	private Set _rows;
	private PXAlbumFace _row;

	protected void firePageBeginRender()
	{
		_targetPath = null;
		_contactName = null;
		_contact = null;
		_rows = null;
		_row = null;
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();

		super.firePageBeginRender();
	}

	private String getTargetPath()
	{
		if (_targetPath == null)
		{
			PXNavigator aNavigator = this.getNavigator();

			if (aNavigator != null)
			{
				_targetPath = aNavigator.getCurrentTargetPath();
			}
		}
		return _targetPath;
	}

	public String getContactName()
	{
		if (_contactName == null)
		{
			String aTargetPath = this.getTargetPath();
			if (aTargetPath != null)
			{
				_contactName = PXPathUtility.lastPathComponent(
					aTargetPath,
					PXNavigator.TARGET_PATH_DELIMETER);
			}
		}
		return _contactName;
	}

	private PXIdentity getContact()
	{
		if (_contact == null)
		{
			PXPerson anUser = this.getUser();
			String aTargetPath = this.getTargetPath();
			String aContactName = this.getContactName();

			if ((anUser != null) && (aTargetPath != null)
				&& (aContactName != null))
			{
				if (aTargetPath.startsWith( PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY))
				{
					_contact = anUser.getPersonContactForName( aContactName);
				}
				else if (aTargetPath.startsWith( PXNavigationTree.GROUPS_PATH_ROOT_LABEL_KEY))
				{
					_contact = anUser.getGroupContactForName( aContactName);
				}
			}
		}
		return _contact;
	}

	public boolean getHasShares()
	{
		boolean getHasShares = false;
		Set someRows = this.getRows();

		if ((someRows != null) && (someRows.size() > 0))
		{
			getHasShares = true;
		}

		return getHasShares;
	}

	public Set getRows()
	{
		if (_rows == null)
		{
			PXIdentity aContact = this.getContact();
			if (aContact != null)
			{
				_rows = aContact.getToSharedAlbums();
			}
		}
		return _rows;
	}

	public PXAlbumFace getRow()
	{
		return _row;
	}

	public void setRow(PXAlbumFace row)
	{
		_row = row;
	}

	public void selectRow(IRequestCycle cycle)
	{
		LOG.debug( "selecting...");

		if (_row != null)
		{
			File anAlbumPath = _row.getAlbumPath();

			if (anAlbumPath != null)
			{
				PXFilePath aFilePath = new PXFilePath( anAlbumPath);
				String aTargetPath = PXNavigator.getTargetPathForFilePath( aFilePath);
				PXNavigator aNavigator = this.getNavigator();

				aNavigator.selectNodeAtPath( PXNavigationTree.PHOTOS_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.BYALBUM_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.SHARING_NODE_NAME, aTargetPath, cycle);
			}
		}
	}

	private void resetEvenOdd()
	{
		EvenOdd aBean = (EvenOdd) this.getBeans().getBean( EVENODD_BEAN_NAME);
		if (aBean != null)
		{
			aBean.setEven( true);
		}
	}

	public void detach()
	{
		_targetPath = null;
		_contactName = null;
		_contact = null;
		_rows = null;
		_row = null;

		super.detach();
	}
}