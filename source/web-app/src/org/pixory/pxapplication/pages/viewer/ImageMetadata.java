// $Id: ImageMetadata.java,v 1.1 2004/11/23 04:10:16 jpanico Exp $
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

import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pximage.PXImageMetadata;

import org.pixory.pxmodel.PXPhoto;

public class ImageMetadata extends ViewerAlbumPage
{
	private static final Log LOG = LogFactory.getLog( ImageMetadata.class);

	public static final String PAGE_NAME = "ImageMetadata";

	public Map getImageMetadata()
	{
		Map getImageMetadata = null;
		PXPhoto photo = this.getPhoto();

		if (photo != null)
		{
			try
			{
				PXImageMetadata metadata = photo.getImageMetadata();
				if (metadata != null)
				{
					getImageMetadata = metadata.getExtendedDisplayMap( this.getLocale());
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return getImageMetadata;
	}

	/**
	 * obviously we have to think about rearranging the class hierarchy to make
	 * better sense for this guy
	 */
	public int getPageImageSize()
	{
		return 0;
	}
}