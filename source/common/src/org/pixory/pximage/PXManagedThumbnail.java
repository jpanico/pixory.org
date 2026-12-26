// $Id: PXManagedThumbnail.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pximage;

import java.awt.Dimension;
import java.io.File;
import java.io.InputStream;
import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXPathUtility;
import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pxnet.PXMIMEUtility;

/**
 * a thumbnail Proxy. It stands in for an actual thumbnail which might not yet
 * exist on the filesystem. It can answer many questions about the thumbnail
 * without actually triggering thumbnail generation. In other words, actual
 * thumbnail generation is deferred for as long as possible. Achieves this
 * effect by working closely with the PXImageManager N.B. this class makes an
 * assumption that the PXImageManager, in general, does not-- that the thumbnail
 * directory is under the image directory
 */
public final class PXManagedThumbnail extends Object implements PXImage
{
	private static final Log LOG = LogFactory.getLog( PXManagedThumbnail.class);

	/**
	 * delimits elements of path in constructor
	 */
	public static final String PATH_DELIMITER = "|";

	/**
	 * absolute path for the image being thumbnailed (source): name of the
	 * thumbnail directory : size of thumbnail (colon delimited). That's enough
	 * information to find a PXImageManager to manage thumbnail generation for
	 * source image
	 */
	private String _path;
	private PXImageManager _imageManager;
	private String _sourceImageName;
	private int _thumbnailSize = -1;
	private PXImageRotator.RotateType _thumbnailRotation;
	private String _mimeType;
	private Dimension _dimension;
	/**
	 * the actual thumbnail, once it's generated
	 */
	private PXFileImage _fileThumbnail;

	public PXManagedThumbnail(String path) throws PXImageException
	{
		LOG.debug( "path: " + path);

		if (path != null)
		{
			_path = path;
		}
		else
		{
			throw new PXImageException( "PXManagedThumbnail(String) does not "
				+ "accept null arguments");
		}
	}

	public static PXManagedThumbnail createManagedThumbnail(
		String sourcePath,
		String thumbnailDirectoryName,
		PXThumbnailParam thumbnailParam) throws PXImageException
	{
		PXManagedThumbnail createManagedThumbnail = null;

		if ((sourcePath != null) && (thumbnailDirectoryName != null)
			&& (thumbnailParam != null))
		{
			String aSizeString = Integer.toString( thumbnailParam.getSize());
			String aPath = sourcePath + PATH_DELIMITER + thumbnailDirectoryName
				+ PATH_DELIMITER + aSizeString + PATH_DELIMITER
				+ thumbnailParam.getRotation();

			createManagedThumbnail = new PXManagedThumbnail( aPath);
		}
		else
		{
			throw new PXImageException( "Illegal argument to "
				+ "PXManagedThumbnail.createManagedThumbnail");
		}
		return createManagedThumbnail;
	}

	public String getPath()
	{
		return _path;
	}

	/** This method forces creation of PXFileImage */
	public InputStream getInputStream() throws PXImageException
	{
		InputStream getInputStream = null;
		PXFileImage aFileThumbnail = this.getFileThumbnail();

		if (aFileThumbnail != null)
		{
			getInputStream = aFileThumbnail.getInputStream();
		}
		return getInputStream;
	}

	/** This method forces creation of PXFileImage */
	public long getLength() throws PXImageException
	{
		long getLength = -1;
		PXFileImage aFileThumbnail = this.getFileThumbnail();

		if (aFileThumbnail != null)
		{
			getLength = aFileThumbnail.getLength();
		}
		return getLength;
	}

	public String getMIMEType() throws PXImageException
	{
		if (_mimeType == null)
		{
			PXImageManager anImageManager = this.getImageManager();
			String aSourceImageName = this.getSourceImageName();

			if ((anImageManager != null) && (aSourceImageName != null))
			{
				String aFormat = anImageManager.getFormatForThumbnail( aSourceImageName);

				_mimeType = PXMIMEUtility.getMIMETypeForFormat( aFormat);
			}
		}
		return _mimeType;
	}

	public int getWidth() throws PXImageException
	{
		int getWidth = -1;
		Dimension aDimension = this.getDimension();

		if (aDimension != null)
		{
			getWidth = aDimension.width;
		}
		return getWidth;
	}

	public int getHeight() throws PXImageException
	{
		int getHeight = -1;
		Dimension aDimension = this.getDimension();

		if (aDimension != null)
		{
			getHeight = aDimension.height;
		}
		return getHeight;
	}

