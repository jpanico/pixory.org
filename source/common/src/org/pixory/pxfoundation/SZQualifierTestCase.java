// $Id: SZQualifierTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
import java.util.Collection;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SZQualifierTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( SZQualifierTestCase.class);

	private List _dataObjects;

	public SZQualifierTestCase(String name)
	{
		super( name);
	}

	public void testSimpleKeyValueQualifier() throws Exception
	{
		List someObjects = this.getDataObjects();
		SZQualifier.KeyValue aQualifier = new SZQualifier.KeyValue(
			"field0",
			SZQualifier.Equal,
			"hello");

		Collection someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);

		assertNotNull( someResults);
		assertEquals( 1, someResults.size());

		aQualifier = new SZQualifier.KeyValue( "field0", SZQualifier.Equal, "ack");

		// no matches return null, not empty Collection
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);

		assertNull( someResults);

		// can we match empty String?
		aQualifier = new SZQualifier.KeyValue( "field0", SZQualifier.Equal, "");

		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 2, someResults.size());

		// can we match on a null?
		aQualifier = new SZQualifier.KeyValue( "field0", SZQualifier.Equal, null);
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 1, someResults.size());

		aQualifier = new SZQualifier.KeyValue(
			"field2",
			SZQualifier.Equal,
			Boolean.TRUE);
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 2, someResults.size());

		aQualifier = new SZQualifier.KeyValue(
			"field2",
			SZQualifier.NotEqual,
			Boolean.TRUE);
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 3, someResults.size());

		aQualifier = new SZQualifier.KeyValue(
			"field1",
			SZQualifier.GreaterThanOrEqualTo,
			new Integer( 1));
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 2, someResults.size());

		aQualifier = new SZQualifier.KeyValue( "field0", SZQualifier.Like, "he.*");
		someResults = SZQualifier.filteredCollectionWithQualifier(
			someObjects,
			aQualifier);
		assertNotNull( someResults);
		assertEquals( 1, someResults.size());
	}

	private List getDataObjects()
	{
		if (_dataObjects == null)
		{
			_dataObjects = new ArrayList();

			_dataObjects.add( new DataObject(
				"hello",
				new Integer( 1),
				Boolean.TRUE));

			_dataObjects.add( new DataObject(
				"world",
				new Integer( 0),
				Boolean.FALSE));

			_dataObjects.add( new DataObject( "", new Integer( 0), Boolean.FALSE));

			_dataObjects.add( new DataObject( "", new Integer( 0), Boolean.FALSE));

			_dataObjects.add( new DataObject( null, new Integer( 1), Boolean.TRUE));

		}
		return _dataObjects;
	}

	private static final class DataObject extends Object
	{
		private static final Log LOG = LogFactory.getLog( DataObject.class);

		private String _field0;
		private Integer _field1;
		private Boolean _field2;

		public DataObject(String field0, Integer field1, Boolean field2)
		{
			_field0 = field0;
			_field1 = field1;
			_field2 = field2;
		}

		/**
		 * @return
		 */
		public String getField0()
		{
			return _field0;
		}

		/**
		 * @return
		 */
		public Integer getField1()
		{
			return _field1;
		}

		/**
		 * @return
		 */
		public Boolean getField2()
		{
			return _field2;
		}

		/**
		 * @param string
		 */
		public void setField0(String string)
		{
			_field0 = string;
		}

		/**
		 * @param integer
		 */
		public void setField1(Integer integer)
		{
			_field1 = integer;
		}

		/**
		 * @param boolean1
		 */
		public void setField2(Boolean boolean1)
		{
			_field2 = boolean1;
		}

	}
}