// $Id: PXAlbumContent.java,v 1.6 2004/11/18 10:13:36 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.exolab.castor.xml.MarshalException;
import org.exolab.castor.xml.Marshaller;
import org.exolab.castor.xml.Unmarshaller;

import org.pixory.pxfoundation.PXArrayUtility;
import org.pixory.pxfoundation.PXDateUtility;
import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.PXPathUtility;
import org.pixory.pxfoundation.PXUUIDHexGenerator;
import org.pixory.pxfoundation.SZNotification;
import org.pixory.pxfoundation.SZQualifier;

import org.pixory.pximage.PXFileImage;
import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXImageException;
import org.pixory.pximage.PXImageManager;
import org.pixory.pximage.PXImageManagerException;
import org.pixory.pximage.PXImageMetadata;
import org.pixory.pximage.PXImageRotator;
import org.pixory.pximage.PXThumbnailParam;

import org.pixory.pxmodel.types.ImageDateSource;
import org.pixory.pxmodel.types.ImageRotation;
import org.pixory.pxmodel.types.PageOrdering;
import org.pixory.pxmodel.types.PageSortOrdering;

/**
 * This class caches the 'non-private' photos, a filtered collection of the
 * underlying photos. So:
 * 
 * 1) No client should hit the PhotoAlbum directly with any call that would
 * modify the underlying photo collection-- doing so could lead to cache
 * incoherence. It would be nice to enforce this through the language, but it's
 * maybe not practical with Castor
 * 
 * 2) Any call that modifies, in any way, the underlying photo[] must invalidate
 * any cached shadows of that collection (such as 'non-private' photos)
 *  
 */
public final class PXAlbumContent extends PhotoAlbum implements PXAlbum
{
	private static final Log LOG = LogFactory.getLog( PXAlbumContent.class);

	/** this notification is posted everytime the album is saved */
	public static final String NOTIFICATION_NAME_DID_SAVE = "did.save";

	public static final String ALBUM_META_FILE_EXTENSION = ".alb";
	public static final String ALBUM_TRASH_DIRECTORY_NAME = "trash";
	public static final String SCHEMA_VERSION = "1_1";

	public static final String DEFAULT_NARRATIVE = "";
	public static final Boolean DEFAULT_IS_PUBLIC = Boolean.FALSE;
	/**
	 * I was too lazy to do this properly and set up a typesafe enum
	 */
	public static final String PUBLIC_SHARE_METHOD = "public";
	public static final String URL_SHARE_METHOD = "url";
	public static final String LIST_SHARE_METHOD = "list";
	public static final String PRIVATE_SHARE_METHOD = "private";

	public static final String DEFAULT_SHARE_METHOD = URL_SHARE_METHOD;

	public static final Boolean DEFAULT_AUTO_ORDERED = Boolean.TRUE;
	public static final ImageDateSource DEFAULT_IMAGE_DATE_SOURCE = ImageDateSource.FILE;
	public static final PageOrdering DEFAULT_PAGE_ORDERING = PageOrdering.IMAGEDATE;
	public static final PageSortOrdering DEFAULT_PAGE_SORT_ORDERING = PageSortOrdering.ASCENDING;
	public static final Boolean DEFAULT_INCLUDE_IMAGE_PROPERTIES = Boolean.FALSE;
	public static final Boolean DEFAULT_INCLUDE_IMAGE_METADATA = Boolean.FALSE;
	public static final Boolean DEFAULT_DISPLAY_FILENAMES = Boolean.FALSE;

	public static final Integer DEFAULT_ALBUM_PAGE_IMAGE_SIZE = new Integer( 480);
	public static final Integer DEFAULT_ALBUM_INDEX_IMAGE_SIZE = new Integer(
		200);
	public static final Integer DEFAULT_ALBUM_INDEX_NUM_ROWS = new Integer( 3);
	public static final Integer DEFAULT_ALBUM_INDEX_NUM_COLUMNS = new Integer( 3);
	public static final Boolean DEFAULT_ALBUM_INDEX_DISPLAY_PAGENUMBERS = Boolean.FALSE;

	private static final String TRASH_DATE_FORMAT_STRING = "yy.MM.dd.HH.mm.ss";
	private static final DateFormat TRASH_DATE_FORMAT = new SimpleDateFormat(
		TRASH_DATE_FORMAT_STRING);

	private static final String CHARACTER_ENCODING = "UTF-8";
	private static final SZQualifier NONPRIVATE_PHOTO_QUALIFIER = new SZQualifier.Not(
		new SZQualifier.KeyValue( "isPrivate", SZQualifier.Equal, Boolean.TRUE));

	private static String _schemaVersion;
	private static String _metafileRegex;
	private static Unmarshaller _unmarshaller;

	private File _albumMetaDirectory;
	/**
	 * xml file in the ALBUM_META_DIRECTORY that contains the PhotoAlbum
	 * specification
	 */
	private File _albumMetaFile;
	/**
	 * path of the directory that houses all the image files and the
	 * ALBUM_META_DIRECTORY subdirectory
	 */
	private File _albumPath;
	/**
	 * Persistent property from the super, or if null from there, derived from
	 * the album directory name
	 */
	private String _displayName;
	private PXImageManager _imageManager;
	private File _albumTrashDirectory;

	/**
	 * cached view of the underlying photo[] filtered for 'isPrivate' property
	 */
	private List _nonPrivatePhotos;

	/** state of synchronization with filesystem */
	private long _lastSynchronized;

	/*
	 * set default values that can be overwritten by unmarshaller ; ideally this
	 * wouldn't be public, but had to for JAXB
	 */
	public PXAlbumContent()
	{
		this.init();
	}

