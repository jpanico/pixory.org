// $Id: PXGridFrame.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;

public class PXGridFrame extends BaseComponent implements PageDetachListener
{
	private static final Log LOG = LogFactory.getLog( PXGridFrame.class);

	private IBinding _sourceBinding;
	private IBinding _startIndexBinding;
	private IBinding _valueBinding;
	private IBinding _numRowsBinding;
	private IBinding _numColumnsBinding;
	private List _source;
	private int _startIndex;
	private Integer _currentRowIndex;
	private Integer _currentColumnIndex;
	private String _cellHeightString;
	private String _cellWidthString;

	private int _numColumns;
	private int _numRows;
	private int _batchSize = -1;

	/**
	 * @see org.apache.tapestry.AbstractComponent#prepareForRender(IRequestCycle)
	 */
	protected void prepareForRender(IRequestCycle cycle)
	{
		super.prepareForRender( cycle);

		_source = null;
		_currentRowIndex = null;
		_currentColumnIndex = null;
		_cellHeightString = null;
		_cellWidthString = null;

		_batchSize = -1;
	}

	public IBinding getSourceBinding()
	{
		return _sourceBinding;
	}

	public void setSourceBinding(IBinding sourceBinding)
	{
		_sourceBinding = sourceBinding;
	}

	public List getSource()
	{
		if (_source == null)
		{
			IBinding aSourceBinding = this.getSourceBinding();

			if (aSourceBinding != null)
			{
				_source = (List) aSourceBinding.getObject();
			}
		}
		return _source;
	}

	public IBinding getStartIndexBinding()
	{
		return _startIndexBinding;
	}

	public void setStartIndexBinding(IBinding startIndexBinding)
	{
		_startIndexBinding = startIndexBinding;
	}

	public IBinding getValueBinding()
	{
		return _valueBinding;
	}

	public void setValueBinding(IBinding valueBinding)
	{
		_valueBinding = valueBinding;
	}

	public IBinding getNumRowsBinding()
	{
		return _numRowsBinding;
	}

	public void setNumRowsBinding(IBinding numRowsBinding)
	{
		_numRowsBinding = numRowsBinding;
	}

	public IBinding getNumColumnsBinding()
	{
		return _numColumnsBinding;
	}

	public void setNumColumnsBinding(IBinding numColumnsBinding)
	{
		_numColumnsBinding = numColumnsBinding;
	}

	public int getNumRows()
	{
		IBinding aNumRowsBinding = this.getNumRowsBinding();

		return aNumRowsBinding.getInt();
	}

	public int getNumColumns()
	{
		IBinding aNumColumnsBinding = this.getNumColumnsBinding();

		return aNumColumnsBinding.getInt();
	}

	public List getRowIndexes()
	{
		List getRowIndexes = null;
		int aNumRows = this.getNumRows();

		if (aNumRows > 0)
		{
			getRowIndexes = new ArrayList( aNumRows);

			for (int i = 0; i < aNumRows; i++)
			{
				Integer aRowIndex = new Integer( i);

				getRowIndexes.add( aRowIndex);
			}
		}
		return getRowIndexes;
	}

	public List getColumnIndexes()
	{
		List getColumnIndexes = null;
		int aNumColumns = this.getNumColumns();

		if (aNumColumns > 0)
		{
			getColumnIndexes = new ArrayList( aNumColumns);

			for (int i = 0; i < aNumColumns; i++)
			{
				Integer aColumnIndex = new Integer( i);

				getColumnIndexes.add( aColumnIndex);
			}
		}
		return getColumnIndexes;
	}

	public int getStartIndex()
	{
		int getStartIndex = -1;
		IBinding aStartIndexBinding = this.getStartIndexBinding();

		if (aStartIndexBinding != null)
		{
			getStartIndex = aStartIndexBinding.getInt();
		}
		return getStartIndex;
	}

