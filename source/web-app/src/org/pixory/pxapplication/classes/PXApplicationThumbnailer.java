// $Id: PXApplicationThumbnailer.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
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

package org.pixory.pxapplication.classes;

import java.io.File;
import java.lang.reflect.InvocationTargetException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXInvocation;
import org.pixory.pxfoundation.PXJob;

import org.pixory.pximage.PXThumbnailParam;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXAlbumManager;
import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXObjectStoreException;

import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.PXComposerVisit;

/**
 * all bulk thubnailing (precache, background) should go through this class. Per
 * photo thumbnailing still goes through the album
 */
public class PXApplicationThumbnailer extends Object
{
	private static final Log LOG = LogFactory.getLog( PXApplicationThumbnailer.class);

	/** how often the background thumbnailer polls the filesystem for changes */
	private static final long BACKGROUND_THUMBNAILER_POLL_INTERVAL = 600000;

	private File _rootPath;

	private PXApplicationThumbnailer(File rootPath)
	{
		_rootPath = rootPath;
	}

	public void thumbnailInBackground(PXJob.StatusCheck statusCheck)
		throws InvocationTargetException, InterruptedException
	{
		// XXX hax alert!!!
		PXComposerVisit aVisit = new PXComposerVisit();
		PXThumbnailParam[] someThumbnailParams = getThumbnailParams( aVisit);
		Object[] someInvocationArgs = { someThumbnailParams };
		PXInvocation anAlbumInvocation = new PXInvocation(
			"ensureThumbnails",
			someInvocationArgs);
		PXAlbumManager theAlbumManager = PXAlbumManager.getInstance();

		while (true)
		{
			PXObjectStore anObjectStore = PXObjectStore.getInstance();

			try
			{
				anObjectStore.viewWillOpen();

				theAlbumManager.invokeOnAlbumsAtPath(
					statusCheck,
					anAlbumInvocation,
					_rootPath);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
			finally
			{
				if (anObjectStore != null)
				{
					try
					{
						anObjectStore.viewHasClosed();
					}
					catch (PXObjectStoreException e)
					{
						LOG.warn( null, e);
					}
				}
			}

			System.gc();
			Thread.sleep( 10000);
			System.gc();
			Thread.sleep( BACKGROUND_THUMBNAILER_POLL_INTERVAL);
		}
	}

	/**
	 * @return list of PXThumbnailParam that are external to the album; used for
	 *         the Lightbox, AlbumPageEditor, ViewerHome
	 */
	public static PXThumbnailParam[] getThumbnailParams(PXComposerVisit visit)
	{
		PXThumbnailParam[] getThumbnailParams = new PXThumbnailParam[3];

		getThumbnailParams[0] = PXAlbumContent.createThumbnailParam(
			PXApplicationConstants.LIGHTBOX_THUMBNAIL_SIZE,
			null);

		getThumbnailParams[1] = PXAlbumContent.createThumbnailParam(
			PXApplicationConstants.ALBUM_PAGE_EDITOR_IMAGE_SIZE,
			null);

		getThumbnailParams[2] = PXAlbumContent.createThumbnailParam(
			PXApplicationConstants.HOME_THUMBNAIL_SIZE,
			null);

		return getThumbnailParams;
	}

	/**
	 * This thumbnailer is a one-shot; it recursively thumbnails down through the
	 * albums once, and then exits
	 */
	public static PXJob createThumbnailerJobForPath(
		PXComposerVisit visit,
		File path)
	{
		PXJob createThumbnailerJob = null;

		if ((visit != null) && (path != null))
		{
			try
			{
				PXThumbnailParam[] someThumbnailParams = getThumbnailParams( visit);
				Object[] someInvocationArgs = { someThumbnailParams };
				PXInvocation anAlbumInvocation = new PXInvocation(
					"ensureThumbnails",
					someInvocationArgs);
				Object[] someJobArgs = { anAlbumInvocation, path };
				PXAlbumManager theAlbumManager = PXAlbumManager.getInstance();

				createThumbnailerJob = new PXJob(
					theAlbumManager,
					"invokeOnAlbumsAtPath",
					someJobArgs,
					Thread.NORM_PRIORITY);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}

		return createThumbnailerJob;

	}

	/**
	 * this method is almost the same as above, except that it introduces a
	 * PXApplicationThumbnailer instance in order to have an infinite
	 * thumbnailing loop, and the instance does the invocation setup
	 */
	public static PXJob createBackgroundThumbnailerJobForPath(File path)
	{
		PXJob createThumbnailerJob = null;
		if (path != null)
		{
			try
			{
				PXApplicationThumbnailer aThumbnailer = new PXApplicationThumbnailer(
					path);

				createThumbnailerJob = new PXJob(
					aThumbnailer,
					"thumbnailInBackground",
					null,
					Thread.MIN_PRIORITY);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return createThumbnailerJob;

	}
}