//
// // //
// ===========================================================================
//
//	Title: SZPrivileged.java
//	Description: [Description]
//	Author: Raphael Szwarc <zoe_info@mac.com>
//	Creation Date: Tue Feb 19 2002
//	Legal: Copyright (C) 2001 Raphael Szwarc. All Rights Reserved.
//
//	This file contains Original Code and/or Modifications of Original Code
//	as defined in and that are subject to the Rapha‘l Szwarc Public Source
//	License Version 1.0 (the 'License'). You may not use this file except in
//	compliance with the License.
//
//	Please obtain a copy of the License at <zoe_info@mac.com> and read it
//	before using this file.
//	
//	The Original Code and all software distributed under the License are
//	distributed on an 'AS IS' basis, WITHOUT WARRANTY OF ANY KIND, EITHER
//	EXPRESS OR IMPLIED, AND Rapha‘l Szwarc HEREBY DISCLAIMS ALL SUCH WARRANTIES,
//	INCLUDING WITHOUT LIMITATION, ANY WARRANTIES OF MERCHANTABILITY, FITNESS
//	FOR A PARTICULAR PURPOSE, QUIET ENJOYMENT OR NON-INFRINGEMENT.
//	
//	Please see the License for the specific language governing rights and
//	limitations under the License.
//
//	---------------------------------------------------------------------------
//

package org.pixory.pxfoundation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.PrivilegedActionException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public final class SZPrivileged extends Object
{
	private static final Log LOG = LogFactory.getLog( SZPrivileged.class);

	//	===========================================================================
	//	Constant(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Class variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Instance variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------

	private SZPrivileged()
	{
		super();
	}

	//	===========================================================================
	//	Class method(s)
	//	---------------------------------------------------------------------------

	public static Object fieldValue(Object anObject, Field aField)
		throws IllegalArgumentException, IllegalAccessException
	{
		if (anObject != null)
		{
			if (aField != null)
			{
				aField.setAccessible( true);

				return aField.get( anObject);

				//return AccessController.doPrivileged( new FieldValue( anObject,
				// aField ) );

			}

			throw new IllegalArgumentException(
				"SZPrivileged.fieldValue: null field.");
		}

		throw new IllegalArgumentException(
			"SZPrivileged.fieldValue: null object.");
	}

	public static void setFieldValue(Object anObject, Field aField, Object aValue)
		throws IllegalArgumentException, IllegalAccessException
	{
		if (anObject != null)
		{
			if (aField != null)
			{
				aField.setAccessible( true);

				aField.set( anObject, aValue);

				//AccessController.doPrivileged( new SetFieldValue( anObject,
				// aField, aValue ) );

				return;
			}

			throw new IllegalArgumentException(
				"SZPrivileged.setFieldValue: null field.");
		}

		throw new IllegalArgumentException(
			"SZPrivileged.setFieldValue: null object.");
	}

	public static Object methodValue(Object anObject, Method aMethod)
		throws IllegalAccessException, IllegalArgumentException,
		InvocationTargetException
	{
		if (anObject != null)
		{
			if (aMethod != null)
			{
				aMethod.setAccessible( true);

				return aMethod.invoke( anObject, new Object[] {});

				//return AccessController.doPrivileged( new MethodValue( anObject,
				// aMethod ) );
			}

			throw new IllegalArgumentException(
				"SZPrivileged.methodValue: null method.");
		}

		throw new IllegalArgumentException(
			"SZPrivileged.methodValue: null object.");
	}

	public static void setMethodValue(
		Object anObject,
		Method aMethod,
		Object aValue) throws IllegalAccessException, IllegalArgumentException,
		InvocationTargetException
	{
		if (anObject != null)
		{
			if (aMethod != null)
			{
				aMethod.setAccessible( true);

				aMethod.invoke( anObject, new Object[] { aValue });

				//AccessController.doPrivileged( new SetMethodValue( anObject,
				// aMethod, aValue ) );

				return;
			}

			throw new IllegalArgumentException(
				"SZPrivileged.setMethodValue: null method.");
		}

		throw new IllegalArgumentException(
			"SZPrivileged.setMethodValue: null object.");
	}

	public static Object newInstanceOfClass(final Class aClass)
		throws InstantiationException, IllegalAccessException,
		NoSuchMethodException, InvocationTargetException,
		PrivilegedActionException
	{
		if (aClass != null)
		{
			Constructor aConstructor = aClass.getConstructor( new Class[] {});
			aConstructor.setAccessible( true);
			Object anInstance = aConstructor.newInstance( new Object[] {});

			return anInstance;
		}

		throw new IllegalArgumentException(
			"SZPrivileged.newInstanceOfClass: null class.");
	}

	//	===========================================================================
	//	Instance method(s)
	//	---------------------------------------------------------------------------

}