// $Id: AlbumBrowser.java,v 1.5 2004/11/17 21:52:23 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.io.FileFilter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxmodel.PXFileFilters;

import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

public class AlbumBrowser extends ApplicationComposerPage
{
	private static final Log LOG = LogFactory.getLog( AlbumBrowser.class);

	private static final String EVENODD_BEAN_NAME = "rowClass";

	private PXFilePath _currentFilePath;
	private List _rows;
	/**
	 * this value is pushed and pulled by the row Iterator
	 */
	private Row _row;

	protected void firePageBeginRender()
	{
		_currentFilePath = null;
		_rows = null;
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();

		super.firePageBeginRender();
	}

	private PXFilePath getCurrentFilePath()
	{
		if (_currentFilePath == null)
		{
			PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

			if (aVisit != null)
			{
				_currentFilePath = aVisit.getCurrentPathUnderAlbums();
			}
		}
		return _currentFilePath;
	}

	/**
	 * extend the super implementation to deal with bookmark applied to
	 * non-expired session, where we arrive at home page, but existing path is
	 * for an Album
	 */
	public void validate(IRequestCycle cycle)
	{
		super.validate( cycle);

		PXFilePath aCurrentFilePath = this.getCurrentFilePath();
		if (aCurrentFilePath != null)
		{
			FileFilter anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();
			// current path is that for an album
			if (aCurrentFilePath.isAcceptedBy( anAlbumFileFilter))
			{
				PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();
				PXNavigator aNavigator = aVisit.getNavigator();

				LOG.warn( "Current path is to album");

				aNavigator.redirectToNodeAtPath(
					PXNavigationTree.PHOTOS_ROOT_NODE_NAME
						+ PXNavigationTree.BYALBUM_NODE_NAME
						+ PXNavigationTree.LIGHTBOX_NODE_NAME,
					aNavigator.getCurrentTargetPath(),
					"Current path is to album",
					cycle);

				String aRedirectPage = "Lightbox";
				String aMessage = "Current path is to album";

			}
		}
	}

	/**
	 * 
	 * @return a Lis of Row
	 */
	public List getRows()
	{

		if (_rows == null)
		{
			_rows = new ArrayList();

			PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();
			PXFilePath aFilePath = aVisit.getCurrentPathUnderAlbums();

			if (aFilePath != null)
			{
				FileFilter aFolderFileFilter = null;

				if (!aFilePath.isRoot())
				{
					aFolderFileFilter = PXFileFilters.getPXDirectoryFileFilter();
				}

				String[] someFolderNames = aFilePath.listFileNames( aFolderFileFilter);
				if (someFolderNames != null)
				{
					IAsset aFolderIcon = this.getAsset( "folderIcon");
					for (int i = 0; i < someFolderNames.length; i++)
					{
						Row aRow = new Row( someFolderNames[i], aFolderIcon);
						_rows.add( aRow);
					}
				}

				FileFilter anAlbumFileFilter = PXFileFilters.getPXNoneFileFilter();

				if (!aFilePath.isRoot())
				{
					anAlbumFileFilter = PXFileFilters.getPXAlbumFileFilter();
				}

				String[] someAlbumNames = aFilePath.listFileNames( anAlbumFileFilter);
				if (someAlbumNames != null)
				{
					IAsset anAlbumIcon = this.getAsset( "albumIcon");
					for (int i = 0; i < someAlbumNames.length; i++)
					{
						Row aRow = new Row( someAlbumNames[i], anAlbumIcon);
						_rows.add( aRow);
					}
				}
			}
		}

		return _rows;
	}

	public Row getRow()
	{
		return _row;
	}

	public void setRow(Row row)
	{
		_row = row;
	}

	public String getFtpUrl()
	{
		String getFtpUrl = ApplicationComposerPage.getFtpUrlForCurrentAlbum( this.getRequestCycle());

		LOG.debug( "url: " + getFtpUrl);

		return getFtpUrl;
	}

	private void resetEvenOdd()
	{
		EvenOdd aBean = (EvenOdd) this.getBeans().getBean( EVENODD_BEAN_NAME);
		if (aBean != null)
		{
			aBean.setEven( true);
		}
	}

	/**
	 * an action method
	 */
	public void selectRow(IRequestCycle cycle)
	{
		if (_row != null)
		{
			PXNavigator aNavigator = this.getNavigator();
			String aCurrentTargetpath = aNavigator.getCurrentTargetPath();
			String aNewTargetPath = PXPathUtility.pathByAppendingPathComponent(
				aCurrentTargetpath,
				_row.getLabel(),
				PXNavigator.TARGET_PATH_DELIMETER);

			PXFilePath aCurrentFilePath = this.getCurrentFilePath();
			List someNewPathElements = new ArrayList();

			someNewPathElements.add( _row.getLabel());

			PXFilePath aNewFilePath = aCurrentFilePath.pathByAppendingPathElements( someNewPathElements);
			String aNewNodePath = aNavigator.getCurrentNavigationNodePath();

			if (aNewFilePath.isAcceptedBy( PXFileFilters.getPXAlbumFileFilter()))
			{
				aNewNodePath = PXNavigationTree.PHOTOS_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.BYALBUM_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.LIGHTBOX_NODE_NAME;

				PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();
				aVisit.setLightboxSelectionIndex( 0);
			}

			aNavigator.selectNodeAtPath( aNewNodePath, aNewTargetPath, cycle);
		}
	}

	public void detach()
	{
		_currentFilePath = null;
		_rows = null;
		_row = null;

		super.detach();
	}

	public static class Row
	{
		private String _label;
		private IAsset _icon;

		public Row(String label, IAsset icon)
		{
			_label = label;
			_icon = icon;
		}

		public String getLabel()
		{
			return _label;
		}

		public IAsset getIcon()
		{
			return _icon;
		}
	}
}