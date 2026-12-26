// $Id: PXSimpleAuthenticator.java,v 1.1 2004/11/23 03:47:11 jpanico Exp $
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

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXSimpleAuthenticator extends Authenticator
{
	private static final Log LOG = LogFactory.getLog( PXSimpleAuthenticator.class);

	private String _username;
	private String _password;
	private PasswordAuthentication _passwordAuthentication;

	public PXSimpleAuthenticator(String username, String password)
		throws IllegalArgumentException
	{
		if ((username != null) && (password != null))
		{
			_username = username;
			_password = password;
		}
		else
		{
			String aMessage = "PXSimpleAuthenticator(String,String) does not accept null arguments";

			throw new IllegalArgumentException( aMessage);
		}
	}

	protected PasswordAuthentication getPasswordAuthentication()
	{
		if (_passwordAuthentication == null)
		{
			_passwordAuthentication = new PasswordAuthentication(
				_username,
				_password);
		}
		return _passwordAuthentication;
	}
}