// $Id: IdentityShares.java,v 1.4 2005/01/18 22:34:28 jpanico Exp $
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
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXIdentity;

import org.pixory.pxapplication.PXNavigator;

public class IdentityShares extends ContactComposerPage implements PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( IdentityShares.class);

	private static final String EVENODD_BEAN_NAME = "rowClass";

	private String _targetPath;
	/**
	 * this guy is pushed-pulled by the Foreach
	 */
	private Set _rows;
	private PXAlbumFace _row;

	public void pageBeginRender(PageEvent event_)
	{
		_targetPath = null;
		_rows = null;
		_row = null;
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();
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

	public void selectRow(IRequestCycle cycle_)
	{
		LOG.debug( "selecting _row: " + _row);

		if (_row != null)
		{
			File albumPath = _row.getAlbumPath();

			if (albumPath != null)
			{
				PXFilePath filePath = new PXFilePath( albumPath);
				PXNavigator navigator = this.getNavigator();
				
				navigator.selectSubjectAndPage( filePath, "AlbumSharingEditor", cycle_);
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
		_rows = null;
		_row = null;

		super.detach();
	}
}