// $Id: PXInvalidPropertiesFormatException.java,v 1.2 2004/11/16 15:29:37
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
package org.pixory.pxfoundation;

import java.io.IOException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXInvalidPropertiesFormatException extends IOException
{
	private static final Log LOG = LogFactory.getLog( PXInvalidPropertiesFormatException.class);

	public PXInvalidPropertiesFormatException(String message_)
	{
		super( message_);
	}

	public PXInvalidPropertiesFormatException(Throwable cause_)
	{
		super();
		super.initCause( cause_);
	}
}