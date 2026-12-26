//  Copyright 2004-2005 The Apache Software Foundation
//
// Licensed under the Apache License, Version 2.0 (the "License");
//$Id: PXComponentMessages.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.text.MessageFormat;
import java.util.Locale;

import org.apache.tapestry.IMessages;

import org.pixory.pxfoundation.PXStringBundle;


public class PXComponentMessages extends Object implements IMessages
{
    private PXStringBundle _strings;
    private Locale _locale;

    public PXComponentMessages(Locale locale_, PXStringBundle strings_)
    {
        _locale = locale_;
        _strings = strings_;
    }

    /**
     * N.B. defaultValue_ is ignored
     */
    public String getMessage(String key_, String defaultValue_)
    {
        return this.getMessage(key_);
    }

    public String getMessage(String key_)
	{
		String getMessage = _strings.getString( key_);

		if (getMessage == null)
		{
			getMessage = "[" + key_.toUpperCase() + "]";
		}
		
		return getMessage;
	}

    public String format(String key, Object argument1, Object argument2, Object argument3)
    {
        return this.format(key, new Object[] { argument1, argument2, argument3 });
    }

    public String format(String key, Object argument1, Object argument2)
    {
        return this.format(key, new Object[] { argument1, argument2 });
    }

    public String format(String key, Object argument)
    {
        return this.format(key, new Object[] { argument });
    }

    public String format(String key, Object[] arguments)
    {
        String pattern = this.getMessage(key);

		// This ugliness is mandated for JDK 1.3 compatibility, which has a bug 
		// in MessageFormat ... the
		// pattern is applied in the constructor, using the system default Locale,
		// regardless of what locale is later specified!
		// It appears that the problem does not exist in JDK 1.4.
		
        MessageFormat messageFormat = new MessageFormat("");
        messageFormat.setLocale(_locale);
        messageFormat.applyPattern(pattern);

        return messageFormat.format(arguments);
    }

}
