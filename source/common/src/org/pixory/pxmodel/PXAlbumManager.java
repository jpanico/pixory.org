// $Id: PXAlbumManager.java,v 1.4 2005/01/14 21:49:49 jpanico Exp $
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
import java.io.FileFilter;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.sf.hibernate.Hibernate;
import net.sf.hibernate.ObjectNotFoundException;
import net.sf.hibernate.Session;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXCacheMap;
import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXInvocation;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.SZNotification;
import org.pixory.pxfoundation.concurrent.PXLockManager;

/**
 * Design note: every time something comes out of the db, it should be checked
 * against the filesystem to ensure that something hasn't changed. This is a
 * sort of "just-in-time" synchronization strategy.
 *  
 */
public class PXAlbumManager extends Object implements SZNotification.Observer
{
	/**
	 * this path is relative to the image root
	 */
	private static final String TRASH_DIRECTORY_PATH = ".pixory/trash/";
	private static final int ALBUM_CACHE_SIZE = 4;
	private static final long LOCK_TIMEOUT = 60000;

	private static final Log LOG = LogFactory.getLog( PXAlbumManager.class);

	private static PXAlbumManager _instance;

	private File _albumRoot;
	private File _trashDirectory;
	private PXCacheMap _albumCache = new PXCacheMap( ALBUM_CACHE_SIZE);
	private PXLockManager _albumLocks = new PXLockManager();

	private PXAlbumManager()
	{
		SZNotification.Center.defaultCenter().addObserver(
			this,
			PXAlbumContent.NOTIFICATION_NAME_DID_SAVE,
			null);

	}

	public static PXAlbumManager getInstance()
	{
		if (_instance == null)
		{
			_instance = new PXAlbumManager();
		}
		return _instance;
	}

	public File getAlbumRoot()
	{
		return _albumRoot;
	}

	public void setAlbumRoot(File albumRoot)
	{
		_albumRoot = albumRoot;
		_trashDirectory = null;
	}

	public File getTrashDirectory()
	{
		if( _trashDirectory == null)
		{
			File albumRoot = this.getAlbumRoot();
			if( albumRoot != null)
			{
				_trashDirectory = new File(albumRoot, TRASH_DIRECTORY_PATH);
				if( ! _trashDirectory.exists())
				{
					_trashDirectory.mkdirs();
				}
			}
		}
		return _trashDirectory;
		
	}
	
	public void rebuildAlbumStore(PXJob.StatusCheck statusCheck)
		throws InvocationTargetException, InterruptedException
	{
		Date aStartDate = new Date();

		// this invocation will get applied to all albums
		PXInvocation anAlbumInvocation = new PXInvocation( "notifyUpdate", null);
		File theAlbumRoot = this.getAlbumRoot();

		this.invokeOnAlbumsAtPath( statusCheck, anAlbumInvocation, theAlbumRoot);

		PXAlbumFace.removeFacesUpdatedBefore( aStartDate);
	}

	/**
	 * recursively apply invocation to all albums under path; the invocation is
	 * applied to a *clone* of the PXAlbumContent, so that we can unlock the
	 * PXAlbumContent and not tie it up in the case of long-running invocations
	 * this method should be thread-safe and well behaved with respect to
	 * Album-based operations in other parts of the model N.B. there is a little
	 * funniness here; this method modifies the invocation in order to also add
	 * the statusCheck as the first arg
	 */
	public void invokeOnAlbumsAtPath(
		PXJob.StatusCheck statusCheck,
		PXInvocation invocation,
		File directory) throws InvocationTargetException, InterruptedException
	{
		LOG.debug( "invoking for path: " + directory.getAbsoluteFile());

		if ((invocation != null) && (directory != null)
			&& (directory.isDirectory()))
		{
			FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();
			FileFilter aDirectoryFileFilter = PXFileFilters.getPXDirectoryFileFilter();

			//are we an album?
			if (anAlbumFileFilter.accept( directory))
			{
				ArrayList someNewArgs = new ArrayList();
				Object[] invocationArgs = invocation.getArgs();
				
				someNewArgs.add( statusCheck);
				if( invocationArgs != null)
				{
					CollectionUtils.addAll( someNewArgs, invocation.getArgs());
				}
				
				PXInvocation anInvocation = new PXInvocation(
					invocation.getMethodName(),
					someNewArgs.toArray());

				if (statusCheck != null)
				{
					statusCheck.check();
				}

				PXAlbumContent anAlbumContent = this.lockAlbumContentAtPath( directory);

				if (anAlbumContent != null)
				{
					PXAlbumContent anAlbumCopy = null;
					try
					{
						anAlbumCopy = (PXAlbumContent) new PXAlbumContent(
							anAlbumContent);
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}
					finally
					{
						this.releaseAlbumContent( anAlbumContent);
					}

					if (anAlbumCopy != null)
					{
						try
						{
							anInvocation.invoke( anAlbumCopy);
						}
						catch (NoSuchMethodException e)
						{
							LOG.warn( null, e);
						}
					}
				}
				else
				{
					LOG.warn( "could not lock album at path: " + directory);
				}
			}
			//ok, then are we a pixory directory?
			else if (aDirectoryFileFilter.accept( directory))
			{
				FileFilter aNodeFilter = PXFileFilters.getPXNodeFileFilter();
				File[] someNodes = directory.listFiles( aNodeFilter);

				if (someNodes != null)
				{
					for (int i = 0; i < someNodes.length; i++)
					{
						this.invokeOnAlbumsAtPath(
							statusCheck,
							invocation,
							someNodes[i]);
					}
				}
			}
			else
			{
				//we are nothing as far as pixory is concerned
			}
		}
	}

