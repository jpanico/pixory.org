// $Id: SZKeyValueTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SZKeyValueTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( SZKeyValueTestCase.class);

	public String _fieldX;
	private String _fieldY;
	private String _fieldZ;
	private Object _embeddedObject;

	public SZKeyValueTestCase(String name)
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

	private Object getEmbeddedObject()
	{
		return _embeddedObject;
	}

	private void setEmbeddedObject(Object embeddedObject)
	{
		_embeddedObject = embeddedObject;
	}

	public void testValueForKey() throws Exception
	{
		_fieldY = "hello";

		Object aTestValue = SZKeyValue.valueForKey( this, "fieldY");

		assertEquals( _fieldY, aTestValue);

		Map aMap = new HashMap();
		String aKey = "key";
		String aValue = "value";

		aMap.put( aKey, aValue);

		aTestValue = SZKeyValue.valueForKey( aMap, aKey);

		assertEquals( aValue, aTestValue);

		//let's test a Collection
		List aCollection = new ArrayList();

		SZKeyValueTestCase anObject = new SZKeyValueTestCase( null);
		anObject.setFieldX( "hello");
		aCollection.add( anObject);

		anObject = new SZKeyValueTestCase( null);
		anObject.setFieldX( "world");
		aCollection.add( anObject);

		Object aResult = SZKeyValue.valueForKey( aCollection, "fieldX");

		assertNotNull( aResult);
		assertTrue( aResult instanceof List);

		List aResultList = (List) aResult;

		assertEquals( 2, aResultList.size());
		assertTrue( aResultList.contains( "hello"));
		assertTrue( aResultList.contains( "world"));
	}

	public void testTakeValueForKey() throws Exception
	{
		String aValue = "world";

		SZKeyValue.takeValueForKey( this, aValue, "fieldY");

		assertEquals( aValue, _fieldY);

		Map aMap = new HashMap();
		String aKey = "key";

		aValue = "value";

		SZKeyValue.takeValueForKey( aMap, aValue, aKey);

		Object aTestValue = aMap.get( aKey);
		assertEquals( aValue, aTestValue);
	}

	public void testValueForKeyPath() throws Exception
	{
		Map aMap = new HashMap();
		String aKey = "key";
		String aValue = "value";

		aMap.put( aKey, aValue);

		_embeddedObject = aMap;

		Object aTestValue = SZKeyValue.valueForKeyPath(
			this,
			"embeddedObject.key");

		assertEquals( aValue, aTestValue);
	}

	public void testTakeValueForKeyPath() throws Exception
	{
		String aValue = "value";

		_embeddedObject = new HashMap();

		SZKeyValue.takeValueForKeyPath( this, aValue, "embeddedObject.key");

		Object aTestValue = ((Map) _embeddedObject).get( "key");

		assertEquals( aValue, aTestValue);
	}
}