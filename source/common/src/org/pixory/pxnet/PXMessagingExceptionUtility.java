// $Id: PXMessagingExceptionUtility.java,v 1.1 2004/11/23 03:47:11 jpanico Exp $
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

import javax.mail.MessagingException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXMessagingExceptionUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXMessagingExceptionUtility.class);

	private static final String NESTED_EXCEPTION_PATTERN = "nested exception is:[\\s,\\w,\\.]+:";

	private PXMessagingExceptionUtility()
	{
	}

	/**
	 * strips out all the references to java classes, uncoverering just the core
	 * messages in the MessagingException stack. The goal is to produce something
	 * that is more presentable to an end user
	 */
	public static String getUserMessage(MessagingException exception)
	{
		String getUserMessage = null;
		if (exception != null)
		{
			String aMessage = exception.getMessage();

			getUserMessage = aMessage.replaceAll( NESTED_EXCEPTION_PATTERN, "");
		}
		return getUserMessage;
	}
}