	private PXAlbum getAlbumForId(String albumId)
	{
		PXAlbum getAlbumForId = null;

		if (albumId != null)
		{
			getAlbumForId = this.getStoredAlbumForId( albumId);

			if (getAlbumForId == null)
			{
				LOG.debug( "no stored album for id: " + albumId);

				getAlbumForId = this.findAlbumForId( albumId);
			}
			else
			{
				getAlbumForId = this.checkStoredAlbum( (PXAlbumFace) getAlbumForId);
			}
		}
		return getAlbumForId;
	}

	/**
	 * this verifies that album information from the store (db) accurately
	 * reflects what's on the filesystem, including that it's under the currently
	 * active album root
	 */
	private PXAlbum checkStoredAlbum(PXAlbumFace album)
	{
		PXAlbum checkStoredAlbum = null;

		LOG.debug( "album: " + album);

		if (album != null)
		{
			File anAlbumPath = album.getAlbumPath();
			if (anAlbumPath != null)
			{
				File aMetaFile = PXAlbumContent.albumMetaFileForAlbumId(
					anAlbumPath,
					album.getId());

				// the metafile exists at expected location, so album is ok
				if ((aMetaFile != null) && (aMetaFile.isFile()))
				{
					LOG.debug( "album exists at path: " + anAlbumPath);
					checkStoredAlbum = album;
				}
				else
				{
					PXAlbumContent anAlbum = this.findAlbumForId( album.getId());
					// he moved but still exists-- just update the face
					if (anAlbum != null)
					{
						checkStoredAlbum = PXAlbumFace.updateFaceForAlbum( anAlbum);

						LOG.info( "album moved; updated to: " + anAlbum);

					}
					// the album cannot be found, we have to assume that it
					// was deleted and update the store
					else
					{
						PXAlbumFace.removeFaceFromStore( album);
						LOG.info( "couldn't find album on fs; deleted: " + album);
					}
				}

				// finally, we have to ensure that the album is under
				// the currently active albumRoot, because either the album
				// path or root may have moved since we last checked. We never
				// vend anything that is not under the albumRoot
				if (checkStoredAlbum != null)
				{
					File aCheckPath = checkStoredAlbum.getAlbumPath();
					File anAlbumRoot = this.getAlbumRoot();

					if (!PXFileUtility.isParent( aCheckPath, anAlbumRoot))
					{
						String aMessage = "album at path: " + aCheckPath
							+ " is no longer under the album root";
						LOG.debug( aMessage);

						checkStoredAlbum = null;
					}
				}
			}
		}
		return checkStoredAlbum;
	}

	/*
	 * search the filesystem, from the AlbumRoot, for the album
	 */
	private PXAlbumContent findAlbumForId(String albumId)
	{
		PXAlbumContent findAlbumForId = null;

		if (albumId != null)
		{
			String aMetafileName = PXAlbumContent.getMetafileName( albumId);
			File anAlbumRoot = this.getAlbumRoot();
			File aMetafilePath = PXFileUtility.findFileNamed(
				anAlbumRoot,
				aMetafileName);

			if (aMetafilePath != null)
			{
				File anAlbumPath = PXAlbumContent.albumPathForMetafile( aMetafilePath);

				if (anAlbumPath != null)
				{
					try
					{
						findAlbumForId = PXAlbumContent.albumAtPath( anAlbumPath);
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}
				}
			}
		}
		return findAlbumForId;
	}

