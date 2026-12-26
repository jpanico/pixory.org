// $Id: PXApplicationFtpConnectionDelegate.java,v 1.2 2004/11/16 15:29:39
// jpanico Exp $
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

package org.pixory.pxapplication.net;

import java.net.Socket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxftp.PXFtpConnectionDelegate;
import org.pixory.pxftp.PXFtpUser;

import org.pixory.pxapplication.PXComposerVisit;

public class PXApplicationFtpConnectionDelegate extends Object implements
	PXFtpConnectionDelegate
{
	private static final Log LOG = LogFactory.getLog( PXApplicationFtpConnectionDelegate.class);

	private static PXApplicationFtpConnectionDelegate _instance;

	private PXApplicationFtpConnectionDelegate()
	{
	}

	public static PXApplicationFtpConnectionDelegate getInstance()
	{
		if (_instance == null)
		{
			_instance = new PXApplicationFtpConnectionDelegate();
		}
		return _instance;
	}

	public boolean acceptConnection(Socket controlSocket)
	{
		// we can screw this down later
		return true;
	}

	public PXFtpUser getUser(String userName, Socket controlSocket)
	{
		PXFtpUser getUser = null;

		if ((userName != null) && (controlSocket != null))
		{
			String aSessionId = PXComposerVisit.getAuthenticatedSessionId( userName);
			if (aSessionId != null)
			{
				LOG.debug( "creating new PXFtpUser for userName: " + userName
					+ " sessionId: " + aSessionId);
				getUser = new PXApplicationFtpUser( userName, aSessionId);
			}
			else
			{
				LOG.debug( "no authenticated sessionId for userName: " + userName);
			}

		}
		return getUser;
	}

}