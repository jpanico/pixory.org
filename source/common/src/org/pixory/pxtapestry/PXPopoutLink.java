// $Id: PXPopoutLink.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.net.URLEncoder;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;

public class PXPopoutLink extends BaseComponent implements PageDetachListener
{
	private static final Log LOG = LogFactory.getLog( PXPopoutLink.class);

	private static final String DEFAULT_WINDOW_NAME = "_popout_link_window_";
	private static final Integer DEFAULT_WINDOW_HEIGHT = new Integer( 480);
	private static final Integer DEFAULT_WINDOW_WIDTH = new Integer( 640);

	private IBinding _urlBinding;
	private IBinding _windowNameBinding;
	private IBinding _windowHeightBinding;
	private IBinding _windowWidthBinding;
	private String _popoutFunctionName;
	private String _windowName;
	private Integer _windowHeight;
	private Integer _windowWidth;
	private boolean _needsToGenerateScript = true;

	public IBinding getUrlBinding()
	{
		return _urlBinding;
	}

	public void setUrlBinding(IBinding urlBinding)
	{
		_urlBinding = urlBinding;
	}

	public IBinding getWindowNameBinding()
	{
		return _windowNameBinding;
	}

	public void setWindowNameBinding(IBinding windowNameBinding)
	{
		_windowNameBinding = windowNameBinding;
	}

	public IBinding getWindowHeightBinding()
	{
		return _windowHeightBinding;
	}

	public void setWindowHeightBinding(IBinding windowHeightBinding)
	{
		_windowHeightBinding = windowHeightBinding;
	}

	public IBinding getWindowWidthBinding()
	{
		return _windowWidthBinding;
	}

	public void setWindowWidthBinding(IBinding windowWidthBinding)
	{
		_windowWidthBinding = windowWidthBinding;
	}

	public String getPopoutFunctionName()
	{
		if (_popoutFunctionName == null)
		{
			_popoutFunctionName = "_" + this.getIdPath().replace( '.', '_');
		}
		return _popoutFunctionName;
	}

	public String getUrl()
	{
		IBinding aUrlBinding = this.getUrlBinding();

		if (aUrlBinding != null)
		{
			return (String) aUrlBinding.getObject();
		}

		return null;
	}

	public String getLinkHref()
	{
		try
		{
			// Setting this to false prevents multiple javascript generation
			this.setNeedsToGenerateScript( false);

			String aUrl = this.getUrl();

			if (aUrl != null)
			{
				// TTT: find out why this is necessary
				String newUrl = URLEncoder.encode( aUrl, "utf-8");

				return "javascript:" + this.getPopoutFunctionName() + "(\""
					+ newUrl + "\")";
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		return null;
	}

	public String getWindowName()
	{
		if (_windowName == null)
		{
			IBinding aWindowNameBinding = this.getWindowNameBinding();
			if (aWindowNameBinding != null)
			{
				_windowName = (String) aWindowNameBinding.getObject();
			}
			else
			{
				_windowName = DEFAULT_WINDOW_NAME;
			}
		}
		return _windowName;
	}

	public Integer getWindowHeight()
	{
		if (_windowHeight == null)
		{
			IBinding aWindowHeightBinding = this.getWindowHeightBinding();
			if (aWindowHeightBinding != null)
			{
				_windowHeight = (Integer) aWindowHeightBinding.getObject();
			}
			else
			{
				_windowHeight = DEFAULT_WINDOW_HEIGHT;
			}
		}
		return _windowHeight;
	}

	public Integer getWindowWidth()
	{
		if (_windowWidth == null)
		{
			IBinding aWindowWidthBinding = this.getWindowWidthBinding();
			if (aWindowWidthBinding != null)
			{
				_windowWidth = (Integer) aWindowWidthBinding.getObject();
			}
			else
			{
				_windowWidth = DEFAULT_WINDOW_WIDTH;
			}
		}
		return _windowWidth;
	}

	public boolean getNeedsToGenerateScript()
	{
		return _needsToGenerateScript;
	}

	public void setNeedsToGenerateScript(boolean aValue)
	{
		_needsToGenerateScript = aValue;
	}

	public void pageDetached(PageEvent event)
	{
		_popoutFunctionName = null;
		_windowName = null;
		_windowHeight = null;
		_windowWidth = null;
		_needsToGenerateScript = true;
	}
}