	public PXAlbumFace getStoredAlbumForId(String albumId)
	{
		PXAlbumFace getStoredAlbum = null;

		if (albumId != null)
		{
			try
			{
				Session aSession = PXObjectStore.getInstance().getThreadSession();
				if (aSession != null)
				{
					getStoredAlbum = (PXAlbumFace) aSession.load(
						PXAlbumFace.class,
						albumId);
				}
				else
				{
					LOG.warn( "couldn't get Session");
				}
			}
			catch (ObjectNotFoundException anException)
			{
				LOG.debug( anException.getMessage());
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return getStoredAlbum;
	}

	public List getPublicAlbums()
	{
		List getPublicAlbums = null;
		List someAlbums = null;

		try
		{
			Session aSession = PXObjectStore.getInstance().getThreadSession();

			someAlbums = aSession.find(
				"from org.pixory.pxmodel.PXAlbumFace as album where album.shareMethod = ?",
				PXShareMethod.PUBLIC,
				Hibernate.entity( PXShareMethod.class));
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		if ((someAlbums != null) && (someAlbums.size() > 0))
		{
			getPublicAlbums = new ArrayList( someAlbums.size());

			Iterator anAlbumIterator = someAlbums.iterator();
			while (anAlbumIterator.hasNext())
			{
				PXAlbum anAlbum = this.checkStoredAlbum( (PXAlbumFace) anAlbumIterator.next());
				if (anAlbum != null)
				{
					getPublicAlbums.add( anAlbum);
				}
			}
		}

		return getPublicAlbums;
	}

	public List getAllAlbums()
	{
		List getAllAlbums = null;
		List someAlbums = null;

		try
		{
			Session aSession = PXObjectStore.getInstance().getThreadSession();

			someAlbums = aSession.find( "from org.pixory.pxmodel.PXAlbumFace as album");
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		if ((someAlbums != null) && (someAlbums.size() > 0))
		{
			getAllAlbums = new ArrayList( someAlbums.size());

			Iterator anAlbumIterator = someAlbums.iterator();
			while (anAlbumIterator.hasNext())
			{
				PXAlbum anAlbum = this.checkStoredAlbum( (PXAlbumFace) anAlbumIterator.next());
				if (anAlbum != null)
				{
					getAllAlbums.add( anAlbum);
				}
			}
		}

		return getAllAlbums;
	}

	public void notify(SZNotification aNotification)
	{
		LOG.debug( "received notification: " + aNotification);

		if (aNotification != null)
		{
			if (aNotification.name().equals(
				PXAlbumContent.NOTIFICATION_NAME_DID_SAVE))
			{
				PXAlbumContent anAlbumContent = (PXAlbumContent) aNotification.object();

				PXAlbumFace.updateFaceForAlbum( anAlbumContent);
			}
		}
	}

	public PXAlbumContent lockAlbumContentForId(String albumId)
	{
		PXAlbumContent lockAlbumContent = null;

		if (albumId != null)
		{
			PXAlbum anAlbum = this.getAlbumForId( albumId);

			if (anAlbum != null)
			{
				lockAlbumContent = this.lockAlbumContentAtPath( anAlbum.getAlbumPath());
			}
			else
			{
				LOG.warn( "could not find album for id: " + albumId);
			}
		}
		return lockAlbumContent;
	}

	public PXAlbumContent lockAlbumContentAtPath(File albumPath_)
	{
		PXAlbumContent lockAlbumContent = null;

		if (albumPath_ != null)
		{
			try
			{
				if (_albumLocks.lock( albumPath_, LOCK_TIMEOUT))
				{
					synchronized (_albumCache)
					{
						LOG.debug( "locked album at path: " + albumPath_);

						lockAlbumContent = (PXAlbumContent) _albumCache.get( albumPath_);

						if (lockAlbumContent == null)
						{
							try
							{
								lockAlbumContent = PXAlbumContent.albumAtPath( albumPath_);
							}
							catch (Exception anException)
							{
								LOG.warn( null, anException);
							}

							if (lockAlbumContent != null)
							{
								LOG.debug( "created albumContent for path: "
									+ albumPath_);
								_albumCache.put( albumPath_, lockAlbumContent);
							}
							else
							{
								LOG.warn( "could not create Album for path: "
									+ albumPath_);
							}
						}
						else
						{
							LOG.debug( "cached album found for path: " + albumPath_);
							lockAlbumContent.ensureSynchronized();
						}
					}

					if (lockAlbumContent == null)
					{
						_albumLocks.unlock( albumPath_);
					}
				}
				else
				{
					LOG.warn( "could not acquire lock on albumPath: " + albumPath_);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return lockAlbumContent;
	}

	public boolean releaseAlbumContent(PXAlbumContent albumContent)
	{
		boolean releaseAlbum = false;

		if (albumContent != null)
		{
			try
			{
				File anAlbumPath = albumContent.getAlbumPath();

				releaseAlbum = _albumLocks.unlock( anAlbumPath);
				if (releaseAlbum)
				{
					LOG.debug( "unlocked album at path: "
						+ albumContent.getAlbumPath());
				}
				else
				{
					LOG.warn( "could not unlock album at path: "
						+ albumContent.getAlbumPath());
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return releaseAlbum;
	}
}