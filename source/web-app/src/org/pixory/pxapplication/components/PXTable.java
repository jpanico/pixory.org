// $Id: PXTable.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $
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

package org.pixory.pxapplication.components;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRender;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.Tapestry;
import org.apache.tapestry.bean.EvenOdd;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;

import org.pixory.pxfoundation.PXObjectUtility;
import org.pixory.pxfoundation.SZKeyValue;

public class PXTable extends BaseComponent implements PageDetachListener
{
	private static final Log LOG = LogFactory.getLog( PXTable.class);

	private static final String EVENODD_BEAN_NAME = "rowClass";

	private List _columns;
	/**
	 * pushed and pulled by the header Foreach
	 */
	private PXTableColumn _column;
	/**
	 * these rows come from the 'rows' parameter
	 */
	private List _rows;

	/**
	 * binding for the row parameter
	 */
	private IBinding _rowBinding;

	/**
	 * how many rows/batch
	 */
	private int _batchSize;

	private TableState _tableState;
	private List _sortedRows;
	private List _displayRows;

	public List getColumns()
	{
		if (_columns == null)
		{
			IRender[] someColumns = this.getContained();

			// all of the outer components should be PXTableColumn, but we're
			// going to double check just to make sure
			if ((someColumns != null) && (someColumns.length > 0))
			{
				_columns = new ArrayList( someColumns.length);

				for (int i = 0; i < someColumns.length; i++)
				{
					LOG.debug( "contained component: " + someColumns[i]);

					if (someColumns[i] instanceof PXTableColumn)
					{
						_columns.add( someColumns[i]);
					}
				}

				if (_columns.size() == 0)
				{
					LOG.warn( "no columns!");
				}
			}
		}
		return _columns;
	}

	public PXTableColumn getColumn()
	{
		return _column;
	}

	public void setColumn(PXTableColumn column)
	{
		_column = column;
	}

	public List getRows()
	{
		return _rows;
	}

	public void setRows(List rows)
	{
		_rows = rows;
	}

	/**
	 * these are the rows that are wired to the Foreach row iterator, after the
	 * raw rows are sorted and batched
	 * 
	 * @return
	 */
	public List getDisplayRows()
	{
		if (_displayRows == null)
		{
			_displayRows = this.getSortedRows();
		}
		return _displayRows;
	}

	public List getSortedRows()
	{
		if (_sortedRows == null)
		{
			_sortedRows = this.getRows();
			if (_sortedRows != null)
			{
				TableState aTableState = this.getTableState();
				String aSortKey = aTableState.getSortKey();

				if (aSortKey != null)
				{
					Comparator aKeyValueComparator = new SZKeyValue.Comparator(
						aSortKey,
						aTableState.getSortDirection());

					Collections.sort( _sortedRows, aKeyValueComparator);
				}
			}
		}
		return _sortedRows;
	}

	public boolean getColumnLinkDisabled()
	{
		boolean getColumnLinkDisabled = true;

		if (_column.getSortable())
		{
			getColumnLinkDisabled = false;
		}

		return getColumnLinkDisabled;
	}

	public void setIteratedRow(Object iteratedRow)
	{
		this.pushRow( iteratedRow);
	}

	public IBinding getRowBinding()
	{
		return _rowBinding;
	}

	public void setRowBinding(IBinding rowBinding)
	{
		_rowBinding = rowBinding;
	}

	public int getBatchSize()
	{
		return _batchSize;
	}

	public void setBatchSize(int batchSize)
	{
		_batchSize = batchSize;
	}

	/**
	 * push the iterated value through the row parameter to the parent component
	 */
	private void pushRow(Object row)
	{
		IBinding aRowBinding = this.getRowBinding();

		if (aRowBinding != null)
		{
			aRowBinding.setObject( row);
		}
	}

	public TableState getTableState()
	{
		if (_tableState == null)
		{
			_tableState = new TableState();
		}
		return _tableState;
	}

	public void setTableState(TableState tableState)
	{
		_tableState = tableState;

		Tapestry.fireObservedChange( this, "tableState", tableState);
	}

	public void selectColumn(IRequestCycle cycle)
	{
		LOG.debug( "row: " + _column);

		TableState aTableState = this.getTableState();
		String anOldSortKey = aTableState.getSortKey();
		String aNewSortKey = _column.getSortKey();

		if ((anOldSortKey != null) && (anOldSortKey.equals( aNewSortKey)))
		{
			boolean anOldSortDirection = aTableState.getSortDirection();

			aTableState.setSortDirection( !anOldSortDirection);
		}
		else
		{
			aTableState.setSortKey( aNewSortKey);
		}

		this.setTableState( aTableState);
	}

	/**
	 * HAX ALERT!! We need to find the immediately contained PXTableColumns in
	 * their rendering order, which BaseComponent does not provide access to.
	 */
	private IRender[] getContained()
	{
		IRender[] getContained = null;

		try
		{
			getContained = (IRender[]) PXObjectUtility.getFieldValue(
				this,
				"_body");
		}
		catch (NoSuchFieldException e)
		{
			LOG.warn( null, e);
		}

		return getContained;
	}

	/**
	 * @see org.apache.tapestry.AbstractComponent#prepareForRender(IRequestCycle)
	 */
	protected void prepareForRender(IRequestCycle cycle)
	{
		super.prepareForRender( cycle);

		_sortedRows = null;
		_displayRows = null;
	}

	public void pageDetached(PageEvent event)
	{
		this.reset();
	}

	private void reset()
	{
		_column = null;
		_tableState = null;
		_rows = null;
		_sortedRows = null;
		_displayRows = null;

		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();
	}

	private void resetEvenOdd()
	{
		EvenOdd aBean = (EvenOdd) this.getBeans().getBean( EVENODD_BEAN_NAME);
		if (aBean != null)
		{
			aBean.setEven( true);
		}
	}

	private static class TableState extends Object implements Serializable
	{
		private static final Log LOG = LogFactory.getLog( TableState.class);

		private String _sortKey;
		/**
		 * true means reverse the normal direction
		 */
		private boolean _sortDirection;
		private int _batchIndex;

		private TableState()
		{
		}

		private String getSortKey()
		{
			return _sortKey;
		}

		private void setSortKey(String sortKey)
		{
			_sortKey = sortKey;
		}

		private boolean getSortDirection()
		{
			return _sortDirection;
		}

		private void setSortDirection(boolean sortDirection)
		{
			_sortDirection = sortDirection;
		}

		private int getBatchIndex()
		{
			return _batchIndex;
		}

		private void setBatchIndex(int batchIndex)
		{
			_batchIndex = batchIndex;
		}

		public String toString()
		{
			return super.toString() + " [sortKey = " + this.getSortKey()
				+ ", sortDirection = " + this.getSortDirection()
				+ ", batchIndex = " + this.getBatchIndex() + "]";
		}
	}
}