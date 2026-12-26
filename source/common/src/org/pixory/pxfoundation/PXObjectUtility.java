// $Id: PXObjectUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXObjectUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXObjectUtility.class);

	private PXObjectUtility()
	{
	}

	/*
	 * returns class name without Package qualification; will do same thing for
	 * both instances or Class object
	 */
	public static String getUnqualifiedClassName(Object target)
	{
		String getUnqualifiedClassName = null;

		if (target != null)
		{
			String aFullyQualifiedName = getInstanceClassName( target);

			getUnqualifiedClassName = PXPathUtility.lastPathComponent(
				aFullyQualifiedName,
				".");
		}
		return getUnqualifiedClassName;
	}

	/**
	 * @param target
	 *           can be instance or Class object
	 */
	public static String getPackageName(Object target)
	{
		String getPackageName = null;

		if (target != null)
		{
			Class aClass = getInstanceClass( target);

			getPackageName = aClass.getPackage().getName();
		}
		return getPackageName;
	}

	public static Class getInstanceClass(Object target)
	{
		Class getInstanceClass = null;

		if (target != null)
		{
			if (target instanceof Class)
			{
				getInstanceClass = (Class) target;
			}
			else
			{
				getInstanceClass = target.getClass();
			}
		}
		return getInstanceClass;
	}

	public static String getInstanceClassName(Object target)
	{
		String getInstanceClassName = null;
		Class anInstanceClass = getInstanceClass( target);

		if (anInstanceClass != null)
		{
			getInstanceClassName = anInstanceClass.getName();
		}
		return getInstanceClassName;
	}

	/**
	 * returns the class name of the invoker-- can be called from static context
	 */
	public static String getInvokerClassName()
	{
		Exception anException = new Exception();

		anException.fillInStackTrace();

		StackTraceElement[] aStackTrace = anException.getStackTrace();
		return aStackTrace[1].getClassName();
	}

	/**
	 * returns the class of the invoker-- can be called from static context
	 */
	public static Class getInvokerClass()
	{
		Class getInvokerClass = null;
		Exception anException = new Exception();

		anException.fillInStackTrace();

		StackTraceElement[] aStackTrace = anException.getStackTrace();
		String aClassName = aStackTrace[1].getClassName();

		try
		{
			getInvokerClass = Class.forName( aClassName);
		}
		catch (Exception impossibleException)
		{
			// eat it, because this can't happen
		}

		return getInvokerClass;
	}

	/**
	 * this is subject to the same severe restrictions as getMethod()
	 * 
	 * This can fail if there is a security manager in place that will disallow
	 * setAccessible
	 */
	public static Object invokeTargetMethod(
		String methodName_,
		Object[] args_,
		Object target_) throws NoSuchMethodException, InvocationTargetException
	{
		Object invokeTargetMethod = null;

		if ((methodName_ != null) && (target_ != null))
		{
			Method method = getMethod( methodName_, args_, target_);

			if (method != null)
			{
				try
				{
					method.setAccessible( true);
					invokeTargetMethod = method.invoke( target_, args_);
				}
				catch (IllegalAccessException e)
				{
					LOG.error( null, e);
				}
			}
			else
			{
				String message = "method '" + methodName_
					+ "' not found on target: " + target_.toString();
				throw new NoSuchMethodException( message);
			}
		}
		else
		{
			String message = "PXObjectUtility.invokeTargetMethod does not accept null "
				+ " methodName or target";
			throw new IllegalArgumentException( message);
		}
		return invokeTargetMethod;
	}

	/**
	 * this is subject to the same gross limitations as getMethod()
	 */
	public static boolean respondsTo(
		String methodName,
		Object[] args,
		Object target)
	{
		boolean respondsTo = false;
		if ((methodName != null) && (target != null))
		{
			Method aMethod = getMethod( methodName, args, target);

			if (aMethod != null)
			{
				respondsTo = true;
			}
		}
		else
		{
			String aMessage = "PXObjectUtility.invokeTargetMethod does not accept null "
				+ " methodName or target";
			throw new IllegalArgumentException( aMessage);
		}
		return respondsTo;
	}

	/**
	 * this drills through any accessible issues; N.B. there are limitations here
	 * if the method is overloaded, you are not gauranteed to get the same one
	 * that the compiler would choose. You *shouldn't use* this with overloaded
	 * methods. Also, will not match methods with primitive parameters!!
	 */
	public static Method getMethod(
		String methodName_,
		Object[] args_,
		Object target_)
	{
		Method getMethod = null;

		if ((methodName_ != null) && (target_ != null))
		{
			Class targetClass = PXObjectUtility.getInstanceClass( target_);

			try
			{
				Method[] targetMethods = targetClass.getDeclaredMethods();

				if ((targetMethods != null) && (targetMethods.length > 0))
				{
					Class[] argTypes = getArgumentTypesForArguments( args_);

					for (int i = 0; i < targetMethods.length; i++)
					{
						Method targetMethod = targetMethods[i];
						Class[] parameterTypes = targetMethod.getParameterTypes();

						if (methodName_.equals( targetMethod.getName())
							&& (argTypes.length == parameterTypes.length))
						{
							boolean isSimilar = true;
							for (int j = 0; j < parameterTypes.length; j++)
							{
								Class argType = argTypes[j];
								Class paramType = parameterTypes[j];
								//N.B. null argType automagically matches
								if ((argType != null)
									&& (!paramType.isAssignableFrom( argType)))
								{
									isSimilar = false;
									break;
								}
							}

							if (isSimilar)
							{
								getMethod = targetMethod;
								break;
							}
						}
					}
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}

			if (getMethod == null)
			{
				targetClass = targetClass.getSuperclass();

				if (targetClass != null)
				{
					getMethod = getMethod( methodName_, args_, targetClass);
				}
			}

		}
		return getMethod;
	}

	/**
	 * in order to be consistent with Method.getParameterTypes we return zero
	 * length array if there are no args
	 */
	private static Class[] getArgumentTypesForArguments(Object[] arguments_)
	{
		Class[] getArgumentTypes = new Class[0];

		if (arguments_ != null)
		{
			getArgumentTypes = new Class[arguments_.length];

			for (int i = 0; i < arguments_.length; i++)
			{
				Object argument = arguments_[i];

				if (argument != null)
				{
					getArgumentTypes[i] = argument.getClass();
					// getArgumentTypes[i] =
					// PXObjectUtility.getInstanceClass(argument);
				}
				else
				{
					getArgumentTypes[i] = null;
				}
			}
		}
		return getArgumentTypes;
	}

	/**
	 * convenience that can retrieve private field values; works only for
	 * declared fields
	 */
	public static Object getFieldValue(Object target, String fieldName)
		throws NoSuchFieldException
	{
		Object getFieldValue = null;

		if ((target != null) && (fieldName != null))
		{
			Class aTargetClass = target.getClass();
			Field aTargetField = null;

			while (aTargetClass != null)
			{
				try
				{
					aTargetField = aTargetClass.getDeclaredField( fieldName);
					break;
				}
				catch (NoSuchFieldException exception)
				{
				}

				aTargetClass = aTargetClass.getSuperclass();
			}

			if (aTargetField != null)
			{
				aTargetField.setAccessible( true);

				try
				{
					getFieldValue = aTargetField.get( target);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
			else
			{
				throw new NoSuchFieldException( fieldName);
			}
		}
		return getFieldValue;
	}

	public static void setFieldValue(
		Object target,
		String fieldName,
		Object value) throws NoSuchFieldException
	{
		Object getFieldValue = null;

		if ((target != null) && (fieldName != null))
		{
			Class aTargetClass = target.getClass();
			Field aTargetField = null;

			while (aTargetClass != null)
			{
				try
				{
					aTargetField = aTargetClass.getDeclaredField( fieldName);
					break;
				}
				catch (NoSuchFieldException exception)
				{
				}

				aTargetClass = aTargetClass.getSuperclass();
			}

			if (aTargetField != null)
			{
				aTargetField.setAccessible( true);

				try
				{
					aTargetField.set( target, value);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
			else
			{
				throw new NoSuchFieldException( fieldName);
			}
		}
	}

}