// $Id: AlbumComposerPage.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXAlbumManager;

import org.pixory.pxapplication.PXApplicationConstants;

/**
 * pages where the navigational target is a PXAlbumContent, or a piece of an
 * album (i.e. PXPhoto)
 */
public abstract class AlbumComposerPage extends ApplicationComposerFormPage
{
	private static final Log LOG = LogFactory.getLog( AlbumComposerPage.class);

	private PXAlbumContent _albumContent;

	public abstract PXFilePath getAlbumFilePath();

	public PXAlbumContent getAlbumContent()
	{
		if (_albumContent == null)
		{
			try
			{
				PXFilePath anAlbumPath = this.getAlbumFilePath();

				LOG.debug( "anAlbumPath: " + anAlbumPath);

				if (anAlbumPath != null)
				{
					_albumContent = PXAlbumManager.getInstance().lockAlbumContentAtPath(
						anAlbumPath.getFile());

					LOG.debug( "loacked album content? " + _albumContent);
				}

			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _albumContent;
	}

	/**
	 * adds 2 * width margin to the albumPageImageSize
	 */
	public int getAlbumPopoutWindowWidth()
	{
		int getAlbumPopoutWindowWidth = PXApplicationConstants.MIN_ALBUM_POPOUT_WINDOW_HEIGHT;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			Integer anAlbumPageImageSize = anAlbumContent.getAlbumPageImageSize();
			if (anAlbumPageImageSize != null)
			{
				int anImageSize = anAlbumPageImageSize.intValue();

				if (anImageSize > getAlbumPopoutWindowWidth)
				{
					getAlbumPopoutWindowWidth = anImageSize + 2
						* PXApplicationConstants.ALBUM_POPOUT_WINDOW_WIDTH_MARGIN;
				}
			}
		}
		return getAlbumPopoutWindowWidth;
	}

	/**
	 * adds 2 * height margin to the albumPageImageSize
	 */
	public int getAlbumPopoutWindowHeight()
	{
		int getAlbumPopoutWindowHeight = PXApplicationConstants.MIN_ALBUM_POPOUT_WINDOW_HEIGHT;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			Integer anAlbumPageImageSize = anAlbumContent.getAlbumPageImageSize();
			if (anAlbumPageImageSize != null)
			{
				int anImageSize = anAlbumPageImageSize.intValue();

				if (anImageSize > getAlbumPopoutWindowHeight)
				{
					getAlbumPopoutWindowHeight = anImageSize + 2
						* PXApplicationConstants.ALBUM_POPOUT_WINDOW_HEIGHT_MARGIN;
				}
			}
		}
		return getAlbumPopoutWindowHeight;
	}

	public abstract void submitForm(IRequestCycle cycle);

	public void detach()
	{
		if (_albumContent != null)
		{
			PXAlbumManager.getInstance().releaseAlbumContent( _albumContent);

			_albumContent = null;
		}

		super.detach();
	}
}