	public PXAlbumContent(PXAlbumContent source)
	{
		this.init( source);

		Photo[] somePhotos = source.getPhoto();

		for (int i = 0; i < somePhotos.length; i++)
		{
			PXPhoto aPhoto = new PXPhoto( (PXPhoto) somePhotos[i]);

			aPhoto.setAlbumContent( this);

			super.addPhoto( aPhoto);
		}
	}

	private static String getSchemaVersion()
	{
		return SCHEMA_VERSION;
	}

	/**
	 * N.B. this is the only valid way to get an album-- do not use the
	 * constructor
	 */
	static PXAlbumContent albumAtPath(File albumPath) throws PXAlbumException
	{
		PXAlbumContent albumAtPath = null;

		if (albumPath != null)
		{
			if (isValidAlbumPath( albumPath))
			{
				File aMetaFile = albumMetaFileForAlbumPath( albumPath);
				if (aMetaFile != null)
				{
					albumAtPath = albumFromMetaFile( aMetaFile);
				}
				else
				{
					albumAtPath = new PXAlbumContent();
				}

				albumAtPath.setAlbumPath( albumPath);
				albumAtPath.ensureSynchronized();
			}
			else
			{
				IllegalArgumentException aBaseException = new IllegalArgumentException(
					albumPath + " is not a valid album path");
				throw new PXAlbumException( aBaseException);
			}
		}
		else
		{
			IllegalArgumentException aBaseException = new IllegalArgumentException(
				"PXAlbumContent.getAlbumAtPath does not accept null arguments");
			throw new PXAlbumException( aBaseException);
		}
		return albumAtPath;
	}

	static File albumPathForMetafile(File metafile)
	{
		File albumPath = null;

		if (metafile != null)
		{
			String aPathString = metafile.getAbsolutePath();

			aPathString = PXPathUtility.pathByRemovingLastPathComponent( aPathString);

			if (aPathString.endsWith( ALBUM_META_DIRECTORY))
			{
				aPathString = PXPathUtility.pathByRemovingLastPathComponent( aPathString);
				if (aPathString != null)
				{
					albumPath = new File( aPathString);
				}
			}
		}
		return albumPath;
	}

	private static boolean isValidAlbumPath(File path)
	{
		boolean isValidAlbumPath = false;

		if (path != null)
		{
			FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();

			if (anAlbumFileFilter != null)
			{
				if (anAlbumFileFilter.accept( path))
				{
					isValidAlbumPath = true;
				}
			}
		}
		return isValidAlbumPath;
	}

	private static String getMetafileRegex()
	{
		if (_metafileRegex == null)
		{
			_metafileRegex = getMetafileName( ".*");
		}
		return _metafileRegex;
	}

	/** @return the name of the metafile for a given albumId */
	static String getMetafileName(String albumId)
	{
		String getMetafileName = null;

		if (albumId != null)
		{
			String aSchemaVersion = getSchemaVersion();

			getMetafileName = albumId + "_" + aSchemaVersion
				+ ALBUM_META_FILE_EXTENSION;
		}
		return getMetafileName;
	}

	/**
	 * performs a search to find an *existing* metafile that matches the regex;
	 * 
	 * @return null if no matching file exists
	 */
	static File albumMetaFileForAlbumPath(File albumPath)
	{
		File albumMetaFile = null;

		if (albumPath != null)
		{
			File anAlbumMetaDirectory = albumMetaDirectoryForAlbumPath( albumPath);
			if (anAlbumMetaDirectory != null)
			{
				String aMetafileRegex = getMetafileRegex();

				albumMetaFile = PXFileUtility.fileMatching(
					anAlbumMetaDirectory,
					aMetafileRegex);
			}
		}
		return albumMetaFile;
	}

	/**
	 * constructs a filepath to the metafile for a given albumPath and albumId.
	 * 
	 * @return the contructed File, regardless of whether or not it exists
	 */
	static File albumMetaFileForAlbumId(File albumPath, String albumId)
	{
		File albumMetaFile = null;

		if ((albumPath != null) && (albumId != null))
		{
			File anAlbumMetaDirectory = albumMetaDirectoryForAlbumPath( albumPath);
			String aMetafileName = getMetafileName( albumId);

			if ((anAlbumMetaDirectory != null) && (aMetafileName != null))
			{
				albumMetaFile = new File( anAlbumMetaDirectory, aMetafileName);
			}
		}
		return albumMetaFile;
	}

	/**
	 * constructs a filepath to the meta directory for a given albumPath assumes
	 * that albumPath is valid albumPath (does no further checking)
	 * 
	 * @return the contructed File, regardless of whether or not it exists
	 */
	private static File albumMetaDirectoryForAlbumPath(File albumPath)
	{
		File albumMetaDirectory = null;

		if (albumPath != null)
		{
			albumMetaDirectory = new File( albumPath, ALBUM_META_DIRECTORY);
		}
		return albumMetaDirectory;
	}

	/**
	 * N.B. the Unmarshaller is supposedly thread-safe
	 */
	private static synchronized Unmarshaller getUnmarshaller()
	{
		if (_unmarshaller == null)
		{
			_unmarshaller = new PXUnmarshaller( PXAlbumContent.class);
		}
		return _unmarshaller;
	}

	/**
	 * contract here is to only pass in Files you know exist
	 */
	private static PXAlbumContent albumFromMetaFile(File metaFile_)
		throws PXAlbumException
	{
		PXAlbumContent albumFromMetaFile = null;

		if (metaFile_ != null)
		{
			FileInputStream fileStream = null;
			Reader fileReader = null;

			try
			{
				fileStream = new FileInputStream( metaFile_);
				fileReader = new InputStreamReader( fileStream, CHARACTER_ENCODING);

				Unmarshaller anUnmarshaller = getUnmarshaller();

				albumFromMetaFile = (PXAlbumContent) anUnmarshaller.unmarshal( fileReader);
			}
			catch (Exception anException)
			{
				throw new PXAlbumException( anException);
			}
			finally
			{
				if (fileReader != null)
				{
					try
					{
						fileReader.close();
					}
					catch (IOException e)
					{
						LOG.warn( null, e);
					}
				}
				else if (fileStream != null)
				{
					try
					{
						fileStream.close();
					}
					catch (IOException e)
					{
						LOG.warn( null, e);
					}
				}
			}
		}
		return albumFromMetaFile;
	}

