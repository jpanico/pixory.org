// $Id: AlbumIndex.java,v 1.1 2004/11/23 04:10:16 jpanico Exp $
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

package org.pixory.pxapplication.pages.viewer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPhoto;

/**
 * 'currentPhoto' can be at any index in the 'nonPrivate' photo collection. The
 * logic in 'startIndex' aligns the batch startIndex to integral batch
 * boundaries
 *  
 */
public class AlbumIndex extends ViewerAlbumPage
{
	private static final Log LOG = LogFactory.getLog( AlbumIndex.class);

	public static final String PAGE_NAME = "AlbumIndex";

	private static final String OF_MESSAGE_KEY = "of";
	/**
	 * constants are here in case values cannot be extracted from the album,
	 * which _should_ be impossible
	 */
	private static final int DEFAULT_THUMBNAIL_SIZE = 100;
	private static final int DEFAULT_NUM_ROWS = 4;
	private static final int DEFAULT_NUM_COLUMNS = 4;

	private PXPhoto _currentPhoto;
	private int _batchSize = -1;
	private PXImage _currentThumbnail;
	private boolean _currentCheckedThumbnail = false;

	public String getDownloadWindowUrl()
	{
		return ViewerAlbumPage.getUrlForPage(
			AlbumDownload.PAGE_NAME,
			this.getAlbumContent(),
			null,
			this.getRequestCycle());
	}

	public String getFirstBatchUrl()
	{
		String getFirstBatchUrl = null;
		int startIndex = this.getStartIndex();
		int batchSize = this.getBatchSize();

		if (startIndex > (batchSize - 1))
		{
			PXAlbumContent album = this.getAlbumContent();
			PXPhoto photo = album.getNonPrivatePhotoAt( 1);

			getFirstBatchUrl = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				album,
				photo,
				this.getRequestCycle());
		}
		return getFirstBatchUrl;
	}

	public String getPreviousBatchUrl() throws Exception
	{
		String getPreviousBatchUrl = null;
		int startIndex = this.getStartIndex();
		int batchSize = this.getBatchSize();

		if (startIndex > (batchSize - 1))
		{
			PXAlbumContent album = this.getAlbumContent();
			PXPhoto photo = album.getNonPrivatePhotoAt( startIndex - batchSize + 1);

			getPreviousBatchUrl = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				album,
				photo,
				this.getRequestCycle());
		}
		return getPreviousBatchUrl;
	}

	public String getNextBatchUrl() throws Exception
	{
		String getNextBatchUrl = null;
		PXAlbumContent album = this.getAlbumContent();
		int startIndex = this.getStartIndex();
		int batchSize = this.getBatchSize();
		int lastBatchIndex = (album.getNonPrivatePhotoCount() - 1) / batchSize;
		int lastStartIndex = batchSize * lastBatchIndex;

		if (startIndex < lastStartIndex)
		{
			PXPhoto photo = album.getNonPrivatePhotoAt( startIndex + batchSize + 1);

			getNextBatchUrl = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				album,
				photo,
				this.getRequestCycle());
		}
		return getNextBatchUrl;
	}

	public String getLastBatchUrl()
	{
		String getLastBatchUrl = null;
		PXAlbumContent album = this.getAlbumContent();
		int startIndex = this.getStartIndex();
		int batchSize = this.getBatchSize();
		int lastBatchIndex = (album.getNonPrivatePhotoCount() - 1) / batchSize;
		int lastStartIndex = batchSize * lastBatchIndex;

		if (startIndex < lastStartIndex)
		{
			PXPhoto photo = album.getNonPrivatePhotoAt( lastStartIndex + 1);

			getLastBatchUrl = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				album,
				photo,
				this.getRequestCycle());
		}
		return getLastBatchUrl;
	}

	/**
	 * start index for the gridFrame must be aligned to batch boundaries
	 */
	public int getStartIndex()
	{
		int getStartIndex = 0;
		int aPageIndex = this.getPageNumber() - 1;
		int aBatchSize = this.getBatchSize();
		int aBatchIndex = aPageIndex / aBatchSize;

		getStartIndex = aBatchIndex * aBatchSize;

		return getStartIndex;
	}

	public String getBatchLabel()
	{
		String getBatchLabel = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			int aBatchSize = this.getBatchSize();
			int aStartNumber = this.getStartIndex() + 1;
			int anAlbumSize = anAlbumContent.getNonPrivatePhotoCount();
			StringBuffer aBuffer = new StringBuffer();

			aBuffer.append( aStartNumber);
			if (aBatchSize > 1)
			{
				int anEndNumber = aStartNumber + aBatchSize - 1;

				if (anEndNumber > anAlbumSize)
				{
					anEndNumber = anAlbumSize;
				}

				aBuffer.append( " - ");
				aBuffer.append( anEndNumber);
			}
			aBuffer.append( " " + this.getMessage( OF_MESSAGE_KEY) + " ");
			aBuffer.append( anAlbumSize);

			getBatchLabel = aBuffer.toString();
		}
		return getBatchLabel;
	}

	public int getNumRows()
	{
		int getNumRows = DEFAULT_NUM_ROWS;
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		Integer aNumRows = anAlbumContent.getAlbumIndexNumRows();

		if (aNumRows != null)
		{
			getNumRows = aNumRows.intValue();
		}
		return getNumRows;
	}

	public int getNumColumns()
	{
		int getNumColumns = DEFAULT_NUM_COLUMNS;
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		Integer aNumColumns = anAlbumContent.getAlbumIndexNumColumns();

		if (aNumColumns != null)
		{
			getNumColumns = aNumColumns.intValue();
		}
		return getNumColumns;
	}

	public int getThumbnailSize()
	{
		int getThumbnailSize = DEFAULT_THUMBNAIL_SIZE;
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		Integer aThumbnailSize = anAlbumContent.getAlbumIndexImageSize();

		if (aThumbnailSize != null)
		{
			getThumbnailSize = aThumbnailSize.intValue();
		}
		return getThumbnailSize;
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

		if (_currentThumbnail != null)
		{
			_currentThumbnail.close();
			_currentThumbnail = null;
		}
		_currentCheckedThumbnail = false;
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

	public Integer getCurrentExternalPageNumber()
	{
		Integer getCurrentExternalPageNumber = null;
		PXAlbumContent albumContent = this.getAlbumContent();
		PXPhoto currentPhoto = this.getCurrentPhoto();

		if ((albumContent != null) && (currentPhoto != null))
		{
			int displayNumber = albumContent.getNonPrivateDisplayNumber( currentPhoto);

			if (displayNumber != -1)
			{
				getCurrentExternalPageNumber = new Integer( displayNumber);
			}
		}

		return getCurrentExternalPageNumber;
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
					_currentThumbnail = aPhoto.getThumbnail( this.getThumbnailSize());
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

	public void detach()
	{
		_currentPhoto = null;

		if (_currentThumbnail != null)
		{
			_currentThumbnail.close();
			_currentThumbnail = null;
		}
		_currentCheckedThumbnail = false;
		_batchSize = -1;

		super.detach();
	}

	/** doesn't apply for this page */
	public int getPageImageSize()
	{
		return -1;
	}
}