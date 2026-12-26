// $Id: PXAlbumArchive.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;

import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXStringBundle;
import org.pixory.pxfoundation.PXZip;

import org.pixory.pximage.PXFileImage;

/**
 * each instance will reflect the state of the album as it was upon the first
 * invocation of one of the PXAlbumArchive query methods; it will not evolve
 * along with changes in the albumContent. You should create a new instance each
 * time you suspect an album may have changed
 */
public class PXAlbumArchive extends Object
{
	private static final Log LOG = LogFactory.getLog( PXAlbumArchive.class);

	public static final String DESCRIPTION_ALBUM_NAME_KEY = "album-name-label";
	public static final String DESCRIPTION_NUM_IMAGES_KEY = "num-images-label";
	public static final String DESCRIPTION_SIZE_KEY = "archive-size-label";
	public static final String DESCRIPTION_ARCHIVE_NAME_KEY = "archive-name-label";

	private static final String ARCHIVE_EXTENSION = ".zip";

	private PXAlbumContent _albumContent;
	private File[] _imageFiles;
	private File _archiveFile;
	/**
	 * this is the raw, unlocalized, description
	 */
	private Map _description;

	public PXAlbumArchive(PXAlbumContent albumContent)
	{
		if (albumContent != null)
		{
			_albumContent = albumContent;
		}
		else
		{
			String aMessage = "PXAlbumArchive() does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public String getArchiveName()
	{
		return _albumContent.getDisplayName() + ARCHIVE_EXTENSION;
	}

	/**
	 * triggers the actual creation of an archive
	 * 
	 * @return
	 */
	public File getArchiveFile(File archiveDirectory)
	{
		if (_archiveFile == null)
		{

			if ((archiveDirectory != null) && (archiveDirectory.isDirectory()))
			{
				File[] someFiles = this.getImageFiles();

				if ((someFiles != null) && (someFiles.length > 0))
				{
					String anArchiveName = this.getArchiveName();
					File aDestinationFile = new File(
						archiveDirectory,
						anArchiveName);
					PXZip theZipper = PXZip.getInstance();

					try
					{
						_archiveFile = theZipper.zip(
							null,
							someFiles,
							aDestinationFile);
					}
					catch (Exception e)
					{
						LOG.warn( null, e);
					}
				}
			}
			else
			{
				String aMessage = archiveDirectory + " is not a valid directory";
				throw new IllegalArgumentException( aMessage);
			}
		}
		return _archiveFile;
	}

	public void delete()
	{
		if ((_archiveFile != null) && (_archiveFile.exists()))
		{
			_archiveFile.delete();
		}
	}

	/**
	 * @return a Map of String keys and values, human readable description of
	 *         archive. This will not trigger the actual creation of the archive
	 */
	public Map getDescriptionMap(Locale locale_)
	{
		Map getDescription = null;
		Map rawDescription = this.getDescriptionMap();
		PXStringBundle stringBundle = getStringBundle( locale_);

		if ((rawDescription != null) && (stringBundle != null))
		{
			getDescription = new HashMap( rawDescription.size());

			Set entrySet = rawDescription.entrySet();
			Iterator entryIterator = entrySet.iterator();
			while (entryIterator.hasNext())
			{
				Map.Entry entry = (Map.Entry) entryIterator.next();
				String localizedKey = stringBundle.getString( (String) entry.getKey());

				getDescription.put( localizedKey, entry.getValue());
			}
		}

		return getDescription;
	}

	/**
	 * @return the raw, unlocalized, description
	 */
	public Map getDescriptionMap()
	{
		if (_description == null)
		{
			_description = new HashMap();

			File[] archiveFiles = this.getImageFiles();
			String countDescription = "0";

			if ((archiveFiles != null) && (archiveFiles.length > 0))
			{
				countDescription = Integer.toString( archiveFiles.length);
			}
			_description.put( DESCRIPTION_NUM_IMAGES_KEY, countDescription);

			long archiveSize = PXFileUtility.getSize( archiveFiles);
			String archiveSizeDescription = "approx. " + archiveSize / 1000000
				+ " MB";

			_description.put( DESCRIPTION_SIZE_KEY, archiveSizeDescription);

			String archiveName = "'" + this.getArchiveName() + "'";

			_description.put( DESCRIPTION_ARCHIVE_NAME_KEY, archiveName);
			_description.put(
				DESCRIPTION_ALBUM_NAME_KEY,
				_albumContent.getDisplayName());

		}
		return _description;
	}

	/**
	 * @param key_
	 *           raw, unlocalized, key
	 */
	public String getDescriptionValue(String key_)
	{
		String getDescriptionValue = null;

		if (key_ != null)
		{
			Map description = this.getDescriptionMap();
			if (description != null)
			{
				getDescriptionValue = (String) description.get( key_);
			}
		}
		return getDescriptionValue;
	}

	public String getLocalizedDescriptionKey(String key_, Locale locale_)
	{
		String getLocalizedKey = null;

		if (key_ != null)
		{
			PXStringBundle strings = getStringBundle( locale_);
			if (strings != null)
			{
				getLocalizedKey = strings.getString( key_);
			}
		}
		return getLocalizedKey;
	}

	public String getShortDescription(Locale locale_)
	{
		StringBuffer descriptionBuffer = new StringBuffer();

		descriptionBuffer.append( this.getDescriptionValue( DESCRIPTION_ARCHIVE_NAME_KEY));
		descriptionBuffer.append( "; ");
		descriptionBuffer.append( this.getLocalizedDescriptionKey(
			DESCRIPTION_NUM_IMAGES_KEY,
			locale_));
		descriptionBuffer.append( ": ");
		descriptionBuffer.append( this.getDescriptionValue( DESCRIPTION_NUM_IMAGES_KEY));
		descriptionBuffer.append( "; ");
		descriptionBuffer.append( this.getDescriptionValue( DESCRIPTION_SIZE_KEY));

		return descriptionBuffer.toString();
	}

	public boolean isEmpty()
	{
		boolean isEmpty = true;
		File[] someImageFiles = this.getImageFiles();

		if ((someImageFiles != null) && (someImageFiles.length > 0))
		{
			isEmpty = false;
		}
		return isEmpty;
	}

	private File[] getImageFiles()
	{
		if (_imageFiles == null)
		{
			List somePhotos = _albumContent.getNonPrivatePhotos();

			if ((somePhotos != null) && (somePhotos.size() > 0))
			{
				_imageFiles = new File[somePhotos.size()];

				for (int i = 0; i < somePhotos.size(); i++)
				{
					PXPhoto aPhoto = (PXPhoto) somePhotos.get( i);

					try
					{
						PXFileImage anImage = aPhoto.getImage();

						if (anImage != null)
						{
							_imageFiles[i] = anImage.getFile();
						}
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}

				}
			}
		}
		return _imageFiles;
	}

	private static PXStringBundle getStringBundle(Locale locale_)
	{
		Validate.notNull( locale_);

		PXStringBundle getStringBundle = null;

		try
		{
			getStringBundle = PXStringBundle.getBundle(
				PXAlbumArchive.class,
				locale_);
		}
		catch (MissingResourceException e)
		{
			LOG.warn( null, e);
		}

		return getStringBundle;
	}

}