	private static String fileNameForTrash(PXPhoto photo)
	{
		String fileNameForTrash = null;

		if (photo != null)
		{
			String aName = photo.getName();
			if (aName == null)
			{
				aName = "noname";
			}

			Date now = new Date();

			fileNameForTrash = aName + "_" + TRASH_DATE_FORMAT.format( now)
				+ ".xml";
		}
		return fileNameForTrash;
	}

	protected void init()
	{
		Date aDefaultDate = new Date();

		this.setId( PXUUIDHexGenerator.getDefaultGenerator().generate());
		this.setDate( aDefaultDate);
		this.setLastModified( aDefaultDate);
		this.setNarrative( DEFAULT_NARRATIVE);
		this.setIsPublic( DEFAULT_IS_PUBLIC);
		this.setAutoOrdered( DEFAULT_AUTO_ORDERED);
		this.setAlbumPageImageSize( DEFAULT_ALBUM_PAGE_IMAGE_SIZE);
		this.setAlbumIndexImageSize( DEFAULT_ALBUM_INDEX_IMAGE_SIZE);
		this.setAlbumIndexNumRows( DEFAULT_ALBUM_INDEX_NUM_ROWS);
		this.setAlbumIndexNumColumns( DEFAULT_ALBUM_INDEX_NUM_COLUMNS);
		this.setAlbumIndexDisplayPageNumbers( DEFAULT_ALBUM_INDEX_DISPLAY_PAGENUMBERS);

		this.setDefaultImageDateSource( DEFAULT_IMAGE_DATE_SOURCE);
		this.setPageOrdering( DEFAULT_PAGE_ORDERING);
		this.setPageSortOrdering( DEFAULT_PAGE_SORT_ORDERING);
		this.setIncludeImageProperties( DEFAULT_INCLUDE_IMAGE_PROPERTIES);
		this.setIncludeImageMetadata( DEFAULT_INCLUDE_IMAGE_METADATA);
		this.setDisplayFilenames( DEFAULT_DISPLAY_FILENAMES);
	}

	protected void init(PXAlbumContent source)
	{
		if (source != null)
		{
			this.setAlbumPath( source.getAlbumPath());
			this.setDisplayName( source.getDisplayName());
			this.setId( source.getId());
			this.setDate( source.getDate());
			this.setLastModified( source.getLastModified());
			this.setNarrative( source.getNarrative());
			this.setIsPublic( source.getIsPublic());
			this.setShareMethod( source.getShareMethod());
			this.setAutoOrdered( source.getAutoOrdered());
			this.setAlbumPageImageSize( source.getAlbumPageImageSize());
			this.setAlbumIndexImageSize( source.getAlbumIndexImageSize());
			this.setAlbumIndexNumRows( source.getAlbumIndexNumRows());
			this.setAlbumIndexNumColumns( source.getAlbumIndexNumColumns());
			this.setAlbumIndexDisplayPageNumbers( source.getAlbumIndexDisplayPageNumbers());

			this.setCoverPhotoName( source.getCoverPhotoName());
			this.setDefaultImageDateSource( source.getDefaultImageDateSource());
			this.setPageOrdering( source.getPageOrdering());
			this.setPageSortOrdering( source.getPageSortOrdering());
			this.setIncludeImageProperties( source.getIncludeImageProperties());
			this.setIncludeImageMetadata( source.getIncludeImageMetadata());
			this.setDisplayFilenames( source.getDisplayFilenames());
		}
		else
		{
			LOG.warn( "null source");
		}
	}

	/**
	 * @return value is either the 'name' bean property from the underlying
	 *         PhotoAlbum, or if that is null, the last album path component
	 */
	public String getDisplayName()
	{
		if (_displayName == null)
		{
			_displayName = this.getName();
			if (_displayName == null)
			{
				File anAlbumPath = this.getAlbumPath();
				if (anAlbumPath != null)
				{
					_displayName = anAlbumPath.getName();
				}
			}
		}
		return _displayName;
	}

	public void setDisplayName(String displayName)
	{
		_displayName = displayName;
		this.setName( displayName);
	}

	public File getAlbumPath()
	{
		return _albumPath;
	}

	private void setAlbumPath(File albumPath)
	{
		_albumPath = albumPath;
	}

	/**
	 * ensures each photo in the list has albumContent
	 */
	public List getPhotos()
	{
		List getPhotos = null;
		Photo[] somePhotos = super.getPhoto();

		if ((somePhotos != null) && (somePhotos.length > 0))
		{
			getPhotos = new ArrayList();
			for (int i = 0; i < somePhotos.length; i++)
			{
				((PXPhoto) somePhotos[i]).setAlbumContent( this);
				getPhotos.add( somePhotos[i]);
			}
		}
		return getPhotos;
	}

	/**
	 * caches a view of the 'photos' property, filtered on 'isPrivate' property
	 */
	public List getNonPrivatePhotos()
	{
		if (_nonPrivatePhotos == null)
		{
			List somePhotos = this.getPhotos();

			if ((somePhotos != null) && (somePhotos.size() > 0))
			{
				_nonPrivatePhotos = (List) SZQualifier.filteredCollectionWithQualifier(
					somePhotos,
					NONPRIVATE_PHOTO_QUALIFIER);
			}
		}
		return _nonPrivatePhotos;
	}

