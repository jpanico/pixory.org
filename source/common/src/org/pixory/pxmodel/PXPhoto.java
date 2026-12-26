// $Id: PXPhoto.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.File;
import java.io.FileWriter;
import java.util.Comparator;
import java.util.Date;

import org.apache.commons.collections.comparators.ReverseComparator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pximage.PXFileImage;
import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXImageMetadata;

import org.pixory.pxmodel.types.ImageDateSource;
import org.pixory.pxmodel.types.ImageRotation;

/**
 * PXPhotos do not know where they live. Only the album knows where everything
 * lives
 */
public final class PXPhoto extends Photo
{
	private static final Log LOG = LogFactory.getLog( PXPhoto.class);

	public static final ImageRotation DEFAULT_IMAGE_ROTATION = ImageRotation.ROTATE_0;
	public static final int MAX_CAPTION_LENGTH = 90;
	public static final Comparator DATE_ASCENDING_COMPARATOR = DateComparator.getInstance();
	public static final Comparator DATE_DESCENDING_COMPARATOR = new ReverseComparator(
		DATE_ASCENDING_COMPARATOR);
	public static final Comparator FILENAME_ASCENDING_COMPARATOR = FilenameComparator.getInstance();
	public static final Comparator FILENAME_DESCENDING_COMPARATOR = new ReverseComparator(
		FILENAME_ASCENDING_COMPARATOR);

	private PXAlbumContent _albumContent;
	private PXFileImage _image;
	private PXFileImage _sourceImage;

	public PXPhoto()
	{
		this.init( null);
	}

	public PXPhoto(PXPhoto source)
	{
		this.init( source);
	}

	public PXPhoto(String name, PXAlbumContent albumContent)
	{
		this.init( null);

		this.setName( name);
		this.setAlbumContent( albumContent);
	}

	private void init(PXPhoto source)
	{
		if (source != null)
		{
			Date aSourceDate = source.getLastModified();
			Date aDate = (aSourceDate != null ? new Date( aSourceDate.getTime())
				: new Date());

			this.setLastModified( aDate);
			this.setName( source.getName());
			this.setCaption( source.getCaption());
			this.setNarrative( source.getNarrative());
			this.setImageRotation( source.getImageRotation());
		}
		else
		{
			this.setLastModified( new Date());
			this.setName( "");
			this.setCaption( "");
			this.setNarrative( "");
			this.setImageRotation( DEFAULT_IMAGE_ROTATION);
		}
	}

	public PXAlbumContent getAlbumContent()
	{
		return _albumContent;
	}

	void setAlbumContent(PXAlbumContent albumContent)
	{
		_albumContent = albumContent;
	}

	/**
	 * overrides the super to decache image
	 */
	public void setImageRotation(
		org.pixory.pxmodel.types.ImageRotation imageRotation)
	{
		super.setImageRotation( imageRotation);
		_image = null;
	}

	/**
	 * call this method from domain code, as opposed to setImageDate, which is
	 * called by the binding framework
	 */
	public void setExternalImageDate(Date date)
	{
		this.setImageDate( date);

		PXAlbumContent anAlbumContent = this.getAlbumContent();
		if (anAlbumContent != null)
		{
			Boolean anAutoOrdered = anAlbumContent.getAutoOrdered();
			if ((anAutoOrdered != null) && (anAutoOrdered.booleanValue() == true))
			{
				anAlbumContent.readdPhoto( this);
			}
		}
	}

	/**
	 * overrides the super implementation to guarantee that there is always some
	 * image date
	 */
	public Date getImageDate()
	{
		if (super.getImageDate() == null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();
			ImageDateSource anImageDateSource = null;

			if (anAlbumContent != null)
			{
				anImageDateSource = anAlbumContent.getDefaultImageDateSource();
			}

			if (anImageDateSource != null)
			{
				this.setImageDateFromSource( anImageDateSource, false);
			}
			// file is guaranteed to be there, so it's our fallback
			else
			{
				this.setImageDateFromFile( false);
			}
		}
		return super.getImageDate();
	}

	public void setImageDateFromSource(
		ImageDateSource dateSource,
		boolean external)
	{
		if (dateSource == ImageDateSource.FILE)
		{
			this.setImageDateFromFile( external);
		}
		else if (dateSource == ImageDateSource.METADATA)
		{
			this.setImageDateFromMetadata( external);
		}
	}

