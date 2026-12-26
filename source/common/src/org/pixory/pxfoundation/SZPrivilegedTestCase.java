// $Id: SZPrivilegedTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

public class SZPrivilegedTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( SZPrivilegedTestCase.class);

	public String _fieldX;
	private String _fieldY;
	private String _fieldZ;

	public SZPrivilegedTestCase(String name)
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

	public void testFieldValue() throws Exception
	{
		_fieldZ = "hello";

		Field aField = SZRuntime.fieldWithNameInClass( "_fieldZ", this.getClass());
		Object aValue = SZPrivileged.fieldValue( this, aField);

		assertEquals( _fieldZ, aValue);
	}

	public void testSetFieldValue() throws Exception
	{
		String aValue = "world";

		Field aField = SZRuntime.fieldWithNameInClass( "_fieldZ", this.getClass());
		SZPrivileged.setFieldValue( this, aField, aValue);

		assertEquals( aValue, _fieldZ);
	}

	public void testMethodValue() throws Exception
	{
		_fieldY = "hello";

		Method aMethod = SZRuntime.getterMethodWithNameInClass(
			"getFieldY",
			this.getClass());
		Object aValue = SZPrivileged.methodValue( this, aMethod);

		assertEquals( _fieldY, aValue);
	}

	public void testSetMethodValue() throws Exception
	{
		String aValue = "world";

		Method aMethod = SZRuntime.setterMethodWithNameInClass(
			"setFieldY",
			this.getClass());
		SZPrivileged.setMethodValue( this, aMethod, aValue);

		assertEquals( aValue, _fieldY);
	}
}