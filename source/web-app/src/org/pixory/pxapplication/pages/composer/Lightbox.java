// $Id: Lightbox.java,v 1.1 2004/11/23 04:10:20 jpanico Exp $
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

import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPhoto;
import org.pixory.pxmodel.types.ImageDateSource;
import org.pixory.pxmodel.types.PageOrdering;

import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.pages.viewer.AlbumPage;
import org.pixory.pxapplication.pages.viewer.ViewerAlbumPage;

/**
 * all of the ivars named 'current' are driven by the grid iterator
 */
public class Lightbox extends EditorComposerPage
{
	private static final Log LOG = LogFactory.getLog( Lightbox.class);

	/**
	 * css class
	 */
	private static final String NORMAL_IMAGE_TABLE_CLASS = "image_table";
	private static final String PRIVATE_IMAGE_TABLE_CLASS = "private_image_table";

	private static final String DATE_FROM_FILE_KEY = "date-from-file";
	private static final String DATE_FROM_METADATA_KEY = "date-from-metadata";
	
	private static final String PAGE_ORDERING_FILENAME_KEY = "page-ordering-filename";
	private static final String PAGE_ORDERING_IMAGE_DATE_KEY = "page-ordering-image-date";
	private static final String PAGE_ORDERING_MANUAL_KEY = "page-ordering-manual";

	/**
	 * comes from the visit
	 */
	private int _startIndex = -1;

	/**
	 * driven by the iterator
	 */
	private PXPhoto _currentPhoto;
	private int _currentPageNumber;
	private PXImage _currentThumbnail;
	private boolean _currentCheckedThumbnail = false;
	private int _batchSize = -1;

	/**
	 * lightbox operates on batch boundaries, regardless of current element
	 * (page) selection. So reset start index to point to start of batch that
	 * contains the current element selection
	 */
	protected void firePageBeginRender()
	{
		int aStartIndex = this.getStartIndex();
		if (aStartIndex > 0)
		{
			int aBatchSize = this.getBatchSize();
			if (aBatchSize > 1)
			{
				int aBatchIndex = aStartIndex / aBatchSize;

				aStartIndex = aBatchIndex * aBatchSize;
				this.setStartIndex( aStartIndex);
			}
		}

		super.firePageBeginRender();
	}

	public int getStartIndex()
	{
		if (_startIndex == -1)
		{
			PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

			_startIndex = aVisit.getLightboxSelectionIndex();
		}
		return _startIndex;
	}

	public void setStartIndex(int startIndex)
	{
		_startIndex = startIndex;

		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		aVisit.setLightboxSelectionIndex( _startIndex);
	}

	public int getNumRows()
	{
		return PXApplicationConstants.LIGHTBOX_NUM_ROWS;
	}

	public int getNumColumns()
	{
		return PXApplicationConstants.LIGHTBOX_NUM_COLUMNS;
	}

	public int getBatchSize()
	{
		if (_batchSize == -1)
		{
			_batchSize = this.getNumRows() * this.getNumColumns();
		}
		return _batchSize;
	}

	public PXPhoto getCurrentPhoto()
	{
		return _currentPhoto;
	}

	/** the Grid iterator drives this */
	public void setCurrentPhoto(PXPhoto currentPhoto)
	{
		_currentPhoto = currentPhoto;

		_currentPageNumber = -1;

		if (_currentThumbnail != null)
		{
			_currentThumbnail.close();
			_currentThumbnail = null;
		}
		_currentCheckedThumbnail = false;
	}

	public int getCurrentPageNumber()
	{
		if (_currentPageNumber == -1)
		{
			if (_currentPhoto != null)
			{
				_currentPageNumber = _currentPhoto.getPageNumber();
			}
		}
		return _currentPageNumber;
	}

	public String getAlbumPageName()
	{
		return Integer.toString( this.getCurrentPageNumber() + 1);
	}

	public String getImageTableCssClass()
	{
		String getImageTableCssClass = NORMAL_IMAGE_TABLE_CLASS;

		if (this.getCurrentIsPrivate())
		{
			getImageTableCssClass = PRIVATE_IMAGE_TABLE_CLASS;
		}
		return getImageTableCssClass;
	}

	public String getAlbumPageUrl()
	{
		String getAlbumPageUrl = null;
		if ((!this.getCurrentIsPrivate()) && (_currentPhoto != null))
		{
			IRequestCycle cycle = this.getRequestCycle();
			PXPhoto photo = this.getCurrentPhoto();
			PXAlbumContent albumContent = this.getAlbumContent();

			getAlbumPageUrl = ViewerAlbumPage.getUrlForPage(
				AlbumPage.PAGE_NAME,
				albumContent,
				photo,
				cycle);
		}
		return getAlbumPageUrl;
	}

	public boolean getCurrentHasThumbnail()
	{
		boolean getCurrentHasThumbnail = false;

		if (this.getCurrentThumbnail() != null)
		{
			getCurrentHasThumbnail = true;
		}
		return getCurrentHasThumbnail;
	}

