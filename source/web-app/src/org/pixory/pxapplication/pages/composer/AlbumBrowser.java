// $Id: AlbumBrowser.java,v 1.2 2004/12/02 15:53:28 jpanico Exp $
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

import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.contrib.table.model.ITableColumn;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxmodel.PXFileFilters;

import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

public class AlbumBrowser extends ApplicationComposerPage implements
	PageRenderListener
{
	private static final String ALBUM_ICON_ASSET_NAME = "albumIcon";
	private static final String DIRECTORY_ICON_ASSET_NAME = "folderIcon";
	
	private static final String TYPE_COLUMN_NAME = "type";
	private static final String NAME_COLUMN_NAME = "name";
	
	/**
	 * css classes
	 */
	private static final String ICON_CELL_CLASS = "icon_cell";
	private static final String NAME_CELL_CLASS = "name_cell";
	
	private static final Log LOG = LogFactory.getLog( AlbumBrowser.class);

	private PXFilePath _currentFilePath;
	private List _rows;
	/**
	 * pushed and pulled by the Table
	 */
	private Row _row;
	/**
	 * currently rendering column, pushed by the Table
	 */
	private ITableColumn _column;

	public void pageBeginRender(PageEvent event)
	{
	}

	/**
	 * a PageRenderListener method
	 * 
	 * this happens after a rewind
	 */
	public void pageEndRender(PageEvent event)
	{
		LOG.debug("pageEndRender");
		
		_currentFilePath = null;
		_rows = null;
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
			}
		}
	}

	/**
	 * @return a Lis of Row
	 */
	public List getRows()
	{
		if (_rows == null)
		{
			PXFilePath currentPath = this.getCurrentFilePath();

			if (currentPath != null)
			{
				File currentDirectory = currentPath.getFile();
				File[] displayFiles = currentDirectory.listFiles( PXFileFilters.getPXNodeFileFilter());
				
				if(displayFiles != null)
				{
					_rows = new ArrayList(displayFiles.length);
					
					for(int i=0;i<displayFiles.length;i++)
					{
						Row row = new Row( displayFiles[i]);
						
						_rows.add(row);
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

	public ITableColumn getColumn()
	{
		return _column;
	}
	
	public void setColumn(ITableColumn column_)
	{
		_column = column_;
	}
	
	/**
	 * @return the CSS class that should be applied to the currently rendering
	 * Table cell (value)
	 */
	public String getValueCellClass()
	{
		String getValueCellClass = null;
		ITableColumn currentColumn = this.getColumn();
		
		if( currentColumn != null)
		{
			String currentColumnName = currentColumn.getColumnName();
			if( TYPE_COLUMN_NAME.equals( currentColumnName))
			{
				getValueCellClass = ICON_CELL_CLASS;
			}
			else if( NAME_COLUMN_NAME.equals( currentColumnName))
			{
				getValueCellClass = NAME_CELL_CLASS;
			}
		}
		return getValueCellClass;
	}
	
	public String getFtpUrl()
	{
		String getFtpUrl = ApplicationComposerPage.getFtpUrlForCurrentAlbum( this.getRequestCycle());

		LOG.debug( "url: " + getFtpUrl);

		return getFtpUrl;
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

	public class Row extends Object implements Comparable
	{
		private RowType _type;
		private File _file;

		public Row(File file_)
		{
			_file = file_;
		}
		
		public RowType getType()
		{
			if( (_type == null) && (_file != null) )
			{
				if( PXFileFilters.isDirectory( _file))
				{
					_type = RowType.DIRECTORY;
				}
				else if( PXFileFilters.isAlbum(_file))
				{
					_type = RowType.ALBUM;
				}
			}
			return _type;
		}
		
		public String getLabel()
		{
			String getLabel = null;
			
			if( _file != null)
			{
				getLabel = _file.getName();
			}
			return getLabel;
		}

		public IAsset getIcon()
		{
			IAsset getIcon = null;
			RowType type = this.getType();
			
			LOG.debug("type: " + type);
			
			if( type == RowType.DIRECTORY )
			{
				getIcon = AlbumBrowser.this.getAsset( DIRECTORY_ICON_ASSET_NAME);				
			}
			else if( type == RowType.ALBUM )
			{
				getIcon = AlbumBrowser.this.getAsset( ALBUM_ICON_ASSET_NAME);								
			}
			LOG.debug("getIcon: " + getIcon);
			
			return getIcon;
		}
		
		public boolean equals(Object target_)
		{
			boolean equals = false;

			if (target_ instanceof Row)
			{
				Row targetRow = (Row) target_;
				EqualsBuilder builder = new EqualsBuilder();

				builder.append( _file, targetRow._file);

				equals = builder.isEquals();
			}
			return equals;
		}
		
		public int hashCode()
		{
			HashCodeBuilder builder = new HashCodeBuilder( 23, 43);

			builder.append( _file);

			return builder.toHashCode();
		}

		public String toString()
		{
			ToStringBuilder builder = new ToStringBuilder( this);

			builder.append( "file", _file);

			return builder.toString();
		}

		public int compareTo(Object target_)
		{
			int compareTo = 0;
			Row targetRow = (Row)target_;
			RowType thisType = this.getType();
			RowType targetType = targetRow.getType();
			
			compareTo = thisType.compareTo(targetType);
			if( compareTo == 0)
			{				
				compareTo = _file.compareTo(targetRow._file);
			}
			return compareTo;
		}
		
	}
	
	private static class RowType extends Object implements Comparable
	{
		private static final RowType DIRECTORY = new RowType("directory", (byte)0);
		private static final RowType ALBUM = new RowType("album", (byte)1);
		
		private String _description;
		private byte _ordinator;
		
		private RowType(String description_, byte ordinator_ )
		{
			_description = description_;
			_ordinator = ordinator_;
		}
		
		public boolean equals(Object target_)
		{
			boolean equals = false;

			if (target_ instanceof RowType)
			{
				RowType targetType = (RowType) target_;
				EqualsBuilder builder = new EqualsBuilder();

				builder.append( _ordinator, targetType._ordinator);

				equals = builder.isEquals();
			}
			return equals;
		}
		
		public int hashCode()
		{
			HashCodeBuilder builder = new HashCodeBuilder( 29, 51);

			builder.append( _ordinator);

			return builder.toHashCode();
		}

		public String toString()
		{
			ToStringBuilder builder = new ToStringBuilder( this);

			builder.append( "description", _description);

			return builder.toString();
		}
		
		public int compareTo(Object target_)
		{
			int compareTo = 0;
			RowType targetType = (RowType)target_;
			
			if( _ordinator < targetType._ordinator  )
			{
				compareTo = -1;
			}
			else if( _ordinator > targetType._ordinator )
			{
				compareTo = 1;
			}
			return compareTo;
		}
	}
}