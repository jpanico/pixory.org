// $Id: PXMenuPane.java,v 1.4 2004/11/17 21:52:23 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

public class PXMenuPane extends BaseComponent implements PageDetachListener,
	PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( PXMenuPane.class);

	/**
	 * css classes
	 */
	private static final String REGULAR_MENU_PANE_CELL_CLASS = "menu_pane_cell";
	private static final String SELECTED_MENU_PANE_CELL_CLASS = "selected_menu_pane_cell";

	private IBinding _delegateBinding;
	private IBinding _disabledBinding;
	// pushed and pulled by the foreach
	private String _label;
	private String _selectedLabel;

	public PXMenuPane()
	{
	}

	public IBinding getDelegateBinding()
	{
		return _delegateBinding;
	}

	public void setDelegateBinding(IBinding value)
	{
		_delegateBinding = value;
	}

	public IBinding getDisabledBinding()
	{
		return _disabledBinding;
	}

	public void setDisabledBinding(IBinding value)
	{
		_disabledBinding = value;
	}

	public List getLabels()
	{
		List labels = null;
		PXMenuPaneDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			IRequestCycle aRequestCyle = this.getPage().getRequestCycle();

			labels = aDelegate.getMenuPaneLabels( aRequestCyle);
		}
		return labels;
	}

	public String getLabel()
	{
		return _label;
	}

	public void setLabel(String label)
	{
		_label = label;
	}

	public String getSelectedLabel()
	{
		if (_selectedLabel == null)
		{
			PXMenuPaneDelegate aDelegate = this.getDelegate();
			if (aDelegate != null)
			{
				IRequestCycle aRequestCyle = this.getPage().getRequestCycle();
				_selectedLabel = aDelegate.getSelectedMenuPaneLabel( aRequestCyle);
			}
		}
		return _selectedLabel;
	}

	public boolean isLabelSelected()
	{
		boolean isLabelSelected = false;
		String aLabel = this.getLabel();
		String aSelectedLabel = this.getSelectedLabel();

		if ((aLabel != null) && (aSelectedLabel != null)
			&& (aLabel.equals( aSelectedLabel)))
		{
			isLabelSelected = true;
		}
		return isLabelSelected;
	}

	public boolean getIsLabelCellDisabled()
	{
		boolean getIsLabelCellDisabled = true;

		if (!this.isDisabled() && !this.isLabelSelected())
		{
			getIsLabelCellDisabled = false;
		}
		return getIsLabelCellDisabled;
	}

	public String getLabelCellCssClass()
	{
		String getLabelCellCssClass = REGULAR_MENU_PANE_CELL_CLASS;

		if (this.isLabelSelected())
		{
			getLabelCellCssClass = SELECTED_MENU_PANE_CELL_CLASS;
		}
		return getLabelCellCssClass;
	}

	// action methods
	public void selectLabel(IRequestCycle cycle)
	{
		PXMenuPaneDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			aDelegate.selectMenuPaneLabel( _label, cycle);
		}
	}

	// end action methods

	public PXMenuPaneDelegate getDelegate()
	{
		PXMenuPaneDelegate aDelegate = null;

		if (_delegateBinding != null)
		{
			aDelegate = (PXMenuPaneDelegate) _delegateBinding.getObject();
		}
		return aDelegate;
	}

	public boolean isDisabled()
	{
		boolean isDisabled = false;

		if (_disabledBinding != null)
		{
			isDisabled = _disabledBinding.getBoolean();
		}
		return isDisabled;
	}

	/** PageDetachListener interface method */
	public void pageDetached(PageEvent event)
	{
		_label = null;
		_selectedLabel = null;
	}

	/** PageRenderListener interface method */
	public void pageBeginRender(PageEvent event)
	{
		_label = null;
		_selectedLabel = null;
	}

	/** PageRenderListener interface method */
	public void pageEndRender(PageEvent event)
	{
	}
}