	public PXImage getCurrentThumbnail()
	{
		if ((_currentCheckedThumbnail == false) && (_currentThumbnail == null))
		{
			try
			{
				PXPhoto aPhoto = this.getCurrentPhoto();

				if (aPhoto != null)
				{
					_currentThumbnail = aPhoto.getThumbnail( PXApplicationConstants.LIGHTBOX_THUMBNAIL_SIZE);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

			_currentCheckedThumbnail = true;
		}
		return _currentThumbnail;
	}

	public boolean getCurrentIsPrivate()
	{
		boolean getCurrentIsPrivate = false;
		PXPhoto aPhoto = this.getCurrentPhoto();

		if (aPhoto != null)
		{
			getCurrentIsPrivate = aPhoto.getIsPrivateValue();
		}
		return getCurrentIsPrivate;
	}

	public String getImageDateSourceLabel()
	{
		String getImageDateSourceLabel = null;
		PXAlbumContent albumContent = this.getAlbumContent();

		if (albumContent != null)
		{
			ImageDateSource imageDateSource = albumContent.getExternalDefaultImageDateSource();
			if( imageDateSource == ImageDateSource.FILE )
			{
				getImageDateSourceLabel = this.getMessage(DATE_FROM_FILE_KEY);
			}
			else if( imageDateSource == ImageDateSource.METADATA)
			{
				getImageDateSourceLabel = this.getMessage(DATE_FROM_METADATA_KEY);				
			}
		}
		return getImageDateSourceLabel;
	}
	
	public String getPageOrderingLabel()
	{
		String getPageOrderingLabel = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			Boolean anAutoOrdered = anAlbumContent.getAutoOrdered();
			if (BooleanUtils.toBoolean( anAutoOrdered))
			{
				PageOrdering anOrdering = anAlbumContent.getExternalPageOrdering();

				if (anOrdering == PageOrdering.FILENAME)
				{
					getPageOrderingLabel = this.getMessage( PAGE_ORDERING_FILENAME_KEY);
				}
				else if (anOrdering == PageOrdering.IMAGEDATE)
				{
					getPageOrderingLabel = this.getMessage( PAGE_ORDERING_IMAGE_DATE_KEY);
				}
			}
			else
			{
				getPageOrderingLabel = this.getMessage( PAGE_ORDERING_MANUAL_KEY);
			}
		}
		return getPageOrderingLabel;
	}

	public String getFtpUrl()
	{
		String getFtpUrl = ApplicationComposerPage.getFtpUrlForCurrentAlbum( this.getRequestCycle());

		LOG.debug( "url: " + getFtpUrl);

		return getFtpUrl;
	}

	/** this page does not currently support a Form element, so do nothing */
	public void submitForm(IRequestCycle cycle)
	{
	}

	/**
	 * an action method
	 */
	public void selectPageText(IRequestCycle cycle)
	{
		PXPhoto aPhoto = this.getCurrentPhoto();
		String aPhotoName = aPhoto.getName();
		PXNavigator aNavigator = this.getNavigator();
		String anAlbumPath = aNavigator.getCurrentTargetPath();
		String aPhotoPath = PXPathUtility.pathByAppendingPathComponent(
			anAlbumPath,
			aPhotoName,
			PXNavigator.TARGET_PATH_DELIMETER);

		aNavigator.selectNodeAtPath( PXNavigationTree.PHOTOS_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR + PXNavigationTree.BYALBUM_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR
			+ PXNavigationTree.LIGHTBOX_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR
			+ PXNavigationTree.PAGE_TEXT_NODE_NAME, aPhotoPath, cycle);
	}

	/**
	 * an action method
	 */
	public void selectPhotoInfo(IRequestCycle cycle)
	{
		PXPhoto aPhoto = this.getCurrentPhoto();
		String aPhotoName = aPhoto.getName();
		PXNavigator aNavigator = this.getNavigator();
		String anAlbumPath = aNavigator.getCurrentTargetPath();
		String aPhotoPath = PXPathUtility.pathByAppendingPathComponent(
			anAlbumPath,
			aPhotoName,
			PXNavigator.TARGET_PATH_DELIMETER);

		aNavigator.selectNodeAtPath( PXNavigationTree.PHOTOS_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR + PXNavigationTree.BYALBUM_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR
			+ PXNavigationTree.LIGHTBOX_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR
			+ PXNavigationTree.PHOTO_INFO_NODE_NAME, aPhotoPath, cycle);
	}

	public void detach()
	{
		_startIndex = -1;

		_currentPhoto = null;
		_currentPageNumber = -1;

		if (_currentThumbnail != null)
		{
			_currentThumbnail.close();
			_currentThumbnail = null;
		}
		_currentCheckedThumbnail = false;
		_batchSize = -1;

		super.detach();
	}
}