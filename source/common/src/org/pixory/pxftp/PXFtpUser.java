// $Id: PXFtpUser.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 * 
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in the
 * LICENSE file.
 */

// originally from circa 2001 version of ranab.server.ftp;
package org.pixory.pxftp;

public interface PXFtpUser
{

	public String getUserName();

	public boolean authenticate(String passwd);

	public boolean isLoggedIn();

	public PXVirtualDirectory getDirectory();

}