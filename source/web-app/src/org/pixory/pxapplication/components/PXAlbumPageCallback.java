//$Id: PXAlbumPageCallback.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

package org.pixory.pxapplication.components;

import org.apache.tapestry.ApplicationRuntimeException;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.Tapestry;
import org.apache.tapestry.callback.ICallback;

/**
 * This is a clone of the Tapestry ExternalCallback, but for use with
 * IPXAlbumPages/PXAlbumPageService
 */
public class PXAlbumPageCallback implements ICallback
{
	private String _pageName;
	private Object[] _parameters;

	/**
	 * Creates a new ExternalCallback for the named <tt>IExternalPage</tt>.
	 * The parameters (which may be null) is retained, not copied.
	 *  
	 */

	public PXAlbumPageCallback(String pageName_, Object[] parameters_)
	{
		_pageName = pageName_;
		_parameters = parameters_;
	}

	/**
	 * Creates a new ExternalCallback for the page. The parameters (which may be
	 * null) is retained, not copied.
	 *  
	 */

	public PXAlbumPageCallback(PXAlbumPage page_, Object[] parameters_)
	{
		_pageName = page_.getPageName();
		_parameters = parameters_;
	}

	/**
	 * Invokes {@link IRequestCycle#setPage(String)}to select the previously
	 * identified <tt>IExternalPage</tt> as the response page and activates the
	 * page by invoking <tt>activateExternalPage()</tt> with the callback
	 * parameters and request cycle.
	 *  
	 */

	public void performCallback(IRequestCycle cycle_)
	{
		try
		{
			PXAlbumPage page = (PXAlbumPage) cycle_.getPage( _pageName);

			String albumId = null;
			Integer albumPageNumber = null;

			if ((_parameters != null) && (_parameters.length > 0))
			{
				albumId = (String) _parameters[0];

				if (_parameters.length > 1)
				{
					albumPageNumber = new Integer( (String) _parameters[1]);
				}
			}

			page.activateAlbumPage( albumId, albumPageNumber, cycle_);
			cycle_.activate( page);
		}
		catch (ClassCastException ex)
		{
			throw new ApplicationRuntimeException( Tapestry.format(
				"ExternalCallback.page-not-compatible",
				_pageName), ex);
		}
	}

	public String toString()
	{
		StringBuffer buffer = new StringBuffer( "PXAlbumPageCallback[");

		buffer.append( _pageName);
		buffer.append( '/');

		if (_parameters != null)
		{
			String sep = " ";

			for (int i = 0; i < _parameters.length; i++)
			{
				buffer.append( sep);
				buffer.append( _parameters[i]);

				sep = ", ";
			}
		}

		buffer.append( ']');

		return buffer.toString();
	}
}