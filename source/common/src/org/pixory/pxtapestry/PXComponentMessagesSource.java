//$Id: PXComponentMessagesSource.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IComponent;
import org.apache.tapestry.IMessages;
import org.apache.tapestry.engine.IComponentMessagesSource;

import org.pixory.pxfoundation.PXStringBundle;

public class PXComponentMessagesSource extends Object implements
	IComponentMessagesSource
{
	private static final Log LOG = LogFactory.getLog( PXComponentMessagesSource.class);

	/**
	 * Clears the cache of read properties files.
	 *  
	 */
	public void reset()
	{
		PXStringBundle.reset();
	}

	public IMessages getMessages(IComponent component_)
	{
		IMessages getMessages = null;

		LOG.debug( "component: " + component_);

		if (component_ != null)
		{
			Class componentClass = component_.getClass();
			String className = componentClass.getName();
			
			if( StringUtils.contains(className,"$Enhance"))
			{
				// the user class has been runtime "enhanced" by Tapestry, so
				// we need to get back to the user class
				componentClass = componentClass.getSuperclass();
			}
			
			Locale locale = component_.getPage().getLocale();
			PXStringBundle strings = PXStringBundle.getBundle(
				componentClass,
				locale);
			if (strings != null)
			{
				getMessages = new PXComponentMessages(locale, strings);
			}
		}
		return getMessages;
	}

}