// $Id: PXAlbum.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.File;
import java.util.Comparator;
import java.util.Date;

import org.pixory.pxfoundation.SZKeyValue;

import org.pixory.pximage.PXImage;

public interface PXAlbum
{
	public static final String ALBUM_META_DIRECTORY = ".album";

	public String getId();

	public String getDisplayName();

	public File getAlbumPath();

	public int getPhotoCount();

	public Boolean getIsPublic();

	public Date getStartDate();

	public Integer getStartYear();

	public Date getEndDate();

	public PXImage getCoverThumbnail(int size);

	public String getCoverText();

	/** orders by descending date */
	public static class StartDateComparator
	{
		private static Comparator _instance = new SZKeyValue.Comparator(
			"startDate",
			true);

		private StartDateComparator()
		{
		}

		public static Comparator getInstance()
		{
			return _instance;
		}

	}
}