	/**
	 * will not trigger the creation of file thumbnail
	 * 
	 * @return null if the thubmnail doesn't already exist
	 */
	public Date getLastModified() throws PXImageException
	{
		Date getLastModified = null;

		if (_fileThumbnail != null)
		{
			getLastModified = _fileThumbnail.getLastModified();
		}
		return getLastModified;
	}

	private Dimension getDimension() throws PXImageException
	{
		if (_dimension == null)
		{
			PXImageManager anImageManager = this.getImageManager();
			String aSourceImageName = this.getSourceImageName();
			int aThumbnailSize = this.getThumbnailSize();
			PXImageRotator.RotateType aThumbnailRotation = this.getThumbnailRotation();

			if ((anImageManager != null) && (aSourceImageName != null)
				&& (aThumbnailSize != -1))
			{
				_dimension = anImageManager.getDimensionForThumbnail(
					aSourceImageName,
					aThumbnailSize,
					aThumbnailRotation);
			}
		}
		return _dimension;
	}

	public void close()
	{
		if (_fileThumbnail != null)
		{
			_fileThumbnail.close();
		}
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer( "PXManagedThumbnail@");

		toStringBuffer.append( "[");
		toStringBuffer.append( "path=");
		toStringBuffer.append( this.getPath());
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	private PXImageManager getImageManager() throws PXImageException
	{
		if (_imageManager == null)
		{
			this.parsePath();
		}
		return _imageManager;
	}

	private void setImageManager(PXImageManager imageManager)
	{
		_imageManager = imageManager;
	}

	private String getSourceImageName() throws PXImageException
	{
		if (_sourceImageName == null)
		{
			this.parsePath();
		}
		return _sourceImageName;
	}

	private void setSourceImageName(String sourceImageName)
	{
		_sourceImageName = sourceImageName;
	}

	private int getThumbnailSize() throws PXImageException
	{
		if (_thumbnailSize == -1)
		{
			this.parsePath();
		}
		return _thumbnailSize;
	}

	private void setThumbnailSize(int thumbnailSize)
	{
		_thumbnailSize = thumbnailSize;
	}

	private PXImageRotator.RotateType getThumbnailRotation()
		throws PXImageException
	{
		if (_thumbnailRotation == null)
		{
			this.parsePath();
		}
		return _thumbnailRotation;
	}

	private void setThumbnailRotation(PXImageRotator.RotateType thumbnailRotation)
	{
		_thumbnailRotation = thumbnailRotation;
	}

	private PXFileImage getFileThumbnail() throws PXImageException
	{
		if (_fileThumbnail == null)
		{
			PXImageManager anImageManager = this.getImageManager();
			if (anImageManager != null)
			{
				PXThumbnailParam aParam = new PXThumbnailParam(
					this.getThumbnailSize(),
					this.getThumbnailRotation());

				_fileThumbnail = anImageManager.getThumbnailFileForImageNamed(
					this.getSourceImageName(),
					aParam);
			}
		}
		return _fileThumbnail;
	}

	/**
	 * parse the path into it's elements and set the imageManager,
	 * sourceImageName and thumbnailSize from them
	 */
	private void parsePath() throws PXImageException
	{
		String aPath = this.getPath();
		String[] somePathElements = PXStringUtility.tokens( aPath, PATH_DELIMITER);

		if ((somePathElements != null) && (somePathElements.length == 4))
		{
			try
			{
				String aSourceImagePath = somePathElements[0];
				String aThumbnailDirectoryName = somePathElements[1];
				String aSizeString = somePathElements[2];
				String aRotationString = somePathElements[3];

				String[] somePathComponents = PXPathUtility.pathAndComponentByRemovingLastComponent(
					aSourceImagePath,
					PXPathUtility.DEFAULT_SEPARATOR);
				String anImageDirectoryPath = somePathComponents[0];
				String anImageName = somePathComponents[1];

				File anImageDirectory = new File( anImageDirectoryPath);
				File aThumbnailDirectory = new File(
					anImageDirectory,
					aThumbnailDirectoryName);
				PXImageManager anImageManager = new PXImageManager(
					anImageDirectory,
					aThumbnailDirectory);
				int aThumbnailSize = Integer.parseInt( aSizeString);
				PXImageRotator.RotateType aThumbnailRotation = PXImageRotator.RotateType.fromString( aRotationString);

				this.setImageManager( anImageManager);
				this.setSourceImageName( anImageName);
				this.setThumbnailSize( aThumbnailSize);
				this.setThumbnailRotation( aThumbnailRotation);
			}
			catch (Exception anException)
			{
				throw new PXImageException( anException);
			}

		}
		else
		{
			throw new PXImageException( "invalid path '" + aPath + "'");
		}
	}
}