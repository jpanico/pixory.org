// $Id: EditorComposerPage.java,v 1.6 2004/11/17 21:52:23 jpanico Exp $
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
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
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
	 * extend the super implementation to recover gracefully from user
	 * shenannigans on the filesystem
	 */
	public void validate(IRequestCycle cycle)
	{
		super.validate( cycle);

		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			PXFilePath aCurrentFilePath = aVisit.getCurrentPathUnderAlbums();
			if (aCurrentFilePath != null)
			{
				FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();
				// the album path disappeared, so deal with it
				if (!aCurrentFilePath.isAcceptedBy( anAlbumFileFilter))
				{
					PXFilePath aNewFilePath = null;
					PXFilePath aImageRootPath = PXApplication.getApplication().getConfiguration().getImageRoot();

					// is the current path *below* the image root?
					if (aCurrentFilePath.isParent( aImageRootPath))
					{
						// try the parent out
						PXFilePath aParentPath = aCurrentFilePath.getParent();
						if (aParentPath != null)
						{
							FileFilter aDirectoryFilter = PXFileFilters.getPXDirectoryFileFilter();

							if (aParentPath.isAcceptedBy( aDirectoryFilter))
							{
								aNewFilePath = aParentPath;
							}
						}
					}

					// ok, if still couldn't figure out a decent place to go, fall
					// back
					//to the image root-- it's good enough for M$ ;)
					if ((aNewFilePath == null) && (aImageRootPath != null))
					{
						aNewFilePath = aImageRootPath;
					}

					if (aNewFilePath != null)
					{
						String aMessage = "Album path is no longer valid. Redirecting to path: "
							+ aNewFilePath.getNativePath();

						String aNewTargetPath = PXNavigator.getTargetPathForFilePath( aNewFilePath);
						PXNavigator aNavigator = this.getNavigator();

						aNavigator.redirectToNodeAtPath(
							PXNavigationTree.PHOTOS_ROOT_NODE_NAME
								+ PXNavigationNode.PATH_SEPARATOR
								+ PXNavigationTree.BYALBUM_NODE_NAME,
							aNewTargetPath,
							aMessage,
							cycle);
					}
				}
			}
			// this shouldn't really be possible
			else
			{
				LOG.warn( "aCurrentPath is *null*");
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