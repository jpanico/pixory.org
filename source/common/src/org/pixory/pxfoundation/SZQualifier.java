//
// // //
// ===========================================================================
//
//	Title: SZQualifier.java
//	Description: [Description]
//	Author: Raphael Szwarc <zoe_info@mac.com>
//	Creation Date: Sun Feb 17 2002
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

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public abstract class SZQualifier extends Object implements Externalizable
{
	private static final Log LOG = LogFactory.getLog( SZQualifier.class);

	//	===========================================================================
	//	Constant(s)
	//	---------------------------------------------------------------------------

	public static final String CaseInsensitiveLike = "caseInsensitiveLike";
	public static final String Contains = "contains";
	public static final String Equal = "equal";
	public static final String GreaterThan = "greaterThan";
	public static final String GreaterThanOrEqualTo = "greaterThanOrEqualTo";
	public static final String LessThan = "lessThan";
	public static final String LessThanOrEqualTo = "lessThanOrEqualTo";
	public static final String Like = "like";
	public static final String NotEqual = "notEqual";

	public static final String[] Operators = {
		SZQualifier.CaseInsensitiveLike,
		SZQualifier.Contains,
		SZQualifier.Equal,
		SZQualifier.GreaterThan,
		SZQualifier.GreaterThanOrEqualTo,
		SZQualifier.LessThan,
		SZQualifier.LessThanOrEqualTo,
		SZQualifier.Like,
		SZQualifier.NotEqual };

	private static final long serialVersionUID = 2707360119479031416L;

	//	===========================================================================
	//	Class variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Instance variable(s)
	//	---------------------------------------------------------------------------

	//	===========================================================================
	//	Constructor method(s)
	//	---------------------------------------------------------------------------

	public SZQualifier()
	{
		super();
	}

	//	===========================================================================
	//	Class method(s)
	//	---------------------------------------------------------------------------

	public static Collection filteredCollectionWithQualifier(
		Collection aCollection,
		SZQualifier aQualifier)
	{
		if (aCollection != null)
		{
			if (aQualifier != null)
			{
				Collection anotherCollection = new ArrayList();

				for (Iterator anIterator = aCollection.iterator(); anIterator.hasNext();)
				{
					Object anObject = anIterator.next();

					if (aQualifier.evaluateObject( anObject) == true)
					{
						anotherCollection.add( anObject);
					}
				}

				if (anotherCollection.isEmpty() == true)
				{
					anotherCollection = null;
				}

				return anotherCollection;
			}

			throw new IllegalArgumentException(
				"SZQualifier.filteredCollectionWithQualifier: null qualifier");
		}

		throw new IllegalArgumentException(
			"SZQualifier.filteredCollectionWithQualifier: null collection");
	}

	//	===========================================================================
	//	Instance method(s)
	//	---------------------------------------------------------------------------

	public abstract boolean evaluateObject(Object anObject);

	//	===========================================================================
	//	Externalizable method(s)
	//	---------------------------------------------------------------------------

	public void writeExternal(ObjectOutput anOutputStream) throws IOException
	{
	}

	public void readExternal(ObjectInput anInputStream) throws IOException,
		ClassNotFoundException
	{
	}

	//	===========================================================================
	//	And method(s)
	//	---------------------------------------------------------------------------

	public static final class And extends SZQualifier
	{
		private static final Log LOG = LogFactory.getLog( And.class);

		private static final long serialVersionUID = -669155935708044973L;

		private Collection _qualifiers = null;

		public And()
		{
			super();
		}

		public And(Collection someQualifiers)
		{
			this();

			this.setQualifiers( someQualifiers);
		}

		public And(SZQualifier[] someQualifiers)
		{
			this( Arrays.asList( someQualifiers));
		}

		public Collection qualifiers()
		{
			return _qualifiers;
		}

		private void setQualifiers(Collection aValue)
		{
			if (aValue != null)
			{
				_qualifiers = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.And.setQualifiers: null value.");
		}

		public boolean evaluateObject(Object anObject)
		{
			Collection someQualifiers = this.qualifiers();

			if (someQualifiers != null)
			{
				for (Iterator anIterator = someQualifiers.iterator(); anIterator.hasNext();)
				{
					SZQualifier aQualifier = (SZQualifier) anIterator.next();

					if (aQualifier.evaluateObject( anObject) == false)
					{
						return false;
					}
				}

				return true;
			}

			throw new IllegalStateException( "And: null qualifiers.");
		}

		public String toString()
		{
			return "( "
				+ PXStringUtility.stringByJoiningTokens( this.qualifiers(), " and ")
				+ " )";
		}

		public int hashCode()
		{
			return this.toString().hashCode();
		}

		public boolean equals(Object anObject)
		{
			if (this == anObject)
			{
				return true;
			}

			if (((anObject instanceof And) == true)
				&& (this.qualifiers().equals( ((And) anObject).qualifiers())))
			{
				return true;
			}

			return false;
		}

		public void writeExternal(ObjectOutput anOutputStream) throws IOException
		{
			anOutputStream.writeObject( this.qualifiers());
		}

		public void readExternal(ObjectInput anInputStream) throws IOException,
			ClassNotFoundException
		{
			this.setQualifiers( (Collection) anInputStream.readObject());
		}
	}

	//	===========================================================================
	//	Or method(s)
	//	---------------------------------------------------------------------------

	public static final class Or extends SZQualifier
	{
		private static final Log LOG = LogFactory.getLog( Or.class);

		private static final long serialVersionUID = 6809944366270832029L;

		private Collection _qualifiers = null;

		public Or()
		{
			super();
		}

		public Or(Collection someQualifiers)
		{
			this();

			this.setQualifiers( someQualifiers);
		}

		public Or(SZQualifier[] someQualifiers)
		{
			this( Arrays.asList( someQualifiers));
		}

		public Collection qualifiers()
		{
			return _qualifiers;
		}

		private void setQualifiers(Collection aValue)
		{
			if (aValue != null)
			{
				_qualifiers = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.Or.setQualifiers: null value.");
		}

		public boolean evaluateObject(Object anObject)
		{
			Collection someQualifiers = this.qualifiers();

			if (someQualifiers != null)
			{
				for (Iterator anIterator = someQualifiers.iterator(); anIterator.hasNext();)
				{
					SZQualifier aQualifier = (SZQualifier) anIterator.next();

					if (aQualifier.evaluateObject( anObject) == true)
					{
						return true;
					}
				}

				return false;
			}

			throw new IllegalStateException( "Or: null qualifiers.");
		}

		public String toString()
		{
			return "( "
				+ PXStringUtility.stringByJoiningTokens( this.qualifiers(), " or ")
				+ " )";
		}

		public int hashCode()
		{
			return this.toString().hashCode();
		}

		public boolean equals(Object anObject)
		{
			if (this == anObject)
			{
				return true;
			}

			if (((anObject instanceof Or) == true)
				&& (this.qualifiers().equals( ((Or) anObject).qualifiers())))
			{
				return true;
			}

			return false;
		}

		public void writeExternal(ObjectOutput anOutputStream) throws IOException
		{
			anOutputStream.writeObject( this.qualifiers());
		}

		public void readExternal(ObjectInput anInputStream) throws IOException,
			ClassNotFoundException
		{
			this.setQualifiers( (Collection) anInputStream.readObject());
		}
	}

	//	===========================================================================
	//	KeyComparison method(s)
	//	---------------------------------------------------------------------------

	public static final class KeyComparison extends SZQualifier
	{
		private static final Log LOG = LogFactory.getLog( KeyComparison.class);

		private static final long serialVersionUID = 4678544554442909709L;

		private String _leftKey = null;
		private String _operator = null;
		private String _rightKey = null;

		public KeyComparison()
		{
			super();
		}

		public KeyComparison(String aLeftKey, String anOperator, String aRightKey)
		{
			this();

			this.setLeftKey( aLeftKey);
			this.setOperator( anOperator);
			this.setRightKey( aRightKey);
		}

		public String leftKey()
		{
			return _leftKey;
		}

		private void setLeftKey(String aValue)
		{
			if (aValue != null)
			{
				_leftKey = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.KeyComparison.setLeftKey: null value.");
		}

		public String operator()
		{
			return _operator;
		}

		private void setOperator(String aValue)
		{
			if (aValue != null)
			{
				_operator = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.KeyComparison.setOperator: null value.");
		}

		public String rightKey()
		{
			return _rightKey;
		}

		private void setRightKey(String aValue)
		{
			if (aValue != null)
			{
				_rightKey = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.KeyComparison.setRightKey: null value.");
		}

		public boolean evaluateObject(Object anObject)
		{
			String aLeftKey = this.leftKey();

			if (aLeftKey != null)
			{
				String aRightKey = this.leftKey();

				if (aRightKey != null)
				{
					String anOperator = this.operator();

					if (anOperator != null)
					{
						Object aLeftValue = null;
						Object aRightValue = null;

						if (anObject != null)
						{
							aLeftValue = SZKeyValue.valueForKeyPath(
								anObject,
								aLeftKey);
							aRightValue = SZKeyValue.valueForKeyPath(
								anObject,
								aRightKey);
						}

						return SZQualifier.Comparator.compareValues(
							aLeftValue,
							aRightValue,
							anOperator);
					}

					throw new IllegalStateException( "KeyComparison: null operator.");
				}

				throw new IllegalStateException( "KeyComparison: null right key.");
			}

			throw new IllegalStateException( "KeyComparison: null left key.");
		}

		public String toString()
		{
			return "( " + this.leftKey() + " " + this.operator() + " "
				+ this.rightKey() + " )";
		}

		public int hashCode()
		{
			return this.toString().hashCode();
		}

		public boolean equals(Object anObject)
		{
			if (this == anObject)
			{
				return true;
			}

			if ((anObject instanceof KeyComparison) == true)
			{
				KeyComparison anotherQualifier = (KeyComparison) anObject;

				if ((this.leftKey().equals( anotherQualifier.leftKey()) == true)
					&& (this.operator().equals( anotherQualifier.operator()) == true)
					&& (this.rightKey().equals( anotherQualifier.rightKey()) == true))
				{
					return true;
				}
			}

			return false;
		}

		public void writeExternal(ObjectOutput anOutputStream) throws IOException
		{
			anOutputStream.writeObject( this.leftKey());
			anOutputStream.writeObject( this.operator());
			anOutputStream.writeObject( this.rightKey());
		}

		public void readExternal(ObjectInput anInputStream) throws IOException,
			ClassNotFoundException
		{
			this.setLeftKey( (String) anInputStream.readObject());
			this.setOperator( (String) anInputStream.readObject());
			this.setRightKey( (String) anInputStream.readObject());
		}
	}

	//	===========================================================================
	//	KeyValue method(s)
	//	---------------------------------------------------------------------------

	public static final class KeyValue extends SZQualifier
	{
		private static final Log LOG = LogFactory.getLog( KeyValue.class);

		private static final long serialVersionUID = 1640461535804574391L;

		private String _key = null;
		private String _operator = null;
		private Object _value = null;

		public KeyValue()
		{
			super();
		}

		public KeyValue(String aKey, String anOperator, Object aValue)
		{
			this();

			this.setKey( aKey);
			this.setOperator( anOperator);
			this.setValue( aValue);
		}

		public String key()
		{
			return _key;
		}

		private void setKey(String aValue)
		{
			if (aValue != null)
			{
				_key = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.KeyValue.setKey: null value.");
		}

		public String operator()
		{
			return _operator;
		}

		private void setOperator(String aValue)
		{
			if (aValue != null)
			{
				_operator = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.KeyValue.setOperator: null value.");
		}

		public Object value()
		{
			return _value;
		}

		private void setValue(Object aValue)
		{
			_value = aValue;
		}

		public boolean evaluateObject(Object anObject)
		{
			String aKey = this.key();

			if (aKey != null)
			{
				String anOperator = this.operator();

				if (anOperator != null)
				{
					Object aValue = null;
					Object aQualifierValue = this.value();

					if (anObject != null)
					{
						aValue = SZKeyValue.valueForKeyPath( anObject, aKey);
					}

					return SZQualifier.Comparator.compareValues(
						aValue,
						aQualifierValue,
						anOperator);
				}

				throw new IllegalStateException( "KeyValue: null operator.");
			}

			throw new IllegalStateException( "KeyValue: null key.");
		}

		public String toString()
		{
			return "( " + this.key() + " " + this.operator() + " '" + this.value()
				+ "' )";
		}

		public int hashCode()
		{
			return this.toString().hashCode();
		}

		public boolean equals(Object anObject)
		{
			if (this == anObject)
			{
				return true;
			}

			if ((anObject instanceof KeyValue) == true)
			{
				KeyValue anotherQualifier = (KeyValue) anObject;

				if ((this.key().equals( anotherQualifier.key()) == true)
					&& (this.operator().equals( anotherQualifier.operator()) == true)
					&& (this.value().equals( anotherQualifier.value()) == true))
				{
					return true;
				}
			}

			return false;
		}

		public void writeExternal(ObjectOutput anOutputStream) throws IOException
		{
			anOutputStream.writeObject( this.key());
			anOutputStream.writeObject( this.operator());
			anOutputStream.writeObject( this.value());
		}

		public void readExternal(ObjectInput anInputStream) throws IOException,
			ClassNotFoundException
		{
			this.setKey( (String) anInputStream.readObject());
			this.setOperator( (String) anInputStream.readObject());
			this.setValue( anInputStream.readObject());
		}
	}

	//	===========================================================================
	//	Not method(s)
	//	---------------------------------------------------------------------------

	public static final class Not extends SZQualifier
	{
		private static final Log LOG = LogFactory.getLog( Not.class);

		private static final long serialVersionUID = -5955662868516741358L;

		private SZQualifier _qualifier = null;

		public Not()
		{
			super();
		}

		public Not(SZQualifier aQualifier)
		{
			this();

			this.setQualifier( aQualifier);
		}

		public SZQualifier qualifier()
		{
			return _qualifier;
		}

		private void setQualifier(SZQualifier aValue)
		{
			if (aValue != null)
			{
				_qualifier = aValue;

				return;
			}

			throw new IllegalArgumentException(
				"SZQualifier.Not.setQualifier: null value.");
		}

		public boolean evaluateObject(Object anObject)
		{
			SZQualifier aQualifier = this.qualifier();

			if (aQualifier != null)
			{
				if (aQualifier.evaluateObject( anObject) == false)
				{
					return true;
				}

				return false;
			}

			throw new IllegalStateException( "Not: null qualifier.");
		}

		public String toString()
		{
			return "( not " + this.qualifier().toString() + " )";
		}

		public int hashCode()
		{
			return this.toString().hashCode();
		}

		public boolean equals(Object anObject)
		{
			if (this == anObject)
			{
				return true;
			}

			if (((anObject instanceof Not) == true)
				&& (this.qualifier().equals( ((Not) anObject).qualifier())))
			{
				return true;
			}

			return false;
		}

		public void writeExternal(ObjectOutput anOutputStream) throws IOException
		{
			anOutputStream.writeObject( this.qualifier());
		}

		public void readExternal(ObjectInput anInputStream) throws IOException,
			ClassNotFoundException
		{
			this.setQualifier( (SZQualifier) anInputStream.readObject());
		}
	}

	//	===========================================================================
	//	Comparator method(s)
	//	---------------------------------------------------------------------------

	public static final class Comparator extends Object
	{
		private static final Log LOG = LogFactory.getLog( Comparator.class);

		private static final Map _methods = new HashMap(); // Operator -> Method

		static
		{
			Map aMap = Comparator.methods();
			Class[] someArguments = { Object.class, Object.class };
			int count = SZQualifier.Operators.length;

			for (int index = 0; index < count; index++)
			{
				String anOperator = SZQualifier.Operators[index];

				try
				{
					Method aMethod = Comparator.class.getDeclaredMethod(
						anOperator,
						someArguments);

					aMap.put( anOperator, aMethod);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
		}

		private Comparator()
		{
			super();
		}

		private static Map methods()
		{
			return _methods;
		}

		public static boolean compareValues(
			Object aValue,
			Object anotherValue,
			String anOperator)
		{
			if (anOperator != null)
			{
				Map aMap = Comparator.methods();
				Method aMethod = (Method) aMap.get( anOperator);

				if (aMethod != null)
				{
					Boolean aBoolean = Boolean.FALSE;

					try
					{
						aBoolean = (Boolean) aMethod.invoke(
							Comparator.class,
							new Object[] { aValue, anotherValue });
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}

					return aBoolean.booleanValue();
				}

				throw new UnsupportedOperationException(
					"SZQualifier.Comparator.compareValues: unsupported operator '"
						+ anOperator + "'.");
			}

			throw new IllegalArgumentException(
				"SZQualifier.Comparator.compareValues: null operator.");
		}

		private static int compareTo(Object anObject, Object anotherObject)
		{
			if (anObject != null)
			{
				if ((anObject instanceof Comparable) == false)
				{
					anObject = anObject.toString();

					if (anotherObject != null)
					{
						anotherObject = anotherObject.toString();
					}
				}

				return ((Comparable) anObject).compareTo( anotherObject);
			}

			return 1;
		}

		public static boolean caseInsensitiveLike(
			Object anObject,
			Object anotherObject)
		{
			if (anObject != null)
			{
				anObject = anObject.toString().toLowerCase();
			}

			if (anotherObject != null)
			{
				anotherObject = anotherObject.toString().toLowerCase();
			}

			return Comparator.like( anObject, anotherObject);
		}

		public static boolean contains(Object anObject, Object anotherObject)
		{
			if (anObject != null)
			{
				if ((anObject instanceof Collection) == true)
				{
					return ((Collection) anObject).contains( anotherObject);
				}

				if ((anObject instanceof Map) == true)
				{
					return ((Map) anObject).containsKey( anotherObject);
				}
			}

			return false;
		}

		public static boolean equal(Object anObject, Object anotherObject)
		{
			if ((anObject == null) && (anotherObject == null))
			{
				return true;
			}

			if (anObject != null)
			{
				return anObject.equals( anotherObject);
			}

			return false;
		}

		public static boolean greaterThan(Object anObject, Object anotherObject)
		{
			if (Comparator.compareTo( anObject, anotherObject) > 0)
			{
				return true;
			}

			return false;
		}

		public static boolean greaterThanOrEqualTo(
			Object anObject,
			Object anotherObject)
		{
			if (Comparator.compareTo( anObject, anotherObject) >= 0)
			{
				return true;
			}

			return false;
		}

		public static boolean lessThan(Object anObject, Object anotherObject)
		{
			if (Comparator.compareTo( anObject, anotherObject) < 0)
			{
				return true;
			}

			return false;
		}

		public static boolean lessThanOrEqualTo(
			Object anObject,
			Object anotherObject)
		{
			if (Comparator.compareTo( anObject, anotherObject) <= 0)
			{
				return true;
			}

			return false;
		}

		/**
		 * not really sure how this works
		 */
		public static boolean like(Object anObject, Object anotherObject)
		{
			if ((anObject != null) && (anotherObject != null))
			{
				String anExpression = anObject.toString();
				String aPattern = anotherObject.toString();

				// jp aPattern here is a regex
				return Pattern.matches( aPattern, anExpression);
			}

			return false;
		}

		public static boolean notEqual(Object anObject, Object anotherObject)
		{
			if (Comparator.equal( anObject, anotherObject) == false)
			{
				return true;
			}

			return false;
		}

	}

}