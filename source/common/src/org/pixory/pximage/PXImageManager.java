// $Id: PXImageManager.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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
import java.io.IOException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXPathUtility;

/**
 * A 'thumbnail' refers generically to any image that is scaled down. N.B. these
 * guys are transient right now. Each directory/thumbnailDir consumer has to
 * construct a new one of these guys for each combo. We really need to move to a
 * persistent, centralized, singly rooted ImageManager.
 */
public final class PXImageManager extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageManager.class);

	public static final String DEFAULT_THUMBNAIL_DIRECTORY_NAME = ".thumbnail";
	private static final String THUMBNAIL_FILENAME_IDENTIFIER = "_tn_";
	private static final String THUMBNAIL_REGEX = ".*"
		+ THUMBNAIL_FILENAME_IDENTIFIER + ".*";
	public static final String THUMBNAIL_FORMAT = "jpg";
	private static final long BUFFER_ACQUISITION_TIMEOUT = 60000;
	private static final String TRANSFORM_ERROR_SUFFIX = ".transform_error";
	private static final String META_EXTRACT_ERROR_SUFFIX = ".meta_extract_error";

	private final File _imageDirectory;
	private File _thumbnailDirectory;

	/**
	 * @throws PXImageManagerException
	 *            if the imageDirectory does not validate
	 */
	public PXImageManager(File imageDirectory_, File thumbnailDirectory_)
		throws PXImageManagerException
	{

		LOG.debug( "imageDirectory_: " + imageDirectory_
			+ " thumbnailDirectory_: " + thumbnailDirectory_);

		if ((imageDirectory_ != null) && (imageDirectory_.isDirectory()))
		{
			_imageDirectory = imageDirectory_;
			_thumbnailDirectory = thumbnailDirectory_;
		}
		else
		{
			throw new PXImageManagerException( imageDirectory_
				+ " is not a valid image directory");
		}
	}

	/**
	 * calls the PXImageShrinker to perform that actual image scaling.
	 * 
	 * @return true indicates success, false failure
	 */
	private File createCachedThumbnail(
		File sourceImageFile,
		File thumbnailDirectory,
		PXThumbnailParam thumbnailParam) throws PXImageException
	{
		File createCachedThumbnail = null;

		LOG.debug( "sourceImageFile: " + sourceImageFile + " thumbnailParam: "
			+ thumbnailParam);

		if ((sourceImageFile != null) && (thumbnailDirectory != null)
			&& (thumbnailParam != null))
		{
			String aSourceName = sourceImageFile.getName();

			/**
			 * if there was a previously recorded error in attempting an image
			 * transform against the source image, then don't bother attempting a
			 * new thumbnail transform-- it will fail and gunk up the logs
			 */
			if (!this.hasTransformError( aSourceName))
			{
				try
				{
					if (thumbnailParam.getRotation() != PXImageRotator.ROTATE_0)
					{
						PXFileImage aSourceImage = this.getRotationFileForImageNamed(
							aSourceName,
							thumbnailParam.getRotation());
						if (aSourceImage != null)
						{
							sourceImageFile = aSourceImage.getFile();
						}
					}

					File aThumbnailFilePath = this.thumbnailFilePath(
						aSourceName,
						thumbnailDirectory,
						thumbnailParam);

					PXImageShrinker aShrinker = PXImageShrinker.getInstance();
					createCachedThumbnail = aShrinker.shrinkImage(
						sourceImageFile,
						aThumbnailFilePath,
						thumbnailParam.getSize());

					LOG.info( "created cached thumbnail: " + createCachedThumbnail);
				}
				catch (Exception e)
				{
					this.recordTransformError( aSourceName);

					if (!(e instanceof PXImageException))
					{
						e = new PXImageException( e);
					}

					throw (PXImageException) e;
				}
			}
		}
		else
		{
			LOG.warn( "Invalid argument");
		}
		return createCachedThumbnail;
	}

	private File thumbnailFilePath(
		String imageName,
		File thumbnailDirectory,
		PXThumbnailParam thumbnailParam)
	{
		File thumbnailFilePath = null;

		if ((imageName != null) && (thumbnailDirectory != null)
			&& (thumbnailParam != null))
		{
			String anImageBaseName = PXPathUtility.filePathBaseName( imageName);
			String anImageExtension = PXPathUtility.filePathExtension( imageName);

			String aThumbnailName = anImageBaseName
				+ THUMBNAIL_FILENAME_IDENTIFIER + thumbnailParam.getSize()
				+ PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR_CHAR
				+ thumbnailParam.getRotation()
				+ PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR_CHAR + THUMBNAIL_FORMAT;

			thumbnailFilePath = new File( thumbnailDirectory, aThumbnailName);
		}

		return thumbnailFilePath;
	}

	/**
	 * calls the PXImageShrinker to perform that actual image scaling.
	 * 
	 * @return true indicates success, false failure
	 */
	private File createCachedRotation(
		File sourceImageFile,
		File thumbnailDirectory,
		PXImageRotator.RotateType thumbnailRotation) throws PXImageException
	{
		File createCachedRotation = null;

		if ((sourceImageFile != null) && (thumbnailDirectory != null))
		{
			String aSourceName = sourceImageFile.getName();

			if (!this.hasTransformError( aSourceName))
			{
				try
				{
					File aRotationFilePath = this.rotationFilePath(
						aSourceName,
						thumbnailDirectory,
						thumbnailRotation);

					PXImageRotator aRotator = PXImageRotator.getInstance();
					createCachedRotation = aRotator.rotateImage(
						sourceImageFile,
						aRotationFilePath,
						thumbnailRotation);
				}
				catch (Exception e)
				{
					this.recordTransformError( aSourceName);

					if (!(e instanceof PXImageException))
					{
						e = new PXImageException( e);
					}

					throw (PXImageException) e;
				}
			}
		}
		else
		{
			String aMessage = "Invalid argument";
			LOG.warn( aMessage);
		}
		return createCachedRotation;
	}

	private File rotationFilePath(
		String imageName,
		File thumbnailDirectory,
		PXImageRotator.RotateType thumbnailRotation)
	{
		File rotationFilePath = null;

		if ((imageName != null) && (thumbnailDirectory != null)
			&& (thumbnailRotation != null))
		{
			String anImageBaseName = PXPathUtility.filePathBaseName( imageName);
			String anImageExtension = PXPathUtility.filePathExtension( imageName);

			String aRotationName = anImageBaseName + THUMBNAIL_FILENAME_IDENTIFIER
				+ PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR_CHAR + thumbnailRotation
				+ PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR_CHAR + THUMBNAIL_FORMAT;

			rotationFilePath = new File( thumbnailDirectory, aRotationName);
		}

		return rotationFilePath;
	}

	public File getImageDirectory()
	{
		return _imageDirectory;
	}

	/**
	 * directory that holds meta info for images in the imageDirectory meta info
	 * could be thumbs, error flags, etc, so maybe this method should be renamed?
	 */
	public File getThumbnailDirectory()
	{
		if (_thumbnailDirectory == null)
		{
			File anImageDirectory = this.getImageDirectory();
			_thumbnailDirectory = new File(
				anImageDirectory,
				DEFAULT_THUMBNAIL_DIRECTORY_NAME);
		}
		return _thumbnailDirectory;
	}

	public PXFileImage getImageNamed(String imageName) throws PXImageException
	{
		return this.getImageNamed( imageName, null);
	}

	public PXFileImage getImageNamed(
		String imageName,
		PXImageRotator.RotateType rotationType) throws PXImageException
	{
		PXFileImage getImageNamed = null;

		try
		{
			if ((rotationType == null)
				|| (rotationType == PXImageRotator.ROTATE_0))
			{
				File anImageFile = this.getImageFile( imageName);

				if (anImageFile != null)
				{
					getImageNamed = new PXFileImage( anImageFile);
				}
			}
			else
			{
				getImageNamed = this.getRotationFileForImageNamed(
					imageName,
					rotationType);
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
			throw new PXImageException( anException);
		}
		return getImageNamed;
	}

	/**
	 * @return PXFileImage if the thumbnail already exists, PXManagedThumbnail
	 *         otherwise
	 */
	public PXImage getThumbnailForImageNamed(
		String imageName,
		PXThumbnailParam thumbnailParam) throws PXImageException
	{
		PXImage getThumbnail = null;

		try
		{
			if ((imageName != null) && (thumbnailParam != null))
			{
				File aSourceImageFile = this.getImageFile( imageName);

				if (aSourceImageFile != null)
				{
					File aThumbnailFile = this.getCachedThumbnailFileForImageNamed(
						imageName,
						thumbnailParam);

					if (aThumbnailFile != null)
					{
						// ok, there is already a thumbnail, but is the source image
						// file
						// younger than the thumbnail? If so, you have to rethumbnail
						long aSourceModified = aSourceImageFile.lastModified();
						long aThumbnailModified = aThumbnailFile.lastModified();

						if (aSourceModified < aThumbnailModified)
						{
							getThumbnail = new PXFileImage( aThumbnailFile);
						}
					}

					if (getThumbnail == null)
					{
						String aSourcePath = aSourceImageFile.getAbsolutePath();
						String aThumbnailDirName = this.getThumbnailDirectory().getName();

						getThumbnail = PXManagedThumbnail.createManagedThumbnail(
							aSourcePath,
							aThumbnailDirName,
							thumbnailParam);
					}
				}
			}
			else
			{
				throw new IllegalArgumentException( "");
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
			throw new PXImageException( anException);
		}

		return getThumbnail;
	}

	public PXFileImage getThumbnailFileForImageNamed(
		String imageName,
		PXThumbnailParam thumbnailParam) throws PXImageException
	{
		PXFileImage getThumbnail = null;

		try
		{
			// first rule, image has to exists, not just thumbnail
			File aSourceImageFile = this.getImageFile( imageName);

			if ((aSourceImageFile != null) && (aSourceImageFile.isFile())
				&& (thumbnailParam.getSize() > 0))
			{
				File aThumbnailFile = this.getCachedThumbnailFileForImageNamed(
					imageName,
					thumbnailParam);
				if (aThumbnailFile != null)
				{
					long aSourceModified = aSourceImageFile.lastModified();
					long aThumbnailModified = aThumbnailFile.lastModified();

					if (aSourceModified > aThumbnailModified)
					{
						aThumbnailFile = null;
					}
				}

				if (aThumbnailFile == null)
				{
					aThumbnailFile = this.createCachedThumbnailFileForImageNamed(
						imageName,
						thumbnailParam);
				}
				if (aThumbnailFile != null)
				{
					getThumbnail = new PXFileImage( aThumbnailFile);
				}
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
			throw new PXImageException( anException);
		}

		return getThumbnail;
	}

	public PXImageMetadata getMetadataForImageNamed(String imageName_)
		throws PXImageException
	{
		PXImageMetadata getMetadata = null;

		if (imageName_ != null)
		{
			PXFileImage imageNamed = this.getImageNamed( imageName_);
			if (imageNamed != null)
			{
				if (!this.hasMetaExtractError( imageName_))
				{
					try
					{
						getMetadata = PXImageMetadata.extractMetadata( imageNamed);
					}
					catch (PXImageException e)
					{
						this.recordMetaExtractError( imageName_);

						throw e;
					}
				}
			}
		}
		return getMetadata;
	}

	public PXFileImage getRotationFileForImageNamed(
		String imageName,
		PXImageRotator.RotateType thumbnailRotation) throws PXImageException
	{
		PXFileImage getRotation = null;

		try
		{
			// first rule, image has to exists, not just thumbnail
			File aSourceImageFile = this.getImageFile( imageName);

			if ((aSourceImageFile != null) && (aSourceImageFile.isFile())
				&& (thumbnailRotation != null))
			{
				File aRotationFile = this.getCachedRotationFileForImageNamed(
					imageName,
					thumbnailRotation);
				if (aRotationFile != null)
				{
					long aSourceModified = aSourceImageFile.lastModified();
					long aRotationModified = aRotationFile.lastModified();

					if (aSourceModified > aRotationModified)
					{
						aRotationFile = null;
					}
				}

				if (aRotationFile == null)
				{
					aRotationFile = this.createCachedRotationFileForImageNamed(
						imageName,
						thumbnailRotation);
				}
				if (aRotationFile != null)
				{
					getRotation = new PXFileImage( aRotationFile);
				}
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
			throw new PXImageException( anException);
		}

		return getRotation;
	}

	public String getFormatForThumbnail(String sourceImageName)
	{
		return THUMBNAIL_FORMAT;
	}

	public Dimension getDimensionForThumbnail(
		String sourceImageName,
		int thumbnailSize,
		PXImageRotator.RotateType thumbnailRotation) throws PXImageException
	{
		Dimension getDimension = null;
		PXImage aSourceImage = this.getImageNamed( sourceImageName);

		if (aSourceImage != null)
		{
			int aSourceHeight = aSourceImage.getHeight();
			int aSourceWidth = aSourceImage.getWidth();

			getDimension = PXImageShrinker.getThumbnailDimension(
				aSourceHeight,
				aSourceWidth,
				thumbnailSize);

			if ((thumbnailRotation == PXImageRotator.ROTATE_90)
				|| (thumbnailRotation == PXImageRotator.ROTATE_270))
			{
				getDimension = new Dimension(
					getDimension.height,
					getDimension.width);
			}

			aSourceImage.close();
		}
		return getDimension;
	}

	public boolean deleteCachedThumbnails()
	{
		boolean deleteCachedThumbnails = true;
		File aThumbnailDirectory = this.getThumbnailDirectory();

		if (aThumbnailDirectory != null)
		{
			deleteCachedThumbnails = PXFileUtility.deleteMatching(
				aThumbnailDirectory,
				THUMBNAIL_REGEX);
		}
		return deleteCachedThumbnails;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer( "PXImageManager@");

		toStringBuffer.append( "[");
		toStringBuffer.append( "imageDirectory=");
		toStringBuffer.append( _imageDirectory);
		toStringBuffer.append( ", thumbnailDirectory=");
		toStringBuffer.append( _thumbnailDirectory);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	private File getCachedThumbnailFileForImageNamed(
		String imageName,
		PXThumbnailParam thumbnailParam)
	{
		File getCachedThumbnailFile = null;

		if ((imageName != null) && (thumbnailParam != null))
		{
			File aFilePath = this.thumbnailFilePath(
				imageName,
				this.getThumbnailDirectory(),
				thumbnailParam);

			if ((aFilePath != null) && (aFilePath.isFile()))
			{
				getCachedThumbnailFile = aFilePath;
			}
		}
		return getCachedThumbnailFile;
	}

	private File createCachedThumbnailFileForImageNamed(
		String imageName,
		PXThumbnailParam thumbnailParam) throws IOException, PXImageException
	{
		File createCachedThumbnailFile = null;

		if ((imageName != null) && (thumbnailParam != null))
		{
			File anImageFile = this.getImageFile( imageName);

			createCachedThumbnailFile = this.createCachedThumbnail(
				anImageFile,
				this.getThumbnailDirectory(),
				thumbnailParam);
		}
		return createCachedThumbnailFile;
	}

	private File getCachedRotationFileForImageNamed(
		String imageName,
		PXImageRotator.RotateType thumbnailRotation)
	{
		File getCachedRotationFile = null;

		if ((imageName != null) && (thumbnailRotation != null))
		{
			File aFilePath = this.rotationFilePath(
				imageName,
				this.getThumbnailDirectory(),
				thumbnailRotation);

			if ((aFilePath != null) && (aFilePath.isFile()))
			{
				getCachedRotationFile = aFilePath;
			}
		}
		return getCachedRotationFile;
	}

	private File createCachedRotationFileForImageNamed(
		String imageName,
		PXImageRotator.RotateType thumbnailRotation) throws PXImageException
	{
		File createCachedRotationFile = null;

		if ((imageName != null) && (thumbnailRotation != null))
		{
			File anImageFile = this.getImageFile( imageName);

			createCachedRotationFile = this.createCachedRotation(
				anImageFile,
				this.getThumbnailDirectory(),
				thumbnailRotation);
		}
		return createCachedRotationFile;
	}

	private File getImageFile(String imageName)
	{
		File getImageFile = null;
		if (imageName != null)
		{
			File anImageDirectory = this.getImageDirectory();

			if (anImageDirectory != null)
			{
				File anImageFile = new File( anImageDirectory, imageName);

				if ((anImageFile.isFile()) && (anImageFile.canRead()))
				{
					getImageFile = anImageFile;
				}
				else
				{
					LOG.warn( "file.encoding: "
						+ System.getProperty( "file.encoding"));

					LOG.warn( "could not read image file: " + imageName);
				}
			}
		}
		return getImageFile;
	}

	/**
	 * before attempting a transform on imageName, check to see if an error has
	 * already been recorded for transforms against that imageName
	 * 
	 * @return true if an error has been previously recorded, false otherwise
	 */
	private boolean hasTransformError(String imageName)
	{
		boolean hasTransformError = false;

		if (imageName != null)
		{
			File anErrorFile = this.getTransformErrorFile( imageName);
			if ((anErrorFile != null) && (anErrorFile.exists()))
			{
				hasTransformError = true;
			}
		}
		return hasTransformError;
	}

	/**
	 * an error was detected in applying a image transform to source image
	 * imageName. Record an indicator for future checking N.B. this method is too
	 * low level to allow raise exception
	 */
	private void recordTransformError(String imageName)
	{
		if (imageName != null)
		{
			File anErrorFile = this.getTransformErrorFile( imageName);
			if (anErrorFile != null)
			{
				try
				{
					// will fail silently if file already exists
					anErrorFile.createNewFile();
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
				}
			}
		}
	}

	/**
	 * @return the file path for a TransformError on imageName, whether it exists
	 *         or not
	 */
	private File getTransformErrorFile(String imageName)
	{
		File getTransformErrorFile = null;

		if (imageName != null)
		{
			File aThumbnailDir = this.getThumbnailDirectory();
			if (aThumbnailDir != null)
			{
				String anErrorFileName = imageName + TRANSFORM_ERROR_SUFFIX;
				getTransformErrorFile = new File( aThumbnailDir, anErrorFileName);
			}
		}
		return getTransformErrorFile;
	}

	/**
	 * before attempting to extract metadata from imageName, check to see if an
	 * error has already been recorded for meta extractions against that
	 * imageName
	 * 
	 * @return true if an error has been previously recorded, false otherwise
	 */
	private boolean hasMetaExtractError(String imageName)
	{
		boolean hasMetaExtractError = false;

		if (imageName != null)
		{
			File anErrorFile = this.getMetaExtractErrorFile( imageName);
			if ((anErrorFile != null) && (anErrorFile.exists()))
			{
				hasMetaExtractError = true;
			}
		}
		return hasMetaExtractError;
	}

	/**
	 * an error was detected in applying a image transform to source image
	 * imageName. Record an indicator for future checking
	 */
	private void recordMetaExtractError(String imageName)
	{
		if (imageName != null)
		{
			File anErrorFile = this.getMetaExtractErrorFile( imageName);
			if (anErrorFile != null)
			{
				try
				{
					// will fail silently if file already exists
					anErrorFile.createNewFile();
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
				}
			}
		}
	}

	/**
	 * @return the file path for a MetaExtractError on imageName, whether it
	 *         exists or not
	 */
	private File getMetaExtractErrorFile(String imageName)
	{
		File getMetaExtractErrorFile = null;

		if (imageName != null)
		{
			File aThumbnailDir = this.getThumbnailDirectory();
			if (aThumbnailDir != null)
			{
				String anErrorFileName = imageName + META_EXTRACT_ERROR_SUFFIX;
				getMetaExtractErrorFile = new File( aThumbnailDir, anErrorFileName);
			}
		}
		return getMetaExtractErrorFile;
	}
}