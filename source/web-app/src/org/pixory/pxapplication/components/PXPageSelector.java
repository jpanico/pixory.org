// $Id: PXPageSelector.java,v 1.1 2005/01/17 14:59:33 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;
import org.apache.tapestry.form.IPropertySelectionModel;
import org.apache.tapestry.form.StringPropertySelectionModel;

public class PXPageSelector extends BaseComponent implements PageDetachListener,
	PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( PXPageSelector.class);

	private IBinding _delegateBinding;
	private IPropertySelectionModel _model;
	private String _selectedPage;
	
	public PXPageSelector()
	{
	}

	public IBinding getDelegateBinding()
	{
		return _delegateBinding;
	}
	
	public void setDelegateBinding(IBinding delegateBinding_)
	{
		_delegateBinding = delegateBinding_;
	}
	
	public PXPageSelectorDelegate getDelegate()
	{
		IBinding delegateBinding = this.getDelegateBinding();
		
		return (PXPageSelectorDelegate)delegateBinding.getObject();
	}

	public boolean getShowSelection()
	{
		boolean getShowSelection = false;
		PXPageSelectorDelegate delegate = this.getDelegate();
		
		if( delegate != null)
		{
			IRequestCycle cycle = this.getPage().getRequestCycle();
			String[] pages = delegate.getPageLabels(cycle);
			
			if( (pages != null) && (pages.length > 1))
			{
				getShowSelection = true;
			}
		}
		return getShowSelection;
	}
	
	public String getSelectedPage()
	{
		if( _selectedPage == null)
		{
			PXPageSelectorDelegate delegate = this.getDelegate();
			
			if( delegate != null)
			{
				IRequestCycle cycle = this.getPage().getRequestCycle();
				
				_selectedPage = delegate.getSelectedPageLabel(cycle);
				
				LOG.debug("_selectedPage: " + _selectedPage);
			}
		}
		return _selectedPage;
	}
	
	public void setSelectedPage(String page_)
	{
		_selectedPage = page_;
	}
	
	public IPropertySelectionModel getModel()
	{
		LOG.debug("getting model");
		
		if( _model == null)
		{
			PXPageSelectorDelegate delegate = this.getDelegate();
			
			LOG.debug("delegate: " + delegate);
			
			if( delegate != null)
			{
				IRequestCycle cycle = this.getPage().getRequestCycle();
				
				_model = new StringPropertySelectionModel( delegate.getPageLabels(cycle));
				
				LOG.debug("_model: " + _model);
			}
		}
		
		LOG.debug("_model: " + _model);
		return _model;
	}
	
	/**
	 * listener method
	 */
	public void select(IRequestCycle cycle_)
	{
		LOG.debug("selected page: " + this.getSelectedPage());
		
		PXPageSelectorDelegate delegate = this.getDelegate();
		
		if( delegate != null)
		{
			delegate.selectPageLabel(this.getSelectedPage(), cycle_);
		}
	}
	
	/** 
	 * PageDetachListener interface method 
	 */
	public void pageDetached(PageEvent event)
	{
		_model = null;
		_selectedPage = null;
	}

	/** 
	 * PageRenderListener interface method 
	 */
	public void pageBeginRender(PageEvent event)
	{
		_model = null;
		_selectedPage = null;
	}

	/** 
	 * PageRenderListener interface method 
	 */
	public void pageEndRender(PageEvent event)
	{
	}
}