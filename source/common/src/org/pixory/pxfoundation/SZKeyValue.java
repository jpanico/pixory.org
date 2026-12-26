//
// // //
// ===========================================================================
//
//	Title: SZKeyValue.java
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.StringTokenizer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public abstract class SZKeyValue extends Object
{
	private static final Log LOG = LogFactory.getLog( SZKeyValue.class);

	//	===========================================================================
	//	Constant(s)
	//	---------------------------------------------------------------------------

	public static final String Separator = ".";
	private static final Class[] Classes = {
		CollectionKeyValue.class,
		MapKeyValue.class,
		ObjectKeyValue.class };

	//	===========================================================================
	//	Class variable(s)
	//	---------------------------------------------------------------------------

	private static SZKeyValue[] _handlers = null;

	//	===========================================================================
	//	Instance variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------

	protected SZKeyValue()
	{
		super();
	}

	//	===========================================================================
	//	Class initialization method(s)
	//	---------------------------------------------------------------------------

	static
	{
		Class[] someClasses = SZKeyValue.Classes;
		int count = someClasses.length;

		_handlers = new SZKeyValue[count];

		for (int index = 0; index < count; index++)
		{
			Class aClass = someClasses[index];

			try
			{
				SZKeyValue anHandler = (SZKeyValue) aClass.newInstance();

				_handlers[index] = anHandler;
			}
			catch (Exception anException)
			{
				throw new RuntimeException( "SZKeyValue.handlers: " + anException);
			}
		}
	}

	//	===========================================================================
	//	Class method(s)
	//	---------------------------------------------------------------------------

	private static SZKeyValue[] handlers()
	{
		return _handlers;
	}

	private static SZKeyValue objectKeyValue()
	{
		return _handlers[2];
	}

	public static Object valueForKey(Object anObject, String aKey)
	{
		if (anObject != null)
		{
			if (aKey != null)
			{
				Object aValue = null;
				Class aClass = SZRuntime.classForObject( anObject);
				SZKeyValue[] someHandlers = SZKeyValue.handlers();
				int count = someHandlers.length;

				for (int index = 0; index < count; index++)
				{
					SZKeyValue anHandler = someHandlers[index];

					if (anHandler.canHandleClass( aClass) == true)
					{
						aValue = anHandler.objectValueForKey( anObject, aKey);

						break;
					}
				}

				return aValue;
			}

			throw new IllegalArgumentException(
				"SZKeyValue.valueForKey: null key.");
		}

		throw new IllegalArgumentException(
			"SZKeyValue.valueForKey: null object.");
	}

	public static void takeValueForKey(
		Object anObject,
		Object aValue,
		String aKey)
	{
		if (anObject != null)
		{
			if (aKey != null)
			{
				Class aClass = SZRuntime.classForObject( anObject);
				SZKeyValue[] someHandlers = SZKeyValue.handlers();
				int count = someHandlers.length;

				for (int index = 0; index < count; index++)
				{
					SZKeyValue anHandler = someHandlers[index];

					if (anHandler.canHandleClass( aClass) == true)
					{
						anHandler.objectTakeValueForKey( anObject, aValue, aKey);

						break;
					}
				}

				return;
			}

			throw new IllegalArgumentException(
				"SZKeyValue.takeValueForKey: null key.");
		}

		throw new IllegalArgumentException(
			"SZKeyValue.takeValueForKey: null object.");
	}

	public static Object valueForKeyPath(Object anObject, String aKeyPath)
	{
		if (anObject != null)
		{
			if (aKeyPath != null)
			{
				StringTokenizer aTokenizer = new StringTokenizer(
					aKeyPath,
					SZKeyValue.Separator);

				while (aTokenizer.hasMoreTokens() == true)
				{
					String aKey = aTokenizer.nextToken();

					anObject = SZKeyValue.valueForKey( anObject, aKey);

					if (anObject == null)
					{
						break;
					}
				}

				return anObject;
			}

			throw new IllegalArgumentException(
				"SZKeyValue.valueForKeyPath: null key.");
		}

		throw new IllegalArgumentException(
			"SZKeyValue.valueForKeyPath: null object.");
	}

	public static void takeValueForKeyPath(
		Object anObject,
		Object aValue,
		String aKeyPath)
	{
		if (anObject != null)
		{
			if (aKeyPath != null)
			{
				StringTokenizer aTokenizer = new StringTokenizer(
					aKeyPath,
					SZKeyValue.Separator);
				String aKey = null;

				while (aTokenizer.hasMoreTokens() == true)
				{
					aKey = aTokenizer.nextToken();

					if (aTokenizer.hasMoreTokens() == false)
					{
						break;
					}

					anObject = SZKeyValue.valueForKey( anObject, aKey);

					if (anObject == null)
					{
						break;
					}
				}

				if (anObject != null)
				{
					SZKeyValue.takeValueForKey( anObject, aValue, aKey);
				}

				return;
			}

			throw new IllegalArgumentException(
				"SZKeyValue.takeValueForKeyPath: null key.");
		}

		throw new IllegalArgumentException(
			"SZKeyValue.takeValueForKeyPath: null object.");
	}

	public static Map valuesForKeys(Object anObject, Collection someKeys)
	{
		if (anObject != null)
		{
			if (someKeys != null)
			{
				Map aMap = new HashMap();

				for (Iterator anIterator = someKeys.iterator(); anIterator.hasNext();)
				{
					String aKey = anIterator.next().toString();
					Object aValue = SZKeyValue.valueForKey( anObject, aKey);

					if (aValue != null)
					{
						aMap.put( aKey, aValue);
					}
				}

				if (aMap.isEmpty() == true)
				{
					aMap = null;
				}

				return aMap;
			}

			throw new IllegalArgumentException(
				"SZKeyValue.valuesForKeys: null keys.");
		}

		throw new IllegalArgumentException(
			"SZKeyValue.valuesForKeys: null object.");
	}

	//	===========================================================================
	//	Instance method(s)
	//	---------------------------------------------------------------------------

	protected abstract Class objectType();

	protected boolean canHandleClass(Class aClass)
	{
		if (aClass != null)
		{
			Class aClassType = this.objectType();

			if (aClassType.isAssignableFrom( aClass) == true)
			{
				return true;
			}

			return false;
		}

		throw new IllegalArgumentException(
			"SZKeyValue.canHandleClass: null class.");
	}

	protected abstract Object objectValueForKey(Object anObject, String aKey);

	protected abstract void objectTakeValueForKey(
		Object anObject,
		Object aValue,
		String aKey);

	//	===========================================================================
	//	CollectionKeyValue method(s)
	//	---------------------------------------------------------------------------

	private static final class CollectionKeyValue extends SZKeyValue
	{
		private static final Log LOG = LogFactory.getLog( CollectionKeyValue.class);

		private static final Class ObjectType = Collection.class;

		protected CollectionKeyValue()
		{
			super();
		}

		protected Class objectType()
		{
			return CollectionKeyValue.ObjectType;
		}

		protected Object objectValueForKey(Object anObject, String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					try
					{
						Collection aCollection = new ArrayList();

						for (Iterator anIterator = ((Collection) anObject).iterator(); anIterator.hasNext();)
						{
							Object anotherObject = anIterator.next();
							Object aValue = SZKeyValue.valueForKey(
								anotherObject,
								aKey);

							if ((aValue instanceof Collection) == true)
							{
								aCollection.addAll( (Collection) aValue);
							}
							else if (aValue != null)
							{
								aCollection.add( aValue);
							}
						}

						if (aCollection.isEmpty() == true)
						{
							aCollection = null;
						}

						return aCollection;
					}
					catch (Exception anException)
					{
						//SZLog.debug( anException );
					}

					try
					{
						return SZKeyValue.objectKeyValue().objectValueForKey(
							anObject,
							aKey);
					}
					catch (Exception anException)
					{
						//SZLog.debug( anException );
					}

					return null;
				}

				throw new IllegalArgumentException(
					"CollectionKeyValue.objectValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"CollectionKeyValue.objectValueForKey: null object.");
		}

		protected void objectTakeValueForKey(
			Object anObject,
			Object aValue,
			String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					Collection aCollection = (Collection) anObject;

					for (Iterator anIterator = aCollection.iterator(); anIterator.hasNext();)
					{
						Object anotherObject = anIterator.next();

						SZKeyValue.takeValueForKey( anotherObject, aValue, aKey);
					}

					return;
				}

				throw new IllegalArgumentException(
					"CollectionKeyValue.objectTakeValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"CollectionKeyValue.objectTakeValueForKey: null object.");
		}

	}

	//	===========================================================================
	//	MapKeyValue method(s)
	//	---------------------------------------------------------------------------

	private static final class MapKeyValue extends SZKeyValue
	{
		private static final Log LOG = LogFactory.getLog( MapKeyValue.class);

		private static final Class ObjectType = Map.class;

		protected MapKeyValue()
		{
			super();
		}

		protected Class objectType()
		{
			return MapKeyValue.ObjectType;
		}

		protected Object objectValueForKey(Object anObject, String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					Object aValue = ((Map) anObject).get( aKey);

					return aValue;
				}

				throw new IllegalArgumentException(
					"MapKeyValue.objectValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"MapKeyValue.objectValueForKey: null object.");
		}

		protected void objectTakeValueForKey(
			Object anObject,
			Object aValue,
			String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					if (aValue != null)
					{
						((Map) anObject).put( aKey, aValue);
					}
					else
					{
						((Map) anObject).remove( aKey);
					}

					return;
				}

				throw new IllegalArgumentException(
					"MapKeyValue.objectTakeValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"MapKeyValue.objectTakeValueForKey: null object.");
		}

	}

	//	===========================================================================
	//	ObjectKeyValue method(s)
	//	---------------------------------------------------------------------------

	private static final class ObjectKeyValue extends SZKeyValue
	{
		private static final Log LOG = LogFactory.getLog( ObjectKeyValue.class);

		private static final Class ObjectType = Object.class;
		private static final String GetterPrefix = "get";
		private static final String SetterPrefix = "set";
		private static final int CacheSize = 1000;

		private final Map _cache = Collections.synchronizedMap( new PXCacheMap(
			ObjectKeyValue.CacheSize));

		protected ObjectKeyValue()
		{
			super();
		}

		private Map cache()
		{
			return _cache;
		}

		protected Class objectType()
		{
			return ObjectKeyValue.ObjectType;
		}

		private String methodNameForKeyWithPrefix(String aKey, String aPrefix)
		{
			if (aKey != null)
			{
				if (aPrefix != null)
				{
					StringBuffer aBuffer = new StringBuffer();
					char[] someChars = aKey.toCharArray();

					someChars[0] = Character.toUpperCase( someChars[0]);

					aBuffer.append( aPrefix);
					aBuffer.append( someChars);

					return aBuffer.toString();
				}

				throw new IllegalArgumentException(
					"ObjectKeyValue.methodNameForKeyWithPrefix: null prefix.");
			}

			throw new IllegalArgumentException(
				"ObjectKeyValue.methodNameForKeyWithPrefix: null key.");
		}

		private String identifierForClassWithKeyAndPrefix(
			Class aClass,
			String aKey,
			String aPrefix)
		{
			return aClass.getName() + "." + aPrefix + "." + aKey;
		}

		protected Object objectValueForKey(Object anObject, String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					Class aClass = SZRuntime.classForObject( anObject);
					String anIdentifier = this.identifierForClassWithKeyAndPrefix(
						aClass,
						aKey,
						ObjectKeyValue.GetterPrefix);
					Map aMap = this.cache();
					Method aMethod = (Method) aMap.get( anIdentifier);

					if (aMethod == null)
					{
						aMethod = SZRuntime.getterMethodWithNameInClass( aKey, aClass);

						if (aMethod == null)
						{
							String aName = this.methodNameForKeyWithPrefix(
								aKey,
								ObjectKeyValue.GetterPrefix);

							aMethod = SZRuntime.getterMethodWithNameInClass(
								aName,
								aClass);
						}

						if (aMethod != null)
						{
							aMap.put( anIdentifier, aMethod);
						}
					}

					if (aMethod != null)
					{
						Object aValue = null;

						try
						{
							aValue = SZPrivileged.methodValue( anObject, aMethod);
						}
						catch (InvocationTargetException anException)
						{

							String aMessage = "InvocationTargetException for key '"
								+ aKey + "' in class '"
								+ SZRuntime.classForObject( anObject).getName() + "'.";

							LOG.warn( aMessage);

							throw new RuntimeException( anException);
						}
						catch (Exception anException)
						{
							throw new RuntimeException( anException);
						}

						return aValue;
					}

					throw new RuntimeException(
						"SZKeyValue.ObjectKeyValue.objectValueForKey: no getter method found for key '"
							+ aKey + "' in class '"
							+ SZRuntime.classForObject( anObject).getName() + "'.");
				}

				throw new IllegalArgumentException(
					"SZKeyValue.ObjectKeyValue.objectValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"SZKeyValue.ObjectKeyValue.objectValueForKey: null object.");
		}

		protected void objectTakeValueForKey(
			Object anObject,
			Object aValue,
			String aKey)
		{
			if (anObject != null)
			{
				if (aKey != null)
				{
					Class aClass = SZRuntime.classForObject( anObject);
					String anIdentifier = this.identifierForClassWithKeyAndPrefix(
						aClass,
						aKey,
						ObjectKeyValue.SetterPrefix);
					Map aMap = this.cache();
					Method aMethod = (Method) aMap.get( anIdentifier);

					if (aMethod == null)
					{
						String aName = this.methodNameForKeyWithPrefix(
							aKey,
							ObjectKeyValue.SetterPrefix);

						aMethod = SZRuntime.setterMethodWithNameInClass(
							aName,
							aClass);

						if (aMethod == null)
						{
							aMethod = SZRuntime.setterMethodWithNameInClass(
								aKey,
								aClass);
						}

						if (aMethod != null)
						{
							aMap.put( anIdentifier, aMethod);
						}
					}

					if (aMethod != null)
					{
						try
						{
							SZPrivileged.setMethodValue( anObject, aMethod, aValue);
						}
						catch (java.lang.reflect.InvocationTargetException anException)
						{
							String aMessage = "InvocationTargetException for key '"
								+ aKey + "' in class '"
								+ SZRuntime.classForObject( anObject).getName() + "'.";

							LOG.warn( aMessage);

							throw new RuntimeException( anException);
						}
						catch (Exception anException)
						{
							throw new RuntimeException( anException);
						}

						return;
					}

					throw new RuntimeException(
						"SZKeyValue.ObjectKeyValue.objectTakeValueForKey: no setter method found for key '"
							+ aKey
							+ "' in class '"
							+ SZRuntime.classForObject( anObject).getName() + "'.");
				}

				throw new IllegalArgumentException(
					"SZKeyValue.ObjectKeyValue.objectTakeValueForKey: null key.");
			}

			throw new IllegalArgumentException(
				"SZKeyValue.ObjectKeyValue.objectTakeValueForKey: null object.");
		}

	}

	//	===========================================================================
	//	Comparator method(s)
	//	---------------------------------------------------------------------------

	public static final class Comparator extends Object implements
		java.util.Comparator
	{
		private static final Log LOG = LogFactory.getLog( Comparator.class);

		private String _key = null;
		private boolean _shouldReverse = false;

		private Comparator()
		{
			super();
		}

		public Comparator(String aKey, boolean shouldReverse)
		{
			this();

			this.setKey( aKey);
			this.setShouldReverse( shouldReverse);
		}

		public String key()
		{
			return _key;
		}

		private void setKey(String aValue)
		{
			_key = aValue;
		}

		public boolean shouldReverse()
		{
			return _shouldReverse;
		}

		private void setShouldReverse(boolean aValue)
		{
			_shouldReverse = aValue;
		}

		public int compare(Object anObject, Object anotherObject)
		{
			if (anObject != null)
			{
				if (anotherObject != null)
				{
					String aKey = this.key();
					Object aValue = SZKeyValue.valueForKeyPath( anObject, aKey);
					Object anotherValue = SZKeyValue.valueForKeyPath(
						anotherObject,
						aKey);

					if ((aValue != null) && (anotherValue != null))
					{
						if (((aValue instanceof Comparable) == false)
							|| ((anotherValue instanceof Comparable) == false))
						{
							aValue = aValue.toString();
							anotherValue = anotherValue.toString();
						}

						if ((aValue instanceof Comparable) == true)
						{
							int anOrdering = 0;

							if ((aValue instanceof String) == true)
							{
								anOrdering = ((String) aValue).compareToIgnoreCase( (String) anotherValue);
							}
							else
							{
								anOrdering = ((Comparable) aValue).compareTo( anotherValue);
							}

							if (this.shouldReverse() == true)
							{
								anOrdering = 0 - anOrdering;
							}

							return anOrdering;
						}

						throw new IllegalArgumentException(
							"SZKeyValue.Comparator.compare: value '" + aValue
								+ "' with key '" + aKey + "' in class '"
								+ SZRuntime.classForObject( anObject).getName()
								+ "' not instance of '" + Comparable.class.getName()
								+ "'.");
					}

					if ((aValue == null) && (anotherValue == null))
					{
						return 0;
					}

					return -1;
				}

				throw new IllegalArgumentException(
					"SZKeyValue.Comparator.compare: another null object.");
			}

			throw new IllegalArgumentException(
				"SZKeyValue.Comparator.compare: null object.");
		}
	}

}