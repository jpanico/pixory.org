// $Id: PXApplicationVirtualDirectory.java,v 1.2 2004/11/16 15:29:39 jpanico Exp
// $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxapplication.net;

import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxftp.PXVirtualDirectory;

import org.pixory.pxmodel.PXFileFilters;

public class PXApplicationVirtualDirectory extends PXVirtualDirectory
{
	private static final Log LOG = LogFactory.getLog( PXApplicationVirtualDirectory.class);

	protected File[] getFiles(String argument)
	{
		File[] getFiles = null;
		File aCurrentDirectory = this.getCurrentDirectoryFile();
		FileFilter anAlbumFilter = PXFileFilters.getPXAlbumFileFilter();

		if (anAlbumFilter.accept( aCurrentDirectory))
		{
			// it's an album
			FileFilter anImageFilter = PXFileFilters.getPXImageFileFilter();

			getFiles = aCurrentDirectory.listFiles( anImageFilter);
		}
		else
		{
			FileFilter aDirectoryFilter = PXFileFilters.getPXDirectoryFileFilter();
			if (aDirectoryFilter.accept( aCurrentDirectory))
			{
				// it's a 'directory'
				List aFileList = new ArrayList();
				File[] someDirectories = aCurrentDirectory.listFiles( aDirectoryFilter);
				File[] someAlbums = aCurrentDirectory.listFiles( anAlbumFilter);

				CollectionUtils.addAll( aFileList, someDirectories);
				CollectionUtils.addAll( aFileList, someAlbums);

				getFiles = (File[]) aFileList.toArray( new File[aFileList.size()]);
			}
		}
		return getFiles;
	}

}