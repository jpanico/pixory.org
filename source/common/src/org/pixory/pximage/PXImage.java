// $Id: PXImage.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pximage;

import java.io.InputStream;
import java.util.Date;

/**
 * An abstraction for an Image. Path is completely abstract-- it only has
 * meaning to subclasses. N.B. the contract of this interface requires that
 * implementors have a constructor that takes a single String arg for the path
 */
public interface PXImage
{
	public static final int NOT_AVAILABLE = -1;
	public static final Class[] CONSTRUCTOR_SIGNATURE = { String.class };

	String getPath() throws PXImageException;

	InputStream getInputStream() throws PXImageException;

	long getLength() throws PXImageException;

	String getMIMEType() throws PXImageException;

	int getWidth() throws PXImageException;

	int getHeight() throws PXImageException;

	Date getLastModified() throws PXImageException;

	void close();
}