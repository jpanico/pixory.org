//
// // //
// ===========================================================================
//
//	Title: SZRuntime.java
//	Description: [Description]
//	Author: Raphael Szwarc <zoe_info@mac.com>
//	Creation Date: Sat Oct 13 2001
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public final class SZRuntime extends Object
{
	private static final Log LOG = LogFactory.getLog( SZRuntime.class);

	//	===========================================================================
	//	Constant(s)
	//	---------------------------------------------------------------------------

	public static final char ClassNameSeparator = '.';

	//	===========================================================================
	//	Class variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Instance variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------

	private SZRuntime()
	{
		super();
	}

	//	===========================================================================
	//	Class method(s)
	//	---------------------------------------------------------------------------

	public static Class classForObject(Object anObject)
	{
		if (anObject != null)
		{
			Class aClass = anObject.getClass();

			if ((anObject instanceof Class) == true)
			{
				aClass = (Class) anObject;
			}

			return aClass;
		}

		throw new IllegalArgumentException(
			"SZRuntime.classForObject: null object.");
	}

	public static String unqualifiedClassName(String aClassName)
	{
		if (aClassName != null)
		{
			int anIndex = aClassName.lastIndexOf( SZRuntime.ClassNameSeparator);

			if (anIndex > 0)
			{
				aClassName = aClassName.substring( anIndex + 1, aClassName.length());
			}

			return aClassName;
		}

		throw new IllegalArgumentException(
			"SZRuntime.unqualifiedClassName: null name.");
	}

	public static String unqualifiedClassNameForObject(Object anObject)
	{
		if (anObject != null)
		{
			Class aClass = SZRuntime.classForObject( anObject);
			String aClassName = aClass.getName();

			return SZRuntime.unqualifiedClassName( aClassName);
		}

		throw new IllegalArgumentException(
			"SZRuntime.unqualifiedClassNameForObject: null object.");
	}

	public static Field fieldWithNameInClass(String aName, Class aClass)
	{
		if (aName != null)
		{
			if (aClass != null)
			{
				Field aField = null;

				try
				{
					aField = aClass.getDeclaredField( aName);
				}
				catch (Exception anException)
				{
					LOG.debug( anException);
				}

				if (aField == null)
				{
					aClass = aClass.getSuperclass();

					if (aClass != null)
					{
						aField = SZRuntime.fieldWithNameInClass( aName, aClass);
					}
				}

				return aField;
			}

			throw new IllegalArgumentException(
				"SZRuntime.fieldWithNameInClass: null class.");
		}

		throw new IllegalArgumentException(
			"SZRuntime.fieldWithNameInClass: null name.");
	}

	public static Method getterMethodWithNameInClass(String aName, Class aClass)
	{
		if (aName != null)
		{
			if (aClass != null)
			{
				Method aMethod = null;

				try
				{
					aMethod = aClass.getDeclaredMethod( aName, new Class[] {});

					if (aMethod.getReturnType().equals( Void.TYPE) == true)
					{
						aMethod = null;
					}
				}
				catch (Exception anException)
				{
					//LOG.debug(
					// anException);
				}

				if (aMethod == null)
				{
					aClass = aClass.getSuperclass();

					if (aClass != null)
					{
						aMethod = SZRuntime.getterMethodWithNameInClass(
							aName,
							aClass);
					}
				}

				return aMethod;
			}

			throw new IllegalArgumentException(
				"SZRuntime.getterMethodWithNameInClass: null class.");
		}

		throw new IllegalArgumentException(
			"SZRuntime.getterMethodWithNameInClass: null name.");
	}

	public static Method setterMethodWithNameInClass(String aName, Class aClass)
	{
		if (aName != null)
		{
			if (aClass != null)
			{
				Method aMethod = null;

				try
				{
					Method[] someMethods = aClass.getDeclaredMethods();

					if ((someMethods != null) && (someMethods.length > 0))
					{
						int count = someMethods.length;

						for (int index = 0; index < count; index++)
						{
							Method anotherMethod = someMethods[index];

							if ((anotherMethod.getName().equals( aName) == true)
								&& (anotherMethod.getParameterTypes().length == 1)
								&& (anotherMethod.getReturnType().equals( Void.TYPE) == true))
							{
								aMethod = anotherMethod;

								break;
							}
						}
					}
				}
				catch (Exception anException)
				{
					LOG.debug( anException);
				}

				if (aMethod == null)
				{
					aClass = aClass.getSuperclass();

					if (aClass != null)
					{
						aMethod = SZRuntime.setterMethodWithNameInClass(
							aName,
							aClass);
					}
				}

				return aMethod;
			}

			throw new IllegalArgumentException(
				"SZRuntime.setterMethodWithNameInClass: null class.");
		}

		throw new IllegalArgumentException(
			"SZRuntime.setterMethodWithNameInClass: null name.");
	}

}