	/**
	 * @return the size of getNonPrivatePhotos(), otherwise -1 if indeterminate
	 */
	public int getNonPrivatePhotoCount()
	{
		int getNonPrivatePhotoCount = -1;
		List somePhotos = this.getNonPrivatePhotos();

		if (somePhotos != null)
		{
			getNonPrivatePhotoCount = somePhotos.size();
		}
		return getNonPrivatePhotoCount;
	}

	/**
	 * 
	 * @return the display (page) number of the arg photo in the list of
	 *         nonPrivate photos. Display numbers are 1's based. returns -1 if
	 *         the photo is not in the list of nonPrivate photos
	 */
	public int getNonPrivateDisplayNumber(PXPhoto photo)
	{
		int getNonPrivate = -1;

		if (photo != null)
		{
			List somePhotos = this.getNonPrivatePhotos();

			if (somePhotos != null)
			{
				getNonPrivate = somePhotos.indexOf( photo);
				if (getNonPrivate > -1)
				{
					// because it's 1's based
					getNonPrivate++;
				}
			}
		}
		return getNonPrivate;
	}

	/**
	 * @param displayNumber
	 *           see getNonPrivateDisplayNumber
	 * @return corresponding PXPhoto
	 */
	public PXPhoto getNonPrivatePhotoAt(int displayNumber)
	{
		PXPhoto getNonPrivatePhotoAt = null;
		List somePhotos = this.getNonPrivatePhotos();

		if (somePhotos != null)
		{
			int aPhotoCount = somePhotos.size();
			if ((aPhotoCount > 0) && (displayNumber > 0)
				&& (displayNumber <= aPhotoCount))
			{
				getNonPrivatePhotoAt = (PXPhoto) somePhotos.get( displayNumber - 1);
			}
		}

		return getNonPrivatePhotoAt;
	}

	/**
	 * sets the date from datesource on each contained photo call this from
	 * domain code, as opposed to setDefaultImageDateSource, which is called
	 * directly only by the binding framework and has no sideeffects
	 */

	public void setExternalDefaultImageDateSource(
		ImageDateSource defaultImageDateSource_)
	{
		ImageDateSource currentDateSource = this.getDefaultImageDateSource();

		if (defaultImageDateSource_ != currentDateSource)
		{
			super.setDefaultImageDateSource( defaultImageDateSource_);

			Photo[] photos = super.getPhoto();

			if ((photos != null) && (photos.length > 0))
			{
				ArrayList photoList = PXArrayUtility.arrayListFromArray(
					photos,
					0,
					photos.length);

				if ((photoList != null) && (photoList.size() > 0))
				{
					Iterator iterator = photoList.iterator();
					while (iterator.hasNext())
					{
						PXPhoto photo = (PXPhoto) iterator.next();

						photo.setImageDateFromSource( defaultImageDateSource_, true);
					}
				}

				this.decachePhotoCollections();
			}
		}
	}

	/**
	 * clears the parent Photo[] and then adds the Photos back, via addPhoto(),
	 * one-by-one to ensure then will be properly ordered
	 *  
	 */
	private void ensurePhotosAutoOrdered() throws PXAlbumException
	{
		Boolean anAutoOrdered = this.getAutoOrdered();
		if (BooleanUtils.toBoolean( anAutoOrdered))
		{
			Photo[] somePhotos = super.getPhoto();

			if ((somePhotos != null) && (somePhotos.length > 0))
			{
				ArrayList aPhotoList = PXArrayUtility.arrayListFromArray(
					somePhotos,
					0,
					somePhotos.length);

				if ((aPhotoList != null) && (aPhotoList.size() > 0))
				{
					super.clearPhoto();

					Iterator anIterator = aPhotoList.iterator();
					while (anIterator.hasNext())
					{
						PXPhoto aPhoto = (PXPhoto) anIterator.next();

						this.addPhoto( aPhoto);
					}
				}
			}

			this.decachePhotoCollections();
		}
	}

	/**
	 * call this from domain code, as opposed to setAutoOrdered, which is called
	 * directly only by the binding framework and has no sideeffects
	 */
	public void setExternalAutoOrdered(Boolean autoOrdered)
		throws PXAlbumException
	{
		Boolean aCurrentAutoOrdered = this.getAutoOrdered();

		if (autoOrdered != aCurrentAutoOrdered)
		{
			super.setAutoOrdered( autoOrdered);
			this.ensurePhotosAutoOrdered();
		}
	}

	/*
	 * just for symmetry with the setter, so can treat as a beans property
	 */
	public ImageDateSource getExternalDefaultImageDateSource()
	{
		return super.getDefaultImageDateSource();
	}

	/**
	 * call this from domain code, as opposed to setPageOrdering, which is called
	 * directly only by the binding framework and has no sideeffects
	 */
	public void setExternalPageOrdering(PageOrdering pageOrdering)
		throws PXAlbumException
	{
		PageOrdering aCurrentPageOrdering = this.getPageOrdering();

		if (pageOrdering != aCurrentPageOrdering)
		{
			super.setPageOrdering( pageOrdering);
			this.ensurePhotosAutoOrdered();
		}
	}

	/*
	 * just for symmetry with the setter, so can treat as a beans property
	 */
	public PageOrdering getExternalPageOrdering()
	{
		return super.getPageOrdering();
	}

	/**
	 * call this from domain code, as opposed to setPageSortOrdering, which is
	 * called directly only by the binding framework and has no sideeffects
	 */
	public void setExternalPageSortOrdering(PageSortOrdering pageSortOrdering)
		throws PXAlbumException
	{
		PageSortOrdering aCurrentSortOrdering = this.getPageSortOrdering();

		if (pageSortOrdering != aCurrentSortOrdering)
		{
			super.setPageSortOrdering( pageSortOrdering);
			this.ensurePhotosAutoOrdered();
		}
	}

