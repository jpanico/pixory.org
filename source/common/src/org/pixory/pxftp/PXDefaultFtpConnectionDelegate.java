// $Id: PXDefaultFtpConnectionDelegate.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 * 
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in the
 * LICENSE file.
 */

// originally from circa 2001 version of ranab.server.ftp;
package org.pixory.pxftp;

import java.net.Socket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXDefaultFtpConnectionDelegate extends Object implements
	PXFtpConnectionDelegate
{
	private static final Log LOG = LogFactory.getLog( PXDefaultFtpConnectionDelegate.class);

	public boolean acceptConnection(Socket controlSocket)
	{
		return true;
	}

	/**
	 * return null if userName is not valid on this socket
	 */
	public PXFtpUser getUser(String userName, Socket controlSocket)
	{
		PXFtpUser getUser = null;

		if ((userName != null) && (controlSocket != null))
		{
			if (userName.equals( "jelle"))
			{
				getUser = new PXDefaultFtpUser( userName);
			}
		}
		return getUser;
	}
}