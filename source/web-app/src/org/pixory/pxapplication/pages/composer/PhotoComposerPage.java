// $Id: PhotoComposerPage.java,v 1.5 2004/11/17 21:52:23 jpanico Exp $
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

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxtapestry.PXListTraversorDelegate;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXFileFilters;
import org.pixory.pxmodel.PXPhoto;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.pages.viewer.AlbumPage;
import org.pixory.pxapplication.pages.viewer.ViewerAlbumPage;

/**
 * pages where the navigational target is a PXPhoto
 */
public abstract class PhotoComposerPage extends AlbumComposerPage implements
	PXListTraversorDelegate
{
	private static final Log LOG = LogFactory.getLog( PhotoComposerPage.class);

	/**
	 * css class
	 */
	private static final String NORMAL_IMAGE_TABLE_CLASS = "image_table";
	private static final String PRIVATE_IMAGE_TABLE_CLASS = "private_image_table";

	private PXImage _pageImage;
	private boolean _hasCheckedPageImage;

	protected void firePageBeginRender()
	{
		// the rotation can change between the rewind and the final
		// redner, which would change this var
		_pageImage = null;
		_hasCheckedPageImage = false;

		super.firePageBeginRender();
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
	 * current targetPath. leaves the navigationNodePath same
	 */
	protected void selectPhotoInNavigator(String photoName, IRequestCycle cycle)
	{
		PXNavigator aNavigator = this.getNavigator();

		if (aNavigator != null)
		{
			String anOldTargetPath = aNavigator.getCurrentTargetPath();
			String aNavigationNodePath = aNavigator.getCurrentNavigationNodePath();
			String aNewTargetPath = PXPathUtility.pathByReplacingLastPathComponent(
				anOldTargetPath,
				photoName,
				PXNavigator.TARGET_PATH_DELIMETER);

			aNavigator.selectNodeAtPath(
				aNavigationNodePath,
				aNewTargetPath,
				cycle);
		}
	}

	/**
	 * extend the super implementation to recover gracefully from user
	 * shenannigans on the filesystem
	 */
	public void validate(IRequestCycle cycle)
	{
		super.validate( cycle);

		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			PXFilePath aCurrentFilePath = aVisit.getCurrentPathUnderAlbums();

			LOG.debug( "validating aCurrentFilePath: " + aCurrentFilePath);

			if (aCurrentFilePath != null)
			{
				FileFilter anImageFileFilter = PXFileFilters.getPXImageFileFilter();
				// the photo path disappeared, so deal with it
				if (!aCurrentFilePath.isAcceptedBy( anImageFileFilter))
				{
					LOG.debug( "aCurrentFilePath is not accepted by ImageFileFilter");

					PXFilePath aNewFilePath = null;
					String aNewNodePath = null;
					PXFilePath aImageRootPath = PXApplication.getApplication().getConfiguration().getImageRoot();

					LOG.debug( "checking whether aCurrentFilePath is under aImageRootPath: "
						+ aImageRootPath);

					// is the current path *below* the image root?
					if (aCurrentFilePath.isParent( aImageRootPath))
					{
						// try the parent out
						PXFilePath aParentPath = aCurrentFilePath.getParent();
						if (aParentPath != null)
						{
							FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();

							if (aParentPath.isAcceptedBy( anAlbumFileFilter))
							{
								aNewFilePath = aParentPath;
								aNewNodePath = "Photos.By Album.Lightbox";
							}
						}
					}

					// ok, if still couldn't figure out a decent place to go, fall
					// back
					//to the image root-- it's good enough for M$ ;)
					if ((aNewFilePath == null) && (aImageRootPath != null))
					{
						aNewFilePath = aImageRootPath;
						aNewNodePath = PXNavigationTree.PHOTOS_ROOT_NODE_NAME
							+ PXNavigationNode.PATH_SEPARATOR
							+ PXNavigationTree.BYALBUM_NODE_NAME;
					}

					if ((aNewFilePath != null) && (aNewNodePath != null))
					{
						String aMessage = "Album path is no longer valid. Redirecting to path: "
							+ aNewFilePath.getNativePath();

						String aNewTargetPath = PXNavigator.getTargetPathForFilePath( aNewFilePath);
						PXNavigator aNavigator = this.getNavigator();

						aNavigator.redirectToNodeAtPath(
							aNewNodePath,
							aNewTargetPath,
							aMessage,
							cycle);
					}
				}
			}
			// this shouldn't really be possible
			else
			{
				LOG.warn( "aCurrentPath is *null*");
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