	/*
	 * just for symmetry with the setter, so can treat as a beans property
	 */
	public PageSortOrdering getExternalPageSortOrdering()
	{
		return super.getPageSortOrdering();
	}

	/** the date of the oldest photo */
	public Date getStartDate()
	{
		Date getStartDate = null;
		List somePhotos = this.getPhotos();

		if ((somePhotos != null) && (somePhotos.size() > 0))
		{
			PXPhoto aPhoto = (PXPhoto) Collections.min(
				somePhotos,
				PXPhoto.DateComparator.getInstance());

			if (aPhoto != null)
			{
				getStartDate = aPhoto.getImageDate();
			}
		}
		return getStartDate;
	}

	public Integer getStartYear()
	{
		Integer getStartYear = null;
		Date aStartDate = this.getStartDate();

		if (aStartDate != null)
		{
			getStartYear = PXDateUtility.getYear( aStartDate);
		}
		return getStartYear;
	}

	/** the date of the youngest photo */
	public Date getEndDate()
	{
		Date getEndDate = null;
		List somePhotos = this.getPhotos();

		if ((somePhotos != null) && (somePhotos.size() > 0))
		{
			PXPhoto aPhoto = (PXPhoto) Collections.max(
				somePhotos,
				PXPhoto.DateComparator.getInstance());

			if (aPhoto != null)
			{
				getEndDate = aPhoto.getImageDate();
			}
		}
		return getEndDate;
	}

	public PXPhoto getPhotoAt(int index)
	{
		return (PXPhoto) super.getPhoto( index);
	}

	public PXPhoto getPhotoNamed(String name)
	{
		PXPhoto getPhotoNamed = null;

		if (name != null)
		{
			Photo[] somePhotos = super.getPhoto();

			if ((somePhotos != null) && (somePhotos.length > 0))
			{
				for (int i = 0; i < somePhotos.length; i++)
				{
					PXPhoto aPhoto = (PXPhoto) somePhotos[i];
					String aPhotoName = aPhoto.getName();

					if ((aPhotoName != null) && (aPhotoName.equals( name)))
					{
						getPhotoNamed = aPhoto;
						aPhoto.setAlbumContent( this);
						break;
					}
				}
			}
		}
		return getPhotoNamed;
	}

	/**
	 * @return -1 if photo can't be found this is based on identity, not equals
	 */
	public int indexOfPhoto(PXPhoto photo)
	{
		int indexOfPhoto = -1;
		if (photo != null)
		{
			Photo[] somePhotos = super.getPhoto();
			if ((somePhotos != null) && (somePhotos.length > 0))
			{
				for (int i = 0; i < somePhotos.length; i++)
				{
					if (photo == somePhotos[i])
					{
						indexOfPhoto = i;
						break;
					}
				}
			}
		}
		return indexOfPhoto;
	}

	/**
	 * If photo was not in the album to begin with, nothing happens
	 */
	public void movePhoto(PXPhoto photo, int newIndex)
	{
		int aPhotoCount = this.getPhotoCount();

		if ((photo != null) && (newIndex >= 0) && (newIndex < aPhotoCount))
		{
			int aCurrentIndex = this.indexOfPhoto( photo);
			if ((aCurrentIndex != -1) && (newIndex != aCurrentIndex))
			{
				super.removePhoto( photo);
				super.addPhoto( newIndex, photo);
				this.setAutoOrdered( Boolean.FALSE);
			}

			this.decachePhotoCollections();
		}
	}

	/**
	 * @deprecated override the super to knock out this property
	 */
	public String getCoverPhotoNumber()
	{
		return null;
	}

	public PXImage getCoverThumbnail(int size)
	{
		PXImage getCoverThumbnail = null;
		PXPhoto aCoverPhoto = this.getCoverPhoto();
		if (aCoverPhoto != null)
		{
			try
			{
				getCoverThumbnail = aCoverPhoto.getThumbnail( size);
			}
			catch (PXAlbumException e)
			{
				LOG.warn( null, e);
			}
		}
		return getCoverThumbnail;
	}

	/**
	 * override the super to lazily produce a value when one doesn't yet exist
	 */
	public String getShareMethod()
	{
		String getShareMethod = super.getShareMethod();

		if (getShareMethod == null)
		{
			Boolean anIsPublic = this.getIsPublic();

			if ((anIsPublic != null) && (anIsPublic.booleanValue()))
			{
				getShareMethod = PUBLIC_SHARE_METHOD;
			}
			else
			{
				getShareMethod = DEFAULT_SHARE_METHOD;
			}
		}
		return getShareMethod;
	}

	/**
	 * override the super to lazily produce a value when one doesn't yet exist
	 */
	public String getCoverPhotoName()
	{
		String getCoverPhotoName = super.getCoverPhotoName();

		if (getCoverPhotoName == null)
		{
			Photo[] somePhotos = super.getPhoto();
			if ((somePhotos != null) && (somePhotos.length > 0))
			{
				getCoverPhotoName = somePhotos[0].getName();
			}
		}
		return getCoverPhotoName;
	}

	public PXPhoto getCoverPhoto()
	{
		PXPhoto getCoverPhoto = null;
		{
			String aCoverName = this.getCoverPhotoName();
			if (aCoverName != null)
			{
				getCoverPhoto = this.getPhotoNamed( aCoverName);
			}
		}
		return getCoverPhoto;
	}

	public boolean hasCoverPhoto()
	{
		boolean hasCoverPhoto = false;

		if (this.getCoverPhoto() != null)
		{
			hasCoverPhoto = true;
		}
		return hasCoverPhoto;
	}

