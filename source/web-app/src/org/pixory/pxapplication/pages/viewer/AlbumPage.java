// $Id: AlbumPage.java,v 1.1 2004/11/23 04:10:16 jpanico Exp $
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
package org.pixory.pxapplication.pages.viewer;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pximage.PXFileImage;
import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXImageMetadata;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPhoto;

import org.pixory.pxapplication.PXApplicationConstants;

public class AlbumPage extends ViewerAlbumPage
{
	private static final Log LOG = LogFactory.getLog( AlbumPage.class);

	public static final String PAGE_NAME = "AlbumPage";

	private static final String OF_MESSAGE_KEY = "of";
	private static final String FILESIZE_LABEL_KEY = "filesize-label";

	/** a failsafe mechanism-- in practice, should never get used */
	private static final int DEFAULT_PAGE_IMAGE_SIZE = 480;

	private NumberFormat _filesizeFormat;
	private DateFormat _imagePropertiesDateFormat;
	private PXFileImage _fullImage;

	/**
	 * filling in the template method from the super
	 */
	public int getPageImageSize()
	{
		int getPageImageSize = DEFAULT_PAGE_IMAGE_SIZE;
		PXAlbumContent anAlbumContent = this.getAlbumContent();
		Integer aPageImageSize = anAlbumContent.getAlbumPageImageSize();

		if (aPageImageSize != null)
		{
			getPageImageSize = aPageImageSize.intValue();
		}
		else
		{
			LOG.warn( "couldn't find property 'albumPageImageSize' "
				+ "for album: " + anAlbumContent);
		}
		return getPageImageSize;
	}

