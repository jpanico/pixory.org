// $Id: PXObjectUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXObjectUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXObjectUtilityTestCase.class);

	private static String _privateMember;

	private String _privateString;
	private boolean _privateBoolean = false;

	private String _inaccessible;
	// has no accompanying accessor methods
	private String _privateField;

	public PXObjectUtilityTestCase(String name)
	{
		super( name);
	}

	public static void setStaticMember(String value)
	{
		_privateMember = value;
	}

	public void setPrivateString(String privateString)
	{
		_privateString = privateString;
	}

	public String getPrivateString()
	{
		return _privateString;
	}

	public boolean getPrivateBoolean()
	{
		return _privateBoolean;
	}

	private void setInaccessible(String inaccessible)
	{
		_inaccessible = inaccessible;
	}

	private String getInaccessible()
	{
		return _inaccessible;
	}

	private void setClass(Class class_)
	{

	}

	public void testGetInstanceClassname()
	{
		String anObject = "hello";
		String aClassName = "java.lang.String";
		Class aClass = anObject.getClass();
		String anInstanceClassName = PXObjectUtility.getInstanceClassName( anObject);

		assertEquals( aClassName, anInstanceClassName);
		anInstanceClassName = PXObjectUtility.getInstanceClassName( aClass);
		assertEquals( aClassName, anInstanceClassName);
		assertEquals(
			PXObjectUtility.getInstanceClass( anObject).getName(),
			PXObjectUtility.getInstanceClassName( anObject));
		anInstanceClassName = PXObjectUtility.getInstanceClassName( null);
		assertNull( anInstanceClassName);

	}

	public void testGetFieldValue()
	{
		PXObjectUtilityTestCase aTargetObject = new PXObjectUtilityTestCase( null);
		String aString = "hello";

		aTargetObject.setPrivateString( aString);

		String aTestValue = null;

		try
		{
			aTestValue = (String) PXObjectUtility.getFieldValue(
				aTargetObject,
				"_privateString");
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		assertEquals( aString, aTestValue);
	}

	public void testSetFieldValue() throws NoSuchFieldException
	{
		PXObjectUtilityTestCase aTargetObject = new PXObjectUtilityTestCase( null);
		String aString = "hello";

		try
		{
			PXObjectUtility.setFieldValue(
				aTargetObject,
				"_privateString",
				aString);
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		String aTestValue = aTargetObject.getPrivateString();
		assertEquals( aString, aTestValue);

		ASubclass aSubTarget = new ASubclass();
		PXObjectUtility.setFieldValue( aTargetObject, "_privateString", aString);

	}

	public void testSetFieldPrimitive() throws NoSuchFieldException
	{
		PXObjectUtilityTestCase aTargetObject = new PXObjectUtilityTestCase( null);

		try
		{
			PXObjectUtility.setFieldValue(
				aTargetObject,
				"_privateBoolean",
				Boolean.TRUE);
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		boolean aTestValue = aTargetObject.getPrivateBoolean();
		assertTrue( aTestValue);
	}

	public void testGetInvokerClassName()
	{
		String aClassName = PXObjectUtility.getInvokerClassName();

		assertEquals( this.getClass().getName(), aClassName);
	}

	public void testGetInvokerClass()
	{
		Class aClass = PXObjectUtility.getInvokerClass();

		assertEquals( this.getClass(), aClass);
	}

	public void testGetUnqualifiedClassName()
	{
		assertEquals(
			"PXObjectUtilityTestCase",
			PXObjectUtility.getUnqualifiedClassName( this));
	}

	public void testGetMethod()
	{
		assertNotNull( PXObjectUtility.getMethod( "testGetMethod", null, this));

		Object[] args = { "hello" };

		assertNull( PXObjectUtility.getMethod( "testGetMethod", args, this));

		args = new Object[] {
			new Integer( 2),
			new Integer( 3),
			new char[0],
			new Integer( 4) };

		// does not find the method because will not match primitive parameters
		assertNull( PXObjectUtility.getMethod(
			"getChars",
			args,
			new StringBuffer()));

		args = new Object[] { "hello" };

		assertNotNull( PXObjectUtility.getMethod( "setPrivateString", args, this));

		args[0] = null;

		assertNotNull( PXObjectUtility.getMethod( "setPrivateString", args, this));

		args[0] = String.class;

		assertNotNull( PXObjectUtility.getMethod( "setClass", args, this));

		args[0] = null;

		assertNotNull( PXObjectUtility.getMethod( "setClass", args, this));
	}

	public void testInvoke() throws Exception
	{
		String aTestString = "hello";
		assertNull( PXObjectUtility.invokeTargetMethod(
			"setInaccessible",
			new String[] { aTestString },
			this));

		assertEquals( aTestString, _inaccessible);
		assertEquals( aTestString, PXObjectUtility.invokeTargetMethod(
			"getInaccessible",
			null,
			this));
	}

	public void testStaticInvoke() throws Exception
	{
		String aTestString = "hello";
		assertNull( PXObjectUtility.invokeTargetMethod(
			"setStaticMember",
			new String[] { aTestString },
			PXObjectUtilityTestCase.class));

		assertEquals( aTestString, _privateMember);

		_privateMember = null;

		assertNull( PXObjectUtility.invokeTargetMethod(
			"setStaticMember",
			new String[] { aTestString },
			this));

		assertEquals( aTestString, _privateMember);

	}

	public void testPackageName() throws Exception
	{
		String aPackageName = "org.pixory.pxfoundation";

		assertEquals( aPackageName, PXObjectUtility.getPackageName( this));
		assertEquals(
			aPackageName,
			PXObjectUtility.getPackageName( this.getClass()));

	}

	//	public void testOgnl() throws OgnlException
	//	{
	//		String aPrivateValue = "privateValue";
	//		
	//		this.setPrivateString( aPrivateValue);
	//		
	//		String aString = (String)Ognl.getValue( "privateString", this);
	//		
	//		assertEquals( aPrivateValue, aString );
	//
	//		String anInaccessibleValue = "inaccessibleValue";
	//		
	//		this.setInaccessible( anInaccessibleValue);
	//		
	//		Map someDescriptors = OgnlRuntime.getPropertyDescriptors( this.getClass()
	// );
	//		Iterator aKeyIterator = someDescriptors.keySet().iterator();
	//		
	//		while( aKeyIterator.hasNext() )
	//		{
	//			Object aKey = aKeyIterator.next();
	//			PropertyDescriptor aValue = (PropertyDescriptor)someDescriptors.get(
	// aKey);
	//			
	//			LOG.warn( "aKey: " + aKey + " aValue: " +
	// aValue.getDisplayName());
	//		}
	//		
	//// HashMap aContext = new HashMap();
	//// DefaultMemberAccess aMemberAccess = new DefaultMemberAccess( true);
	////
	//// Ognl.setMemberAccess( aContext, aMemberAccess);
	//// aString = (String)Ognl.getValue( "inaccessible", aContext, this);
	////
	//// assertEquals( anInaccessibleValue, aString );
	//		
	//// this.setAPrivateString( "privateValue");
	//	}

	public static class ASubclass extends PXObjectUtilityTestCase
	{
		private static final Log LOG = LogFactory.getLog( ASubclass.class);

		private String _aField;

		public ASubclass()
		{
			super( "ASubclass");
		}
	}
}