	public String getCoverText()
	{
		return this.getNarrative();
	}

	/**
	 * @return the full sized image subject to possible rotation
	 */
	PXFileImage getImageForPhoto(PXPhoto photo, ImageRotation rotation)
		throws PXAlbumException
	{
		PXFileImage getImageForPhoto = null;

		LOG.debug( "photo: " + photo.getName() + " rotation: " + rotation);

		if (photo != null)
		{
			PXImageManager anImageManager = this.getImageManager();
			if (anImageManager != null)
			{
				try
				{
					PXImageRotator.RotateType aRotateType = PXImageRotationUtility.getRotateTypeForImageRotation( rotation);

					getImageForPhoto = anImageManager.getImageNamed(
						photo.getName(),
						aRotateType);
				}
				catch (PXImageException anException)
				{
					throw new PXAlbumException( anException);
				}
			}
		}
		return getImageForPhoto;
	}

	PXImage getThumbnailForPhoto(PXPhoto photo, int size, ImageRotation rotation)
		throws PXAlbumException
	{
		PXImage getThumbnailForPhoto = null;

		if ((photo != null) && (size > 0))
		{
			PXThumbnailParam aThumbnailParam = PXAlbumContent.createThumbnailParam(
				size,
				rotation);

			getThumbnailForPhoto = this.getThumbnailForPhoto(
				photo,
				aThumbnailParam);
		}
		else
		{
			String aMessage = "getThumbnailForPhoto does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
		return getThumbnailForPhoto;
	}

	private PXImage getThumbnailForPhoto(
		PXPhoto photo,
		PXThumbnailParam thumbnailParam) throws PXAlbumException
	{
		PXImage getThumbnailForPhoto = null;
		PXImageManager anImageManager = this.getImageManager();

		try
		{
			if (anImageManager != null)
			{
				getThumbnailForPhoto = anImageManager.getThumbnailForImageNamed(
					photo.getName(),
					thumbnailParam);
			}
		}
		catch (PXImageException e)
		{
			throw new PXAlbumException( e);
		}

		return getThumbnailForPhoto;
	}

	public PXImageMetadata getMetadataForPhoto(PXPhoto photo_)
		throws PXAlbumException
	{
		PXImageMetadata getMetadataForPhoto = null;
		PXImageManager imageManager = this.getImageManager();

		try
		{
			if (imageManager != null)
			{
				getMetadataForPhoto = imageManager.getMetadataForImageNamed( photo_.getName());
			}
		}
		catch (PXImageException e)
		{
			throw new PXAlbumException( e);
		}

		return getMetadataForPhoto;
	}

	/**
	 * forces caching of thumbnails; externalParams are added to the
	 * thumbnailParams that the Album already knows about. Does breadth-first,
	 * across each p, for each thumbnailParam
	 */
	public void ensureThumbnails(
		PXJob.StatusCheck statusCheck,
		PXThumbnailParam[] externalParams) throws InterruptedException
	{
		List somePhotos = this.getPhotos();
		if ((somePhotos != null) && (somePhotos.size() > 0))
		{
			ArrayList someParams = new ArrayList();

			CollectionUtils.addAll( someParams, this.getThumbnailParams());
			CollectionUtils.addAll( someParams, externalParams);

			Iterator aParamIterator = someParams.iterator();
			while (aParamIterator.hasNext())
			{
				PXThumbnailParam aParam = (PXThumbnailParam) aParamIterator.next();
				int aSize = aParam.getSize();

				Iterator aPhotoIterator = somePhotos.iterator();
				while (aPhotoIterator.hasNext())
				{
					if (statusCheck != null)
					{
						statusCheck.check();
					}

					PXImage anImage = null;

					try
					{
						PXPhoto aPhoto = (PXPhoto) aPhotoIterator.next();
						anImage = aPhoto.getThumbnail( aSize);

						//  if it doesn't already exist on the file system
						if ((anImage != null) && (!(anImage instanceof PXFileImage)))
						{
							// this implicitly triggers the thumbnail generation
							InputStream aStream = anImage.getInputStream();

							if (aStream != null)
							{
								aStream.close();
							}
						}
					}
					catch (Exception e)
					{
						LOG.warn( null, e);
					}
					finally
					{
						anImage.close();
					}
				}
			}
		}
	}

	/**
	 * @return ArrayList of PXThumbnailParam that the album knows apply to itself
	 */
	private PXThumbnailParam[] getThumbnailParams()
	{
		PXThumbnailParam[] getThumbnailParams = new PXThumbnailParam[2];

		getThumbnailParams[0] = PXAlbumContent.createThumbnailParam(
			this.getAlbumPageImageSize().intValue(),
			null);

		getThumbnailParams[1] = PXAlbumContent.createThumbnailParam(
			this.getAlbumIndexImageSize().intValue(),
			null);

		return getThumbnailParams;
	}

	public void save() throws PXAlbumException
	{
		try
		{
			File albumMetaFile = this.getAlbumMetaFile();

			LOG.debug( "anAlbumMetaFile: " + albumMetaFile);
			if (albumMetaFile != null)
			{
				FileOutputStream fileStream = new FileOutputStream( albumMetaFile);
				OutputStreamWriter streamWriter = new OutputStreamWriter(
					fileStream,
					CHARACTER_ENCODING);

				this.validate();
				this.marshal( streamWriter);
				streamWriter.close();

				this.notifyUpdate( null);
			}

			LOG.debug( "saved");
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
			throw new PXAlbumException( anException);
		}
	}

	/**
	 * we override the super in order to set character encoding
	 */
	public void marshal(java.io.Writer out)
		throws org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{
		Marshaller marshaller;
		try
		{
			marshaller = new Marshaller( out);
			marshaller.setEncoding( CHARACTER_ENCODING);
			marshaller.marshal( this);
		}
		catch (IOException except)
		{
			throw new MarshalException( except);
		}
	}

	public boolean clearCachedThumbnails()
	{
		boolean clearCachedThumbnails = true;

		PXImageManager anImageManager = this.getImageManager();
		if (anImageManager != null)
		{
			clearCachedThumbnails = anImageManager.deleteCachedThumbnails();
		}
		return clearCachedThumbnails;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXAlbumContent)
		{
			PXAlbumContent anAlbum = (PXAlbumContent) object;

			equals = this.getId().equals( anAlbum.getId());
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode + this.getId().hashCode();

		return hashCode;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( super.toString());
		toStringBuffer.append( "[");
		toStringBuffer.append( this.getAlbumPath() + "]");

		return toStringBuffer.toString();
	}

	void notifyUpdate(PXJob.StatusCheck statusCheck)
	{
		SZNotification aNotification = new SZNotification(
			NOTIFICATION_NAME_DID_SAVE,
			this,
			null);

		SZNotification.Center.defaultCenter().postNotification( aNotification);
	}

	void decachePhotoCollections()
	{
		LOG.debug( "decaching...");

		_nonPrivatePhotos = null;
	}

	private File getAlbumMetaDirectory()
	{
		if (_albumMetaDirectory == null)
		{
			_albumMetaDirectory = albumMetaDirectoryForAlbumPath( _albumPath);
		}
		return _albumMetaDirectory;
	}

	private File getAlbumMetaFile()
	{
		if (_albumMetaFile == null)
		{
			_albumMetaFile = albumMetaFileForAlbumId( _albumPath, this.getId());
		}
		return _albumMetaFile;
	}

	private void setAlbumMetaFile(File value)
	{
		_albumMetaFile = value;
	}

	private File getAlbumTrashDirectory()
	{

		if (_albumTrashDirectory == null)
		{
			File anAlbumMetaDirectory = getAlbumMetaDirectory();

			if (anAlbumMetaDirectory != null)
			{
				_albumTrashDirectory = new File(
					anAlbumMetaDirectory,
					ALBUM_TRASH_DIRECTORY_NAME);
			}
		}
		return _albumTrashDirectory;
	}

	private PXImageManager getImageManager()
	{
		if (_imageManager == null)
		{
			File anAlbumDirectory = this.getAlbumPath();

			if (anAlbumDirectory != null)
			{
				File anAlbumMetaDirectory = new File(
					anAlbumDirectory,
					PXAlbum.ALBUM_META_DIRECTORY);

				try
				{
					_imageManager = new PXImageManager(
						anAlbumDirectory,
						anAlbumMetaDirectory);
				}
				catch (PXImageManagerException e)
				{
					LOG.warn( null, e);
				}
			}
		}
		return _imageManager;
	}

	/**
	 * This ensures that photo names are unique within an album
	 */
	private boolean addPhotoNamed(String name) throws PXAlbumException
	{
		boolean addPhotoNamed = false;

		if (name != null)
		{
			PXPhoto aPhotoNamed = this.getPhotoNamed( name);
			if (aPhotoNamed == null)
			{
				PXPhoto aPhoto = new PXPhoto( name, this);

				this.addPhoto( aPhoto);
				addPhotoNamed = true;
			}

			this.decachePhotoCollections();
		}
		return addPhotoNamed;
	}

	void readdPhoto(PXPhoto photo)
	{
		if (photo != null)
		{
			try
			{
				this.removePhoto( photo);
				this.addPhoto( photo);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

			this.decachePhotoCollections();
		}
	}

	/**
	 * override the super to ensure that it goes in the right slot if
	 * "autoOrdering" is turned on
	 */
	private void addPhoto(PXPhoto photo) throws PXAlbumException
	{
		if (photo != null)
		{
			Boolean anAutoOrdered = this.getAutoOrdered();
			if ((anAutoOrdered != null) && (anAutoOrdered.booleanValue() == true))
			{
				this.addPhotoOrdered( photo);
			}
			else
			{
				super.addPhoto( photo);
			}

			this.decachePhotoCollections();
		}
	}

	private Comparator getPageOrderingComparator()
	{
		Comparator getPageOrderingComparator = PXPhoto.DATE_ASCENDING_COMPARATOR;
		PageOrdering aPageOrdering = this.getExternalPageOrdering();
		PageSortOrdering aPageSortOrdering = this.getExternalPageSortOrdering();

		if (aPageOrdering == PageOrdering.IMAGEDATE)
		{
			if (aPageSortOrdering == PageSortOrdering.ASCENDING)
			{
				getPageOrderingComparator = PXPhoto.DATE_ASCENDING_COMPARATOR;
			}
			else if (aPageSortOrdering == PageSortOrdering.DESCENDING)
			{
				getPageOrderingComparator = PXPhoto.DATE_DESCENDING_COMPARATOR;
			}
		}
		else if (aPageOrdering == PageOrdering.FILENAME)
		{
			if (aPageSortOrdering == PageSortOrdering.ASCENDING)
			{
				getPageOrderingComparator = PXPhoto.FILENAME_ASCENDING_COMPARATOR;
			}
			else if (aPageSortOrdering == PageSortOrdering.DESCENDING)
			{
				getPageOrderingComparator = PXPhoto.FILENAME_DESCENDING_COMPARATOR;
			}
		}
		return getPageOrderingComparator;
	}

	private void addPhotoOrdered(PXPhoto photo)
	{
		if (photo != null)
		{
			LOG.debug( "photo name: " + photo.getName());

			Comparator aComparator = this.getPageOrderingComparator();
			Photo[] somePhotos = super.getPhoto();
			if (somePhotos != null)
			{
				boolean added = false;
				for (int i = 0; i < somePhotos.length; i++)
				{
					if (aComparator.compare( photo, somePhotos[i]) < 0)
					{
						super.addPhoto( i, photo);
						added = true;
						break;
					}
				}
				if (!added)
				{
					super.addPhoto( photo);
				}
			}

			this.decachePhotoCollections();
		}
	}

	/**
	 * saves the photo to trash directory
	 */
	private void trashPhoto(PXPhoto photo) throws PXAlbumException
	{
		if (photo != null)
		{
			if (photo.hasText())
			{
				String aTrashFilename = fileNameForTrash( photo);
				File aTrashDirectory = this.getAlbumTrashDirectory();

				if ((aTrashFilename != null) && (aTrashDirectory != null))
				{
					this.ensureAlbumTrashDirectory();

					File aTrashFile = new File( aTrashDirectory, aTrashFilename);

					photo.saveToFile( aTrashFile);
				}
			}

			super.removePhoto( photo);
			this.decachePhotoCollections();
		}
	}

	void ensureSynchronized() throws PXAlbumException
	{
		File anAlbumPath = this.getAlbumPath();

		if (anAlbumPath != null)
		{
			long aLastModified = anAlbumPath.lastModified();

			if (aLastModified > _lastSynchronized)
			{
				LOG.debug( "synchronizing...");
				boolean isDirty = false;

				// this ensures that the album dir exists
				if (this.ensureAlbumMetaDirectory())
				{
					isDirty = true;
				}

				File[] theCurrentImageFiles = this.currentImageFiles();
				List theCurrentFileNames = null;

				// next cycle through the images and add any that don't
				// already have PXPhoto
				if ((theCurrentImageFiles != null)
					&& (theCurrentImageFiles.length > 0))
				{
					theCurrentFileNames = new ArrayList( theCurrentImageFiles.length);
					for (int i = 0; i < theCurrentImageFiles.length; i++)
					{
						String aFileName = theCurrentImageFiles[i].getName();

						//						PXLog.log(
						//							this,
						//							"ensureSynchronized",
						//							"aFileName: "
						//								+ PXStringUtility.getCharactersDescription( aFileName),
						//							PXLog.DEBUG);
						if (this.addPhotoNamed( aFileName))
						{
							isDirty = true;
						}
						theCurrentFileNames.add( aFileName);
					}
				}

				// cycle through the photos and remove any that aren't
				// on the filesystem N.B. this method is traversing the
				// super.getPhotos List while the invoked
				// trashPhoto() is modifying it!
				Photo[] somePhotos = super.getPhoto();
				if ((somePhotos != null) && (somePhotos.length > 0))
				{
					for (int i = (somePhotos.length - 1); i >= 0; i--)
					{
						PXPhoto aPhoto = (PXPhoto) somePhotos[i];
						String aPhotoName = aPhoto.getName();

						//						PXLog.log(
						//							this,
						//							"ensureSynchronized",
						//							"aPhotoName: "
						//								+ PXStringUtility.getCharactersDescription( aPhotoName),
						//							PXLog.DEBUG);

						if (aPhotoName != null)
						{
							if ((theCurrentFileNames == null)
								|| (theCurrentFileNames.indexOf( aPhotoName) == -1))
							{
								this.trashPhoto( aPhoto);
								isDirty = true;
							}
						}
					}
				}

				// it's possible that the coverphotoname is out of sync with
				// the filesystem
				if (this.getCoverPhoto() == null)
				{
					this.setCoverPhotoName( null);
					isDirty = true;
				}

				LOG.debug( "isDirty: " + isDirty);

				if (isDirty)
				{
					this.decachePhotoCollections();

					this.save();
				}

				_lastSynchronized = aLastModified;
				LOG.debug( "done synchronizing");
			}
		}
	}

	/**
	 * @return true if and only if the directory was created (didn't previously
	 *         exist)
	 */
	private boolean ensureAlbumMetaDirectory()
	{
		boolean ensureAlbumMetaDirectory = false;
		File anAlbumMetaDirectory = this.getAlbumMetaDirectory();

		if (!anAlbumMetaDirectory.exists())
		{
			ensureAlbumMetaDirectory = anAlbumMetaDirectory.mkdir();

			PXFileUtility.ensureHidden( anAlbumMetaDirectory);
		}

		return ensureAlbumMetaDirectory;
	}

	/**
	 * @return true if and only if the directory was created (didn't previously
	 *         exist)
	 */
	private boolean ensureAlbumTrashDirectory()
	{
		boolean ensureAlbumTrashDirectory = false;
		File anAlbumTrashDirectory = this.getAlbumTrashDirectory();

		if (!anAlbumTrashDirectory.exists())
		{
			ensureAlbumTrashDirectory = anAlbumTrashDirectory.mkdir();
		}
		return ensureAlbumTrashDirectory;
	}

	// reflects current state of album filesystem directory
	private File[] currentImageFiles()
	{
		File[] currentImageFiles = null;
		File anAlbumFile = this.getAlbumPath();
		FileFilter anImageFileFilter = PXFileFilters.getPXImageFileFilter();

		if ((anAlbumFile != null) && (anImageFileFilter != null))
		{
			currentImageFiles = anAlbumFile.listFiles( anImageFileFilter);
		}
		return currentImageFiles;
	}

	/**
	 * convenience
	 */
	public static PXThumbnailParam createThumbnailParam(
		int size,
		ImageRotation rotation)
	{
		PXImageRotator.RotateType aThumbnailRotation = null;

		if (rotation != null)
		{
			aThumbnailRotation = PXImageRotationUtility.getRotateTypeForImageRotation( rotation);
		}

		return new PXThumbnailParam( size, aThumbnailRotation);
	}

}