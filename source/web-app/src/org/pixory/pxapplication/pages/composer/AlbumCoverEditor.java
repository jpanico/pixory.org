// $Id: AlbumCoverEditor.java,v 1.2 2005/01/18 22:34:30 jpanico Exp $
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

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;
import org.apache.tapestry.form.IPropertySelectionModel;
import org.apache.tapestry.form.StringPropertySelectionModel;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPhoto;

import org.pixory.pxapplication.PXApplicationConstants;

public class AlbumCoverEditor extends EditorComposerPage implements PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( AlbumCoverEditor.class);

	private IPropertySelectionModel _pageModel;
	private PXImage _pageImage;
	private boolean _hasCheckedPageImage;

	public void pageBeginRender(PageEvent event_)
	{
		// the _pageImage can change between the rewind and the final
		// render as result of for submission
		_pageImage = null;
		_hasCheckedPageImage = false;
	}

	public IPropertySelectionModel getPageModel()
	{
		if (_pageModel == null)
		{
			String[] somePageNames = null;
			PXAlbumContent anAlbumContent = this.getAlbumContent();
			if (anAlbumContent != null)
			{
				List somePhotos = anAlbumContent.getPhotos();
				if ((somePhotos != null) && (somePhotos.size() > 0))
				{
					somePageNames = new String[somePhotos.size()];
					for (int i = 0; i < somePhotos.size(); i++)
					{
						PXPhoto aPhoto = (PXPhoto) somePhotos.get( i);
						somePageNames[i] = aPhoto.getName();
					}
				}
			}

			if (somePageNames == null)
			{
				somePageNames = new String[0];
			}

			_pageModel = new StringPropertySelectionModel( somePageNames);

		}

		return _pageModel;
	}

	/** this is driven by pageSelection input form element */
	public String getSelectedPage()
	{
		String getSelectedPage = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			getSelectedPage = anAlbumContent.getCoverPhotoName();
		}
		return getSelectedPage;
	}

	/** this is driven by pageSelection input form element */
	public void setSelectedPage(String selectedPage)
	{
		if (selectedPage != null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();
			if (anAlbumContent != null)
			{
				anAlbumContent.setCoverPhotoName( selectedPage);
			}
		}
	}

	public PXImage getPageImage()
	{
		if ((_pageImage == null) && (_hasCheckedPageImage == false))
		{
			try
			{
				PXAlbumContent anAlbumContent = this.getAlbumContent();

				if (anAlbumContent != null)
				{
					PXPhoto aCoverPhoto = anAlbumContent.getCoverPhoto();
					if (aCoverPhoto != null)
					{
						_pageImage = aCoverPhoto.getThumbnail( PXApplicationConstants.ALBUM_COVER_EDITOR_IMAGE_SIZE);
					}
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

			_hasCheckedPageImage = true;
		}
		return _pageImage;
	}

	public String getImageFileName()
	{
		String getImageFileName = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			PXPhoto aCoverPhoto = anAlbumContent.getCoverPhoto();
			if (aCoverPhoto != null)
			{
				getImageFileName = aCoverPhoto.getName();
			}
		}
		return getImageFileName;
	}

	public boolean getHasPageImage()
	{
		boolean getHasPageImage = false;

		if (this.getPageImage() != null)
		{
			getHasPageImage = true;
		}
		return getHasPageImage;
	}

	public void submitForm(IRequestCycle cycle)
	{
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			try
			{
				anAlbumContent.save();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
	}

	public void detach()
	{

		if (_pageImage != null)
		{
			_pageImage.close();
		}

		_pageModel = null;
		_pageImage = null;

		_hasCheckedPageImage = false;

		super.detach();
	}
}