// $Id: AlbumDownload.java,v 1.1 2004/11/23 04:10:16 jpanico Exp $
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

import java.io.File;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxtapestry.PXMimeContentFile;
import org.pixory.pxtapestry.PXMimeContentPage;

import org.pixory.pxmodel.PXAlbumArchive;

public class AlbumDownload extends ViewerAlbumPage
{
	private static final Log LOG = LogFactory.getLog( AlbumDownload.class);

	public static final String PAGE_NAME = "AlbumDownload";

	/**
	 * keep reference so that we can delete the file on detach
	 */
	private PXAlbumArchive _downloadArchive;

	public PXAlbumArchive getDownloadArchive()
	{
		if (_downloadArchive == null)
		{
			_downloadArchive = new PXAlbumArchive( this.getAlbumContent());
		}
		return _downloadArchive;
	}

	public Map getArchiveProperties()
	{
		Map getArchiveProperties = null;
		PXAlbumArchive anArchive = this.getDownloadArchive();

		if (anArchive != null)
		{
			getArchiveProperties = anArchive.getDescriptionMap( this.getLocale());
		}

		return getArchiveProperties;
	}

	/**
	 * obviously we have to think about rearranging the class hierarchy to make
	 * better sense for this guy
	 */
	public int getPageImageSize()
	{
		return 0;
	}

	/**
	 * the listener method.
	 */
	public void download(IRequestCycle cycle)
	{
		Object[] someParams = cycle.getServiceParameters();

		if ((someParams != null) && (someParams.length > 0))
		{
			this.setAlbumId( (String) someParams[0]);
			PXAlbumArchive anArchive = this.getDownloadArchive();

			LOG.debug( anArchive.getDescriptionMap( this.getLocale()));

			File anArchiveDirectory = this.getDownloadArchiveDirectory();
			File anArchiveFile = anArchive.getArchiveFile( anArchiveDirectory);

			if (!anArchive.isEmpty())
			{
				try
				{
					PXMimeContentFile aContentFile = new PXMimeContentFile(
						anArchiveFile);
					PXMimeContentPage aPage = new PXMimeContentPage( aContentFile);

					cycle.activate( aPage);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
		}
	}

	/**
	 * @return the directory in which to create the archive file; for now we put
	 *         it in the album directory itself
	 */
	private File getDownloadArchiveDirectory()
	{
		return this.getAlbumContent().getAlbumPath();
	}

	public void detach()
	{

		if (_downloadArchive != null)
		{
			_downloadArchive.delete();
			_downloadArchive = null;
		}

		super.detach();
	}
}