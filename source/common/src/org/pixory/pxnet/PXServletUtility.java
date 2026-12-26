// $Id: PXServletUtility.java,v 1.1 2004/11/23 03:47:11 jpanico Exp $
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

package org.pixory.pxnet;

import java.net.InetAddress;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXPathUtility;

public class PXServletUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXServletUtility.class);

	private static final String LOOPBACK_ADDRESS_STRING = "127.0.0.1";

	private PXServletUtility()
	{
	}

	public static StringBuffer getContextUrl(HttpServletRequest servletRequest)
	{
		StringBuffer getContextUrl = new StringBuffer( 48);

		if (servletRequest != null)
		{
			String aScheme = servletRequest.getScheme();
			String aHost = servletRequest.getServerName();
			int aPort = servletRequest.getServerPort();
			String aContextPath = servletRequest.getContextPath();

			getContextUrl.append( aScheme);
			getContextUrl.append( "://");
			getContextUrl.append( aHost);

			if (aPort > 0
				&& ((aScheme.equalsIgnoreCase( "http") && aPort != 80) || (aScheme.equalsIgnoreCase( "https") && aPort != 443)))
			{
				getContextUrl.append( ':');
				getContextUrl.append( aPort);
			}

			if (aContextPath != null)
			{
				getContextUrl.append( aContextPath);
			}
		}
		return getContextUrl;
	}

	public static String getServletUrl(HttpServletRequest servletRequest)
	{
		String getServletUrl = null;
		StringBuffer aContextBuffer = getContextUrl( servletRequest);

		if (aContextBuffer != null)
		{
			String aServletPath = servletRequest.getServletPath();
			if (aServletPath != null)
			{
				aContextBuffer.append( aServletPath);
			}
			getServletUrl = aContextBuffer.toString();
		}

		return getServletUrl;
	}

	/**
	 * lan is subnet with mask 255.255.255.0
	 */
	public static boolean isRequestFromLan(HttpServletRequest servletRequest)
	{
		boolean isRequestFromLan = false;

		if (servletRequest != null)
		{
			String aRemoteAddressString = servletRequest.getRemoteAddr();

			if (aRemoteAddressString != null)
			{
				if (LOOPBACK_ADDRESS_STRING.equals( aRemoteAddressString))
				{
					isRequestFromLan = true;
				}
				else
				{
					String aLocalPrefix = null;
					String aRemotePrefix = null;

					try
					{
						String aLocalAddressString = InetAddress.getLocalHost().getHostAddress();

						LOG.debug( "aRemoteAddressString: " + aRemoteAddressString
							+ " aLocalAddressString: " + aLocalAddressString);

						aLocalPrefix = PXPathUtility.pathByRemovingLastPathComponent(
							aLocalAddressString,
							".");
						aRemotePrefix = PXPathUtility.pathByRemovingLastPathComponent(
							aRemoteAddressString,
							".");
					}
					catch (Exception e)
					{
						LOG.warn( null, e);
					}

					if ((aLocalPrefix != null) && (aRemotePrefix != null)
						&& (aLocalPrefix.equals( aRemotePrefix)))
					{
						isRequestFromLan = true;
					}
				}
			}
		}
		return isRequestFromLan;
	}

	public static String getRequestDescription(HttpServletRequest request)
	{
		String getRequestDescription = null;
		if (request != null)
		{
			StringBuffer aDescriptionBuffer = new StringBuffer();

			aDescriptionBuffer.append( "method: " + request.getMethod() + " ");
			aDescriptionBuffer.append( "query: " + request.getQueryString() + " ");

			getRequestDescription = aDescriptionBuffer.toString();
		}
		return getRequestDescription;
	}

}