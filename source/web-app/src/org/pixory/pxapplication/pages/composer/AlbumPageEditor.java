// $Id: AlbumPageEditor.java,v 1.1 2004/11/23 04:10:20 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IPropertySelectionModel;
import org.apache.tapestry.form.StringPropertySelectionModel;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPhoto;

public class AlbumPageEditor extends PhotoComposerPage
{
	private static final Log LOG = LogFactory.getLog( AlbumPageEditor.class);

	private String _selectedPage;
	private IPropertySelectionModel _pageModel;

	public IPropertySelectionModel getPageModel()
	{
		if (_pageModel == null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();
			if (anAlbumContent != null)
			{
				String[] somePageNumbers = new String[anAlbumContent.getPhotoCount()];
				for (int i = 0; i < anAlbumContent.getPhotoCount(); i++)
				{
					somePageNumbers[i] = String.valueOf( i + 1);
				}
				_pageModel = new StringPropertySelectionModel( somePageNumbers);
			}
		}
		return _pageModel;
	}

	/**
	 * this is driven by pageSelection input form element
	 */
	public String getSelectedPage()
	{
		return String.valueOf( this.getPageNumber() + 1);
	}

	/**
	 * this is driven by pageSelection input form element
	 */
	public void setSelectedPage(String selectedPage)
	{
		PXAlbumContent anAlbum = this.getAlbumContent();
		PXPhoto aPhoto = this.getPhoto();

		if ((selectedPage != null) && (anAlbum != null) && (aPhoto != null))
		{
			try
			{
				int aSelectedPageIndex = Integer.parseInt( selectedPage) - 1;

				anAlbum.movePhoto( aPhoto, aSelectedPageIndex);
				// N.B. we don't have to do anything to the Navigator because
				// the selection is the same
			}
			catch (Exception anException)
			{
				LOG.debug( anException);
			}
		}
	}

	public void detach()
	{
		_selectedPage = null;
		_pageModel = null;

		super.detach();
	}
}