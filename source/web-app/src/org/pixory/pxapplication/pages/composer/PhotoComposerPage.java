// $Id: PhotoComposerPage.java,v 1.4 2005/02/05 02:29:40 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.io.FileFilter;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxtapestry.PXListTraversorDelegate;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXFileFilters;
import org.pixory.pxmodel.PXPhoto;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.pages.viewer.AlbumPage;
import org.pixory.pxapplication.pages.viewer.ViewerAlbumPage;

/**
 * pages where the navigational target is a PXPhoto
 */
public abstract class PhotoComposerPage extends AlbumComposerPage implements
	PXListTraversorDelegate, PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( PhotoComposerPage.class);

	/**
	 * css class
	 */
	private static final String NORMAL_IMAGE_TABLE_CLASS = "image_table";
	private static final String PRIVATE_IMAGE_TABLE_CLASS = "private_image_table";

	private PXImage _pageImage;
	private boolean _hasCheckedPageImage;

	public void pageBeginRender(PageEvent event_)
	{
		// the rotation can change between the rewind and the final
		// redner, which would change this var
		_pageImage = null;
		_hasCheckedPageImage = false;
	}

	/**
	 * override the super implementation
	 */
	public PXFilePath getAlbumFilePath()
	{
		PXFilePath getAlbumFilePath = null;
		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			PXFilePath aPhotoPath = aVisit.getCurrentPathUnderAlbums();

			LOG.debug( "aPhotoPath: " + aPhotoPath);

			if (aPhotoPath != null)
			{
				getAlbumFilePath = aPhotoPath.pathByRemovingLastPathElement();
			}

			LOG.debug( "getAlbumFilePath: " + getAlbumFilePath);
		}
		return getAlbumFilePath;
	}

	public String getPhotoName()
	{
		String getPhotoName = null;
		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			PXFilePath aPhotoPath = aVisit.getCurrentPathUnderAlbums();
			if (aPhotoPath != null)
			{
				getPhotoName = aPhotoPath.getLastPathElement();
			}
		}

		return getPhotoName;
	}

	public String getAlbumPageUrl()
	{
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		PXPhoto aPhoto = this.getPhoto();

		return ViewerAlbumPage.getUrlForPage(
			AlbumPage.PAGE_NAME,
			anAlbumContent,
			aPhoto,
			this.getRequestCycle());
	}

	public PXPhoto getPhoto()
	{
		PXPhoto getPhoto = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		String aPhotoName = this.getPhotoName();

		if ((anAlbumContent != null) && (aPhotoName != null))
		{
			getPhoto = anAlbumContent.getPhotoNamed( aPhotoName);
		}

		return getPhoto;
	}

	protected int getPageNumber()
	{
		int getPageNumber = -1;
		PXPhoto aPhoto = this.getPhoto();

		if (aPhoto != null)
		{
			getPageNumber = aPhoto.getPageNumber();
		}
		return getPageNumber;
	}

	public boolean getPhotoIsPrivate()
	{
		boolean getPhotoIsPrivate = false;
		PXPhoto aPhoto = this.getPhoto();

		if (aPhoto != null)
		{
			getPhotoIsPrivate = aPhoto.getIsPrivateValue();
		}
		return getPhotoIsPrivate;
	}

	public String getImageTableCssClass()
	{
		String getImageTableCssClass = NORMAL_IMAGE_TABLE_CLASS;

		if (this.getPhotoIsPrivate())
		{
			getImageTableCssClass = PRIVATE_IMAGE_TABLE_CLASS;
		}
		return getImageTableCssClass;
	}

	public PXImage getPageImage()
	{
		if ((_pageImage == null) && (_hasCheckedPageImage == false))
		{
			try
			{
				PXPhoto aPhoto = this.getPhoto();

				if (aPhoto != null)
				{
					_pageImage = aPhoto.getThumbnail( PXApplicationConstants.ALBUM_PAGE_EDITOR_IMAGE_SIZE);
				}
			}
			catch (Exception anException)
			{
				LOG.debug( anException);
			}

			_hasCheckedPageImage = true;
		}
		return _pageImage;
	}

	public String getImageFileName()
	{
		String getImageFileName = null;
		PXPhoto aPhoto = this.getPhoto();

		if (aPhoto != null)
		{
			getImageFileName = aPhoto.getName();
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

	public PXListTraversorDelegate getTraversorDelegate()
	{
		return this;
	}

	/**
	 * PXCollectionTraversorDelegate method
	 */
	public int getSize()
	{
		int getCount = 0;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			getCount = anAlbumContent.getPhotoCount();
		}
		return getCount;
	}

	/**
	 * PXCollectionTraversorDelegate method
	 */
	public int getSelectionIndex()
	{
		return this.getPageNumber();
	}

	/**
	 * PXCollectionTraversorDelegate method
	 */
	public void setSelectionIndex(int index, IRequestCycle cycle)
	{
		PXAlbumContent anAlbum = this.getAlbumContent();

		if (anAlbum != null)
		{
			PXPhoto aNewPhoto = anAlbum.getPhotoAt( index);

			if (aNewPhoto != null)
			{
				String aNewPhotoName = aNewPhoto.getName();

				this.selectPhotoInNavigator( aNewPhotoName, cycle);
			}

			PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

			aVisit.setLightboxSelectionIndex( index);
		}
	}

	/**
	 * PXCollectionTraversorDelegate method
	 */
	public int getTraversalBatchSize()
	{
		return 1;
	}

	/**
	 * changes the targetPath to supplied photoName, in the same album as the
	 * current targetPath. uses same page
	 */
	protected void selectPhotoInNavigator(String photoName_, IRequestCycle cycle_)
	{
		PXNavigator navigator = this.getNavigator();
		PXFilePath oldPhotoPath = navigator.getPathUnderImageRoot();
		PXFilePath newPhotoPath = oldPhotoPath.pathByReplacingLastPathElement(photoName_);
		String currentPage = navigator.getCurrentPage();
		
		navigator.selectSubjectAndPage(newPhotoPath, currentPage, cycle_);
	}

	/**
	 * extend the super implementation to recover gracefully from user
	 * shenannigans on the filesystem
	 */
	public void validate(IRequestCycle cycle_)
	{
		super.validate( cycle_);

		PXComposerVisit visit = (PXComposerVisit) this.getVisit();

		if (visit != null)
		{
			PXFilePath currentFilePath = visit.getCurrentPathUnderAlbums();

			LOG.debug( "validating aCurrentFilePath: " + currentFilePath);

			if (currentFilePath != null)
			{
				PXFilePath newFilePath = null;
				PXFilePath imageRootPath = PXApplication.getApplication().getConfiguration().getImageRoot();

				LOG.debug( "imageRootPath: " + imageRootPath);
				// make sure currentPath is still under the imageRoot
				if (currentFilePath.isSubPath( imageRootPath))
				{
					FileFilter imageFileFilter = PXFileFilters.getPXImageFileFilter();

					if (!currentFilePath.isAcceptedBy( imageFileFilter))
					{
						LOG.info( "current path is not an image");

						// try the parent out
						PXFilePath parentPath = currentFilePath.getParent();
						FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();

						if (parentPath.isSubPath( imageRootPath)
							&& (parentPath.isAcceptedBy( anAlbumFileFilter)))
						{
							newFilePath = parentPath;
						}
						else
						{
							newFilePath = imageRootPath;
						}
					}
				}
				else
				{
					LOG.info("current path is not under image root");
					newFilePath = imageRootPath;
				}
				
				if (newFilePath != null)
				{
					String message = "Album path is no longer valid. Redirecting to path: "
						+ newFilePath.getNativePath();
					PXNavigator navigator = this.getNavigator();
					
					navigator.selectSubject(newFilePath, cycle_);
				}
			}
			// this shouldn't really be possible
			else
			{
				LOG.warn( "currentPath is *null*");
			}
		}
	}

	/**
	 * this listener method is triggered by a button press/link follow by the
	 * user
	 */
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
				LOG.debug( anException);
			}
		}
	}

	public void detach()
	{
		if (_pageImage != null)
		{
			_pageImage.close();
			_pageImage = null;
		}
		_hasCheckedPageImage = false;

		super.detach();
	}
}