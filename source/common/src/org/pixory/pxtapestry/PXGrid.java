// $Id: PXGrid.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;

public class PXGrid extends BaseComponent implements PageDetachListener,
	PXListTraversorDelegate
{
	private static final Log LOG = LogFactory.getLog( PXGrid.class);

	private IBinding _sourceBinding;
	private IBinding _startIndexBinding;
	private IBinding _numRowsBinding;
	private IBinding _numColumnsBinding;
	private List _source;
	private int _startIndex;

	private int _numColumns;
	private int _numRows;
	private int _batchSize = -1;

	public PXListTraversorDelegate getTraversorDelegate()
	{
		return this;
	}

	public int getSize()
	{
		int getSize = 0;
		List aSource = this.getSource();

		if (aSource != null)
		{
			getSize = aSource.size();
		}
		return getSize;
	}

	public int getSelectionIndex()
	{
		return this.getStartIndex();
	}

	public void setSelectionIndex(int index, IRequestCycle cycle)
	{
		this.setStartIndex( index);
	}

	public int getTraversalBatchSize()
	{
		return this.getBatchSize();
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

	public void setStartIndex(int startIndex)
	{
		IBinding aStartIndexBinding = this.getStartIndexBinding();

		if (aStartIndexBinding != null)
		{
			aStartIndexBinding.setInt( startIndex);
		}
	}

	// nominal batch size
	private int getBatchSize()
	{
		if (_batchSize == -1)
		{
			_batchSize = this.getNumRows() * this.getNumColumns();
		}
		return _batchSize;
	}

	public void pageDetached(PageEvent event)
	{
		_source = null;
		_batchSize = -1;

	}

}