	public PXFileImage getFullImage()
	{
		if (_fullImage == null)
		{
			try
			{
				PXPhoto aPhoto = this.getPhoto();

				if (aPhoto != null)
				{
					_fullImage = aPhoto.getImage();
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _fullImage;
	}

	public int getFullImageWidth()
	{
		int getFullImageWidth = -1;

		try
		{
			PXImage aFullImage = this.getFullImage();

			if (aFullImage != null)
			{
				getFullImageWidth = aFullImage.getWidth();
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		return getFullImageWidth;
	}

	public int getFullImageHeight()
	{
		int getFullImageHeight = -1;

		try
		{
			PXImage aFullImage = this.getFullImage();

			if (aFullImage != null)
			{
				getFullImageHeight = aFullImage.getHeight();
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		return getFullImageHeight;
	}

	/**
	 * @return null return signals that first page control will be inactive, so
	 *         return null if we already there
	 */
	public String getFirstPageUrl()
	{
		String getFirstPageUrl = null;
		int currentPageNumber = this.getPageNumber();

		if (currentPageNumber > 1)
		{
			PXAlbumContent albumContent = this.getAlbumContent();
			PXPhoto firstPhoto = albumContent.getNonPrivatePhotoAt( 1);

			if ((albumContent != null) && (firstPhoto != null))
			{
				getFirstPageUrl = ViewerAlbumPage.getUrlForPage(
					PAGE_NAME,
					albumContent,
					firstPhoto,
					this.getRequestCycle());
			}
		}
		return getFirstPageUrl;
	}

	public String getPreviousPageUrl() throws Exception
	{
		String getPreviousPageURL = null;
		int previousPageNumber = this.getPageNumber() - 1;

		if (previousPageNumber > 0)
		{
			PXAlbumContent albumContent = this.getAlbumContent();
			PXPhoto previousPhoto = albumContent.getNonPrivatePhotoAt( previousPageNumber);

			getPreviousPageURL = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				albumContent,
				previousPhoto,
				this.getRequestCycle());
		}
		return getPreviousPageURL;
	}

	public String getNextPageUrl() throws Exception
	{
		String getNextPageURL = null;
		int nextPageNumber = this.getPageNumber() + 1;
		PXAlbumContent albumContent = this.getAlbumContent();

		if (nextPageNumber <= albumContent.getPhotoCount())
		{
			PXPhoto nextPhoto = albumContent.getNonPrivatePhotoAt( nextPageNumber);

			getNextPageURL = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				albumContent,
				nextPhoto,
				this.getRequestCycle());
		}
		return getNextPageURL;
	}

	public String getLastPageUrl()
	{
		String getLastPageUrl = null;
		PXAlbumContent albumContent = this.getAlbumContent();
		int lastPageNumber = albumContent.getNonPrivatePhotoCount();
		int currentPageNumber = this.getPageNumber();

		if (currentPageNumber < lastPageNumber)
		{
			PXPhoto lastPhoto = albumContent.getNonPrivatePhotoAt( lastPageNumber);

			getLastPageUrl = ViewerAlbumPage.getUrlForPage(
				PAGE_NAME,
				albumContent,
				lastPhoto,
				this.getRequestCycle());
		}
		return getLastPageUrl;
	}

	public String getPageLabel() throws Exception
	{
		String getPageLabel = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			int aPhotoCount = anAlbumContent.getNonPrivatePhotoCount();
			int aDisplayNumber = this.getPageNumber();

			getPageLabel = aDisplayNumber + " " + this.getMessage( OF_MESSAGE_KEY)
				+ " " + aPhotoCount;
		}
		return getPageLabel;
	}

	public String getImageMetadataUrl()
	{
		return ViewerAlbumPage.getUrlForPage(
			ImageMetadata.PAGE_NAME,
			this.getAlbumContent(),
			this.getPhoto(),
			this.getRequestCycle());
	}

	public String getFullPhotoUrl()
	{
		return ViewerAlbumPage.getUrlForPage(
			FullPhoto.PAGE_NAME,
			this.getAlbumContent(),
			this.getPhoto(),
			this.getRequestCycle());
	}

	public Boolean getShowImageProperties()
	{
		Boolean getShowImageProperties = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			getShowImageProperties = anAlbumContent.getIncludeImageProperties();
		}
		return getShowImageProperties;
	}

	public PXImageMetadata getImageMetadata()
	{
		PXImageMetadata getImageMetadata = null;

		try
		{
			getImageMetadata = this.getPhoto().getImageMetadata();
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		return getImageMetadata;
	}

	public String getImagePropertiesString()
	{
		String getImagePropertiesString = null;

		PXImageMetadata metadata = this.getImageMetadata();

		if (metadata != null)
		{
			Date imageDate = this.getPhoto().getImageDate();
			DateFormat dateFormat = this.getImagePropertiesDateFormat();
			StringBuffer buffer = new StringBuffer();

			buffer.append( dateFormat.format( imageDate));
			buffer.append( "; ");
			buffer.append( metadata.getValue( PXImageMetadata.BASIC_FORMAT_KEY));
			buffer.append( ": ");
			buffer.append( metadata.getValue( PXImageMetadata.BASIC_WIDTH_KEY));
			buffer.append( "x");
			buffer.append( metadata.getValue( PXImageMetadata.BASIC_HEIGHT_KEY));
			buffer.append( "x");
			buffer.append( metadata.getValue( PXImageMetadata.BASIC_COLOR_BITS_KEY));
			buffer.append( "; " + this.getMessage( FILESIZE_LABEL_KEY) + ": ");

			String aFilesize = (String) metadata.getValue( PXImageMetadata.BASIC_FILE_SIZE_KEY);
			buffer.append( this.formatFilesize( aFilesize));

			getImagePropertiesString = buffer.toString();
		}

		return getImagePropertiesString;
	}

	public Boolean getShowImageMetadata()
	{
		Boolean getShowImageMetadata = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			Boolean anIncludeImageMetadata = anAlbumContent.getIncludeImageMetadata();
			boolean aHasExtendedMetadata = this.getHasExtendedMetadata();

			if ((anIncludeImageMetadata != null)
				&& (anIncludeImageMetadata.booleanValue() == true)
				&& (aHasExtendedMetadata))
			{
				getShowImageMetadata = Boolean.TRUE;
			}
		}
		return getShowImageMetadata;
	}

	public boolean getHasExtendedMetadata()
	{
		boolean getHasExtendedMetadata = false;
		PXImageMetadata metadata = this.getImageMetadata();

		if (metadata != null)
		{
			getHasExtendedMetadata = metadata.hasExif().booleanValue();
		}

		return getHasExtendedMetadata;
	}

	public int getPopoutWindowWidth() throws Exception
	{
		int getPopoutWindowWidth = this.getFullImageWidth();

		if (getPopoutWindowWidth == -1)
		{
			getPopoutWindowWidth = PXApplicationConstants.MIN_FULLPHOTO_POPOUT_WINDOW_SIZE;
		}
		else
		{
			getPopoutWindowWidth += 2 * PXApplicationConstants.FULLPHOTO_POPOUT_WINDOW_MARGIN;
		}
		return getPopoutWindowWidth;
	}

	public int getPopoutWindowHeight() throws Exception
	{
		int getPopoutWindowHeight = this.getFullImageHeight();

		if (getPopoutWindowHeight == -1)
		{
			getPopoutWindowHeight = PXApplicationConstants.MIN_FULLPHOTO_POPOUT_WINDOW_SIZE;
		}
		else
		{
			getPopoutWindowHeight += 2 * PXApplicationConstants.FULLPHOTO_POPOUT_WINDOW_MARGIN;
		}
		return getPopoutWindowHeight;
	}

	public void detach()
	{
		if (_fullImage != null)
		{
			_fullImage.close();
		}

		_fullImage = null;

		super.detach();
	}

	private String formatFilesize(String filesize)
	{
		String formatFilesize = null;

		if (filesize != null)
		{
			try
			{
				int aSize = Integer.parseInt( filesize);
				int aKiloSize = aSize / 1000;
				NumberFormat aFormat = this.getFilesizeFormat();

				if (aFormat != null)
				{
					formatFilesize = aFormat.format( aKiloSize) + "KB";
				}

			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return formatFilesize;
	}

	private NumberFormat getFilesizeFormat()
	{
		if (_filesizeFormat == null)
		{
			_filesizeFormat = NumberFormat.getIntegerInstance( this.getLocale());
		}
		return _filesizeFormat;
	}

	private DateFormat getImagePropertiesDateFormat()
	{
		if (_imagePropertiesDateFormat == null)
		{
			_imagePropertiesDateFormat = SimpleDateFormat.getDateTimeInstance(
				DateFormat.MEDIUM,
				DateFormat.MEDIUM,
				this.getLocale());
		}
		return _imagePropertiesDateFormat;
	}
}