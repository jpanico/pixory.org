// $Id: PXDefaultFtpUser.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 * 
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in the
 * LICENSE file.
 */

// originally from circa 2001 version of ranab.server.ftp;
package org.pixory.pxftp;

import java.io.File;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXDefaultFtpUser extends Object implements PXFtpUser
{
	private static final Log LOG = LogFactory.getLog( PXDefaultFtpUser.class);

	private static final File ROOT_DIRECTORY = new File( "f:\\images");

	private String _userName;
	private boolean _isLoggedIn;
	private PXVirtualDirectory _directory;

	public PXDefaultFtpUser(String userName)
	{
		_userName = userName;
	}

	public String getUserName()
	{
		return _userName;
	}

	public boolean authenticate(String passwd)
	{
		return true;
	}

	public boolean isLoggedIn()
	{
		return _isLoggedIn;
	}

	public PXVirtualDirectory getDirectory()
	{
		if (_directory == null)
		{
			_directory = new PXVirtualDirectory();
			_directory.setRootDirectory( ROOT_DIRECTORY);
			_directory.setWritePermission( true);
		}
		return _directory;
	}
}