	/**
	 * is the currentBatchIndex, currentRowIndex, currentColumnIndex within the
	 * bounds of the album pages available
	 */
	public boolean getHasCurrentCell()
	{
		boolean getHasCurrentCell = false;
		int aCurrentIndex = this.getNominalElementIndex();

		if (aCurrentIndex >= 0)
		{
			List aSource = this.getSource();
			if (aSource != null)
			{
				int aSourceSize = aSource.size();
				if ((aSourceSize > 0) && (aCurrentIndex < aSourceSize))
				{
					getHasCurrentCell = true;
				}
			}
		}
		return getHasCurrentCell;
	}

	/**
	 * the page index implied by the currentBatchIndex, currentRowIndex and
	 * currentColumn index. Can exceed the actual number of pages available in
	 * album. Used to decide if current cell is occupied or not
	 */
	public int getNominalElementIndex()
	{
		int getNominalElementIndex = -1;

		int aStartIndex = this.getStartIndex();
		int aRowSize = this.getNumColumns();
		Integer aCurrentColumnIndexValue = this.getCurrentColumnIndex();
		Integer aCurrentRowIndexValue = this.getCurrentRowIndex();

		if ((aCurrentColumnIndexValue != null) && (aCurrentRowIndexValue != null))
		{
			int aCurrentRowIndex = aCurrentRowIndexValue.intValue();
			int aCurrentColumnIndex = aCurrentColumnIndexValue.intValue();

			getNominalElementIndex = (aStartIndex + (aRowSize * aCurrentRowIndex) + aCurrentColumnIndex);
		}
		return getNominalElementIndex;
	}

	public Object getCurrentElement()
	{
		Object getCurrentElement = null;
		List aSource = this.getSource();

		if (aSource != null)
		{
			int aNominalIndex = this.getNominalElementIndex();
			if (aNominalIndex < aSource.size())
			{
				getCurrentElement = aSource.get( aNominalIndex);
			}
		}
		return getCurrentElement;
	}

	// these accessor methods are pushed and pulled by the RowIterator
	public Integer getCurrentRowIndex()
	{
		return _currentRowIndex;
	}

	public void setCurrentRowIndex(Integer currentRowIndex)
	{
		_currentRowIndex = currentRowIndex;
	}

	// these accessor methods are pushed and pulled by the ColumnIterator
	public Integer getCurrentColumnIndex()
	{
		return _currentColumnIndex;
	}

	public void setCurrentColumnIndex(Integer currentColumnIndex)
	{
		_currentColumnIndex = currentColumnIndex;
		this.pushValue();
	}

	/** push the iterated value to the parent component */
	private void pushValue()
	{
		Object aCurrentValue = this.getCurrentElement();
		IBinding aValueBinding = this.getValueBinding();

		if ((aCurrentValue != null) && (aValueBinding != null))
		{
			aValueBinding.setObject( aCurrentValue);
		}
	}

	// this feeds to an html td attribute
	public String getCellWidthString()
	{
		if (_cellWidthString == null)
		{
			int aNumColumns = this.getNumColumns();
			int aCellWidth = 100;

			if (aNumColumns > 0)
			{
				aCellWidth = aCellWidth / aNumColumns;
			}
			_cellWidthString = aCellWidth + "%";
		}
		return _cellWidthString;
	}

	// this feeds to an html td attribute
	public String getCellHeightString()
	{
		if (_cellHeightString == null)
		{
			int aNumRows = this.getNumRows();
			int aCellHeight = 100;

			if (aNumRows > 0)
			{
				aCellHeight = aCellHeight / aNumRows;
			}
			_cellHeightString = aCellHeight + "%";
		}
		return _cellHeightString;
	}

	/**
	 * PageDetachListener method
	 */
	public void pageDetached(PageEvent event)
	{
		_source = null;

		_currentRowIndex = null;
		_currentColumnIndex = null;
		_cellHeightString = null;
		_cellWidthString = null;

		_batchSize = -1;
	}

}