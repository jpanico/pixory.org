// $Id: GroupListEditor.java,v 1.5 2005/01/18 22:34:29 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.util.HashSet;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

public class AlbumPropertiesListEditor extends ApplicationComposerFormPage implements
	PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( AlbumPropertiesListEditor.class);

	private static final String NEW_KEY = "new-label";

	private Set _rows;
	private Row _row;

   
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
		
		_rows = null;
		
		super.pageEndRender(event);
	}

	public Set getRows()
	{
		if (_rows == null)
		{
			_rows = new HashSet();
			
			for(int i=0;i<5;i++)
			{
				_rows.add( new Row("row" + i));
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

	/**
	 * action method
	 */
	public void newContact(IRequestCycle cycle_)
	{
		LOG.debug( "newContact...");

	}

	public void selectRow(IRequestCycle cycle_)
	{
		LOG.debug( "selecting _row: " + _row);

	}

	public void deleteRow(IRequestCycle cycle)
	{
		LOG.debug( "deleting");

		try
		{
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	/**
	 * not used here because of multiple submit buttons
	 */
	public void submitForm(IRequestCycle cycle)
	{
	}

	public void detach()
	{
		_rows = null;
		_row = null;

		super.detach();
	}
	
	public static class Row extends Object
	{
		private String _name;
		
		public Row(String name_)
		{
			_name = name_;
		}
		
		public String getName()
		{
			return _name;
		}
		
		public void setName(String name_)
		{
			_name = name_;
		}
	}
}