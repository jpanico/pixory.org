// $Id: PXApplicationServlet.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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
package org.pixory.pxtapestry;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.ApplicationServlet;

/**
 * give global visibility to the Application singleton
 */
public class PXApplicationServlet extends ApplicationServlet
{
	private static final Log LOG = LogFactory.getLog( PXApplicationServlet.class);

	private static PXApplicationServlet _instance;

	public static PXApplicationServlet getInstance()
	{
		return _instance;
	}

	public void init(ServletConfig config) throws ServletException
	{
		LOG.info( "config: " + config);

		super.init( config);

		_instance = this;
	}
}