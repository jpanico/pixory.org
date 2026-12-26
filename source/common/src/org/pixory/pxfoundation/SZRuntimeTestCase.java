// $Id: SZRuntimeTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
import java.lang.reflect.Method;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SZRuntimeTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( SZRuntimeTestCase.class);

	public String _fieldX;
	private String _fieldY;

	public SZRuntimeTestCase(String name)
	{
		super( name);
	}

	public String getFieldX()
	{
		return _fieldX;
	}

	public void setFieldX(String fieldX)
	{
		_fieldX = fieldX;
	}

	private String getFieldY()
	{
		return _fieldY;
	}

	private void setFieldY(String fieldY)
	{
		_fieldY = fieldY;
	}

	public void testClassForObject()
	{
		Class aClass = SZRuntime.classForObject( this);

		assertEquals( SZRuntimeTestCase.class, aClass);

		aClass = SZRuntime.classForObject( SZRuntimeTestCase.class);

		assertEquals( SZRuntimeTestCase.class, aClass);
	}

	public void testUnqualifiedClassName()
	{
		String anUnqualifiedClassName = SZRuntime.unqualifiedClassNameForObject( this);
		assertEquals( "SZRuntimeTestCase", anUnqualifiedClassName);
	}

	public void testFieldWithNameInClass()
	{
		Field aField = SZRuntime.fieldWithNameInClass( "_fieldX", this.getClass());

		assertNotNull( aField);
		assertEquals( "_fieldX", aField.getName());

		aField = SZRuntime.fieldWithNameInClass( "_fieldY", this.getClass());

		assertNotNull( aField);
		assertEquals( "_fieldY", aField.getName());
	}

	public void testGetterMethodWithNameInClass()
	{
		Method aMethod = SZRuntime.getterMethodWithNameInClass(
			"getFieldX",
			this.getClass());

		assertNotNull( aMethod);
		assertEquals( "getFieldX", aMethod.getName());

		aMethod = SZRuntime.getterMethodWithNameInClass(
			"getFieldY",
			this.getClass());

		assertNotNull( aMethod);
		assertEquals( "getFieldY", aMethod.getName());
	}

	public void testSetterMethodWithNameInClass()
	{
		Method aMethod = SZRuntime.setterMethodWithNameInClass(
			"setFieldX",
			this.getClass());

		assertNotNull( aMethod);
		assertEquals( "setFieldX", aMethod.getName());

		aMethod = SZRuntime.setterMethodWithNameInClass(
			"setFieldY",
			this.getClass());

		assertNotNull( aMethod);
		assertEquals( "setFieldY", aMethod.getName());
	}
}