// $Id: PXDefaultServlet.java,v 1.2 2004/11/29 00:46:32 jpanico Exp $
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

package org.pixory.pxapplication;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.mortbay.jetty.servlet.Default;

import org.pixory.pxnet.PXServletUtility;

public class PXDefaultServlet extends Default
{
	private static final Log LOG = LogFactory.getLog( PXDefaultServlet.class);

	public static final String RESOURCE_URI_PREFIX = "/images/";
	public static final String DEFAULT_REDIRECT_PATH = "/pxapplication";

	protected void service(
		HttpServletRequest request_,
		HttpServletResponse response_) throws ServletException, IOException
	{
		String servletPath = request_.getServletPath();

		// if it's a resource, let the default servlet handle it
		if ((servletPath != null) && (servletPath.startsWith( RESOURCE_URI_PREFIX)))
		{
			super.service( request_, response_);
		}
		// it doesn't belong here, so redirect to the front door of the
		// application
		else
		{
			StringBuffer redirectUrl = PXServletUtility.getContextUrl( request_);

			redirectUrl.append( DEFAULT_REDIRECT_PATH);
			response_.sendRedirect( redirectUrl.toString());
		}
	}

}