	public void setImageDateFromFile(boolean external)
	{
		try
		{
			Date anImageDate = this.getFileDate();
			if (external)
			{
				this.setExternalImageDate( anImageDate);
			}
			else
			{
				this.setImageDate( anImageDate);
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	/**
	 * is there is no date found in the metadata, will set date from the file
	 * will set date from the file
	 */
	public void setImageDateFromMetadata(boolean external)
	{
		try
		{
			Date aMetadataDate = this.getMetadataDate();

			if (aMetadataDate == null)
			{
				aMetadataDate = this.getFileDate();
			}
			if (external)
			{
				this.setExternalImageDate( aMetadataDate);
			}
			else
			{
				this.setImageDate( aMetadataDate);
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	/**
	 * overrides the super implementation in order to silently truncate to limit
	 */
	public String getCaption()
	{
		String getCaption = super.getCaption();

		if ((getCaption != null) && (getCaption.length() > MAX_CAPTION_LENGTH))
		{
			getCaption = getCaption.substring( 0, MAX_CAPTION_LENGTH);
		}
		return getCaption;
	}

	/**
	 * overrides the super implementation in order to silently truncate to limit
	 */
	public void setCaption(String caption)
	{
		String aCaption = caption;

		if ((aCaption != null) && (aCaption.length() > MAX_CAPTION_LENGTH))
		{
			aCaption = aCaption.substring( 0, MAX_CAPTION_LENGTH);
		}
		super.setCaption( aCaption);
	}

	/**
	 * overrides the super implementation in order to clear any PXAlbumContent
	 * level caches of photos
	 */
	public void setIsPrivate(java.lang.Boolean isPrivate)
	{
		super.setIsPrivate( isPrivate);

		PXAlbumContent anAlbum = this.getAlbumContent();
		if (anAlbum != null)
		{
			anAlbum.decachePhotoCollections();
		}
	}

	/**
	 * converts the super getIsPrivate() into a primitive
	 * 
	 * @return true only if super getIsPrivate.equals(Boolean.TRUE)
	 */
	public boolean getIsPrivateValue()
	{
		boolean getIsPrivateValue = false;
		Boolean aBoolean = super.getIsPrivate();

		if ((aBoolean != null) && (aBoolean.booleanValue()))
		{
			getIsPrivateValue = true;
		}
		return getIsPrivateValue;
	}

	/**
	 * @return the full sized image subject to possible rotation set via the
	 *         rotation property of this class. This is the same as sourceImage
	 *         if no rotation (ROTATE_0) has been set
	 */
	public PXFileImage getImage() throws PXAlbumException
	{
		if (_image == null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();

			if (anAlbumContent != null)
			{
				ImageRotation aRotation = this.getImageRotation();

				_image = anAlbumContent.getImageForPhoto( this, aRotation);
			}
		}
		return _image;
	}

	/**
	 * @return the orginal image represented by this photo. Use this image when
	 *         interrogating for image properties
	 */
	public PXFileImage getSourceImage() throws PXAlbumException
	{
		if (_sourceImage == null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();

			if (anAlbumContent != null)
			{
				_sourceImage = anAlbumContent.getImageForPhoto(
					this,
					ImageRotation.ROTATE_0);
			}
		}
		return _sourceImage;
	}

	public PXImageMetadata getImageMetadata() throws PXAlbumException
	{
		PXImageMetadata getImageMetadata = null;
		PXAlbumContent albumeContent = this.getAlbumContent();

		if (albumeContent != null)
		{
			getImageMetadata = albumeContent.getMetadataForPhoto( this);
		}
		return getImageMetadata;
	}

	public Date getFileDate() throws PXAlbumException
	{
		Date getFileDate = null;
		PXFileImage aSourceImage = this.getSourceImage();

		if (aSourceImage != null)
		{
			try
			{
				getFileDate = aSourceImage.getFileDate();
			}
			catch (Exception anException)
			{
				throw new PXAlbumException( anException);
			}
		}
		return getFileDate;
	}

	public Date getMetadataDate() throws PXAlbumException
	{
		Date getMetadataDate = null;
		PXImageMetadata aMetadata = this.getImageMetadata();

		if (aMetadata != null)
		{
			getMetadataDate = aMetadata.getDateFromExtendedMetadata();
		}
		return getMetadataDate;
	}

	/**
	 * page numbers are 0's based and are an index of this photo in the sequence
	 * of _all_ photos
	 */
	public int getPageNumber()
	{
		int getPageNumber = -1;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			getPageNumber = anAlbumContent.indexOfPhoto( this);
		}
		return getPageNumber;
	}

	/**
	 * display numbers are 1's based and are an index of this photo in the
	 * sequence of displayed (nonPrivate right now) photos in the album
	 */
	public int getDisplayNumber()
	{
		int getDisplayNumber = -1;
		PXAlbumContent anAlbum = this.getAlbumContent();

		if (anAlbum != null)
		{
			getDisplayNumber = anAlbum.getNonPrivateDisplayNumber( this);
		}
		return getDisplayNumber;
	}

	/**
	 * @return returned thumbnail has PXImageQuality inherited from album
	 */
	public PXImage getThumbnail(int size) throws PXAlbumException
	{
		PXImage getThumbnail = null;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			ImageRotation aRotation = this.getImageRotation();

			getThumbnail = anAlbumContent.getThumbnailForPhoto(
				this,
				size,
				aRotation);
		}
		return getThumbnail;
	}

	public boolean hasText()
	{
		boolean hasText = false;

		String aCaption = this.getCaption();
		String aNarrative = this.getNarrative();

		int aCaptionLength = 0;
		int aNarrativeLength = 0;

		if (aCaption != null)
		{
			aCaptionLength = aCaption.trim().length();
		}

		if (aNarrative != null)
		{
			aNarrativeLength = aNarrative.trim().length();
		}

		if ((aCaptionLength > 0) || (aNarrativeLength > 0))
		{
			hasText = true;
		}

		return hasText;
	}

	public void saveToFile(File file) throws PXAlbumException
	{
		if (file != null)
		{
			try
			{
				FileWriter aWriter = new FileWriter( file);

				this.validate();
				this.marshal( aWriter);
				aWriter.close();
			}
			catch (Exception anException)
			{
				throw new PXAlbumException( anException);
			}
		}
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXPhoto)
		{
			PXPhoto aPhoto = (PXPhoto) object;
			PXAlbumContent anAlbumContent = aPhoto.getAlbumContent();
			PXAlbumContent thisAlbumContent = this.getAlbumContent();
			String aPhotoName = aPhoto.getName();
			String thisName = this.getName();

			equals = (thisAlbumContent != null ? thisAlbumContent.equals( anAlbumContent)
				: anAlbumContent == null)
				&& (thisName != null ? thisName.equals( aPhotoName)
					: aPhotoName == null);
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;
		PXAlbumContent thisAlbumContent = this.getAlbumContent();
		String thisName = this.getName();

		hashCode = 37 * hashCode
			+ (thisAlbumContent != null ? thisAlbumContent.hashCode() : 0);
		hashCode = 37 * hashCode + (thisName != null ? thisName.hashCode() : 0);

		return hashCode;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( super.toString());
		toStringBuffer.append( "[");
		toStringBuffer.append( "album=");
		toStringBuffer.append( this.getAlbumContent());
		toStringBuffer.append( ", name=");
		toStringBuffer.append( this.getName());
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	/**
	 * orders photos by ascending date
	 */
	public static class DateComparator extends Object implements Comparator
	{
		private static final Log LOG = LogFactory.getLog( DateComparator.class);

		private static final DateComparator _instance = new DateComparator();

		public static DateComparator getInstance()
		{
			return _instance;
		}

		private DateComparator()
		{
		}

		public int compare(Object source, Object target)
		{
			int compare = 0;

			Date aSourceDate = ((PXPhoto) source).getImageDate();
			Date aTargetDate = ((PXPhoto) target).getImageDate();

			if (aSourceDate != null)
			{
				if (aTargetDate != null)
				{
					compare = aSourceDate.compareTo( aTargetDate);
				}
				else
				{
					compare = 1;
				}
			}
			else
			{
				if (aTargetDate != null)
				{
					compare = -1;
				}
			}
			return compare;
		}

		public boolean equals(Object object)
		{
			return (this == object);
		}
	}

	/**
	 * orders photos by filename (lexical) ascending
	 */
	public static class FilenameComparator extends Object implements Comparator
	{
		private static final Log LOG = LogFactory.getLog( FilenameComparator.class);

		private static final FilenameComparator _instance = new FilenameComparator();

		public static FilenameComparator getInstance()
		{
			return _instance;
		}

		private FilenameComparator()
		{
		}

		public int compare(Object source, Object target)
		{
			int compare = 0;

			String aSourceFilename = ((PXPhoto) source).getName();
			String aTargetFilename = ((PXPhoto) target).getName();

			if (aSourceFilename != null)
			{
				if (aTargetFilename != null)
				{
					compare = aSourceFilename.compareTo( aTargetFilename);
				}
				else
				{
					compare = 1;
				}
			}
			else
			{
				if (aTargetFilename != null)
				{
					compare = -1;
				}
			}
			return compare;
		}

		public boolean equals(Object object)
		{
			return (this == object);
		}
	}

}