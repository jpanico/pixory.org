// $Id: PXPathBar.java,v 1.4 2004/11/17 21:52:23 jpanico Exp $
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

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

public class PXPathBar extends BaseComponent implements PageDetachListener,
	PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( PXPathBar.class);

	private static final String PATH_ELEMENT_CSS_CLASS = "path_element";
	private static final String SELECTED_PATH_ELEMENT_CSS_CLASS = "selected_path_element";

	private PXPathBarDelegate _delegate;

	private List _pathElements;
	// pushed and pulled by the foreach
	private String _pathElement;
	private List _runningPath;

	public PXPathBar()
	{
	}

	public PXPathBarDelegate getDelegate()
	{
		return _delegate;
	}

	public void setDelegate(PXPathBarDelegate delegate)
	{
		_delegate = delegate;
	}

	public List getPathElements()
	{
		if (_pathElements == null)
		{
			PXPathBarDelegate aDelegate = this.getDelegate();

			if (aDelegate != null)
			{
				IRequestCycle aRequestCyle = this.getPage().getRequestCycle();

				_pathElements = aDelegate.getPathElements( aRequestCyle);
			}
		}
		return _pathElements;
	}

	public String getPathElement()
	{
		return _pathElement;
	}

	public void setPathElement(String pathElement)
	{
		_pathElement = pathElement;

		if (_runningPath == null)
		{
			_runningPath = new ArrayList();
		}

		_runningPath.add( pathElement);
	}

	public boolean getDisplayElementSeparator()
	{
		boolean getDisplay = false;

		if ((_runningPath != null) && (_runningPath.size() > 1))
		{
			getDisplay = true;
		}
		return getDisplay;
	}

	public String getPathElementCssClass()
	{
		String getPathElementCssClass = PATH_ELEMENT_CSS_CLASS;

		if ((_pathElements != null) && (_runningPath != null))
		{
			if (_pathElements.size() == _runningPath.size())
			{
				getPathElementCssClass = SELECTED_PATH_ELEMENT_CSS_CLASS;
			}
		}
		return getPathElementCssClass;
	}

	/**
	 * action method
	 */
	public void selectPath(IRequestCycle cycle)
	{
		LOG.debug( "path: " + _runningPath);

		PXPathBarDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			aDelegate.selectPath( _runningPath, cycle);
		}
	} // end action methods

	/** PageDetachListener interface method */
	public void pageDetached(PageEvent event)
	{
		_pathElements = null;
		_pathElement = null;
		_runningPath = null;
	}

	/** PageRenderListener interface method */
	public void pageBeginRender(PageEvent event)
	{
		_pathElements = null;
		_pathElement = null;
		_runningPath = null;
	}

	/** PageRenderListener interface method */
	public void pageEndRender(PageEvent event)
	{
	}
}