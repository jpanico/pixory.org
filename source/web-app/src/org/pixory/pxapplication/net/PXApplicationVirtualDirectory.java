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

	protected File[] getFiles(String argument_)
	{
		File[] getFiles = null;
		File currentDirectory = this.getCurrentDirectoryFile();
		FileFilter albumFilter = PXFileFilters.getPXAlbumFileFilter();

		if (albumFilter.accept( currentDirectory))
		{
			// it's an album
			FileFilter imageFilter = PXFileFilters.getPXImageFileFilter();

			getFiles = currentDirectory.listFiles( imageFilter);
		}
		else
		{
			FileFilter directoryFilter = PXFileFilters.getPXDirectoryFileFilter();
			if (directoryFilter.accept( currentDirectory))
			{
				// it's a 'directory'
				List fileList = new ArrayList();
				File[] directories = currentDirectory.listFiles( directoryFilter);
				File[] albums = currentDirectory.listFiles( albumFilter);

				CollectionUtils.addAll( fileList, directories);
				CollectionUtils.addAll( fileList, albums);

				getFiles = (File[]) fileList.toArray( new File[fileList.size()]);
			}
		}
		return getFiles;
	}
	
	public boolean delete(String name_)
	{
		boolean delete = false;
		
		return delete;
	}

}