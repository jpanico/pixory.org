// $Id: PXInvocation.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.lang.reflect.InvocationTargetException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * holds a method invocation for future calling
 */
public class PXInvocation extends Object
{
	private static final Log LOG = LogFactory.getLog( PXInvocation.class);

	private String _methodName;
	private Object[] _args;

	public PXInvocation(String methodName, Object[] args)
	{
		if ((methodName != null))
		{
			_methodName = methodName;
			_args = args;
		}
		else
		{
			String aMessage = "PXInvocation does not accept null methodname";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public String getMethodName()
	{
		return _methodName;
	}

	public Object[] getArgs()
	{
		return _args;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( _methodName + ",");
		toStringBuffer.append( _args + "]");

		return toStringBuffer.toString();
	}

	/**
	 * in case you want to check whether the method exists, without having to
	 * actually invoke the method
	 */
	public void validateMethod(Object target) throws NoSuchMethodException
	{
		if (PXObjectUtility.getMethod( _methodName, _args, target) == null)
		{
			String aMessage = "No method named '" + _methodName + "' with arg: "
				+ _args + " on target: " + target;
			throw new NoSuchMethodException( aMessage);
		}
	}

	public Object invoke(Object target) throws NoSuchMethodException,
		InvocationTargetException
	{
		return PXObjectUtility.invokeTargetMethod( _methodName, _args, target);
	}
}