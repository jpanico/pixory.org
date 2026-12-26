// $Id: EditorComposerPage.java,v 1.2 2005/01/14 21:49:47 jpanico Exp $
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

import java.io.FileFilter;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXFileFilters;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigator;

/**
 * pages where the navigational target is a PXAlbumContent
 */
public abstract class EditorComposerPage extends AlbumComposerPage
{
	private static final Log LOG = LogFactory.getLog( EditorComposerPage.class);

	protected static final String SAVE_SUCCESS_MESSAGE_KEY = "save-success-message";

	public PXFilePath getAlbumFilePath()
	{
		PXFilePath getAlbumFilePath = null;
		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			getAlbumFilePath = aVisit.getCurrentPathUnderAlbums();
		}
		return getAlbumFilePath;
	}

	/**
	 * XXX TEST ME!!!
	 * extend the super implementation to recover gracefully from user
	 * shenannigans on the filesystem
	 */
	public void validate(IRequestCycle cycle_)
	{
		super.validate( cycle_);

		PXComposerVisit visit = (PXComposerVisit) this.getVisit();

		if (visit != null)
		{
			PXFilePath currentFilePath = visit.getCurrentPathUnderAlbums();
			LOG.debug("currentFilePath: " + currentFilePath);
			
			if (currentFilePath != null)
			{
				PXFilePath newFilePath = null;
				PXFilePath imageRootPath = PXApplication.getApplication().getConfiguration().getImageRoot();

				LOG.debug( "imageRootPath: " + imageRootPath);
				// make sure currentPath is still under the imageRoot
				if (currentFilePath.isSubPath( imageRootPath))
				{
					FileFilter nodeFilter = PXFileFilters.getPXNodeFileFilter();

					if (!currentFilePath.isAcceptedBy( nodeFilter))
					{
						LOG.info( "current path is not node");

						// try the parent out
						PXFilePath parentPath = currentFilePath.getParent();
						FileFilter directoryFilter = PXFileFilters.getPXDirectoryFileFilter();

						if (parentPath.isSubPath( imageRootPath)
							&& (parentPath.isAcceptedBy( directoryFilter)))
						{
							newFilePath = parentPath;
						}
						else
						{
							newFilePath = imageRootPath;
						}
					}
				}
				else
				{
					LOG.info("current path is not under image root");
					newFilePath = imageRootPath;
				}
				
				if (newFilePath != null)
				{
					String message = "Album path is no longer valid. Redirecting to path: "
						+ newFilePath.getNativePath();

					PXNavigator navigator = this.getNavigator();

					navigator.redirectToSubject(newFilePath, message, cycle_);
				}
			}
			// this shouldn't really be possible
			else
			{
				LOG.warn( "currentPath is *null*");
			}
		}
	}

	public void submitForm(IRequestCycle cycle)
	{
		String anErrorMessage = this.validateFormValues( cycle);

		if (anErrorMessage == null)
		{
			try
			{
				PXAlbumContent anAlbumContent = this.getAlbumContent();

				if (anAlbumContent != null)
				{
					anAlbumContent.save();

					String message = this.getMessage( SAVE_SUCCESS_MESSAGE_KEY);
					this.addSuccessMessage( message);
				}
			}
			catch (Exception anException)
			{
				anErrorMessage = anException.toString();
			}
		}

		if (anErrorMessage != null)
		{
			this.addErrorMessage( anErrorMessage);
		}
	}

}