// $Id: PXKeyValueUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import junit.framework.TestCase;

import org.apache.commons.collections.comparators.ComparableComparator;
import org.apache.commons.collections.comparators.ReverseComparator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXKeyValueUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXKeyValueUtilityTestCase.class);

	private String privateProperty;

	public PXKeyValueUtilityTestCase(String name)
	{
		super( name);
	}

	private String getPrivateProperty()
	{
		return privateProperty;
	}

	private void setPrivateProperty(String privateProperty)
	{
		this.privateProperty = privateProperty;
	}

	private static void logMap(Map map)
	{
		Iterator aKeyIterator = map.keySet().iterator();
		while (aKeyIterator.hasNext())
		{
			Integer aKey = (Integer) aKeyIterator.next();
			Set aGroup = (Set) map.get( aKey);

			LOG.debug( "aKey: " + aKey + " aGroup: " + aGroup);
		}
	}

	//	public void testOgnl() throws Exception
	//	{
	//		String aTestValue = "hello";
	//		
	//		privateProperty = aTestValue;
	//		
	//		Map aContext = Ognl.createDefaultContext(this);
	//		DefaultMemberAccess aMemberAccess = new DefaultMemberAccess(true);
	//
	//		Ognl.setMemberAccess(aContext, aMemberAccess);
	//		this.assertEquals(
	//			aTestValue,
	//			Ognl.getValue("privateProperty", aContext, this));
	//	}

	public void testObjectsGroupedBy() throws Exception
	{
		List someObjects = new ArrayList();

		someObjects.add( new TestObject( "2000.02.10"));
		someObjects.add( new TestObject( "2002.08.01"));
		someObjects.add( new TestObject( "2002.08.03"));
		someObjects.add( new TestObject( "2001.04.02"));
		someObjects.add( new TestObject( "2002.08.02"));
		someObjects.add( new TestObject( "2000.04.02"));
		someObjects.add( new TestObject( "2000.02.02"));
		someObjects.add( new TestObject( "2000.02.01"));
		someObjects.add( new TestObject( "1977.01.10"));
		someObjects.add( new TestObject( "2002.09.02"));
		someObjects.add( new TestObject( "2002.10.02"));
		someObjects.add( new TestObject( "2002.04.02"));

		Map someObjectsGroupedBy = PXKeyValueUtility.objectsGroupedByValueForKey(
			someObjects,
			"year",
			null,
			null);

		assertNotNull( someObjectsGroupedBy);
		assertEquals( 6, ((Collection) someObjectsGroupedBy.get( new Integer(
			2002))).size());
		assertEquals( 1, ((Collection) someObjectsGroupedBy.get( new Integer(
			2001))).size());
		assertEquals( 4, ((Collection) someObjectsGroupedBy.get( new Integer(
			2000))).size());
		assertEquals( 1, ((Collection) someObjectsGroupedBy.get( new Integer(
			1977))).size());

		someObjectsGroupedBy = PXKeyValueUtility.objectsGroupedByValueForKey(
			someObjects,
			"year",
			new ReverseComparator(ComparableComparator.getInstance()),
			TestObject.DateComparator.getInstance());

		Iterator aKeyIterator = someObjectsGroupedBy.keySet().iterator();
		assertEquals( 2002, ((Integer) aKeyIterator.next()).intValue());
		assertEquals( 2001, ((Integer) aKeyIterator.next()).intValue());
		assertEquals( 2000, ((Integer) aKeyIterator.next()).intValue());
		assertEquals( 1977, ((Integer) aKeyIterator.next()).intValue());

		Collection aGroup = (Collection) someObjectsGroupedBy.get( new Integer(
			2002));
		Iterator aMemberIterator = aGroup.iterator();
		assertEquals(
			"2002.10.02",
			((TestObject) aMemberIterator.next()).toString());
		assertEquals(
			"2002.09.02",
			((TestObject) aMemberIterator.next()).toString());
		assertEquals(
			"2002.08.03",
			((TestObject) aMemberIterator.next()).toString());
		assertEquals(
			"2002.08.02",
			((TestObject) aMemberIterator.next()).toString());
		assertEquals(
			"2002.08.01",
			((TestObject) aMemberIterator.next()).toString());
		assertEquals(
			"2002.04.02",
			((TestObject) aMemberIterator.next()).toString());
		// logMap( someObjectsGroupedBy);
	}

	private static final class TestObject extends Object
	{
		private static final Log LOG = LogFactory.getLog( TestObject.class);

		private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat(
			"yyyy.MM.dd");

		private Date _date;

		public TestObject(String dateString) throws ParseException
		{
			if (dateString != null)
			{
				_date = DATE_FORMAT.parse( dateString);
			}
		}

		public Date getDate()
		{
			return _date;
		}

		public void setDate(Date date)
		{
			_date = date;
		}

		public Integer getYear()
		{
			Integer getYear = null;
			if (_date != null)
			{
				GregorianCalendar aCalendar = new GregorianCalendar();
				aCalendar.setTime( _date);

				getYear = new Integer( aCalendar.get( Calendar.YEAR));
			}
			return getYear;
		}

		public String toString()
		{
			String toString = "no date";
			if (_date != null)
			{
				toString = DATE_FORMAT.format( _date);
			}
			return toString;
		}

		public static class DateComparator implements Comparator
		{
			private static final DateComparator _instance = new DateComparator();

			public static DateComparator getInstance()
			{
				return _instance;
			}

			private DateComparator()
			{
			}

			public int compare(Object source, Object target)
			{
				Date aSourceDate = ((TestObject) source).getDate();
				Date aTargetDate = ((TestObject) target).getDate();

				return aTargetDate.compareTo( aSourceDate);
			}

			public boolean equals(Object object)
			{
				return false;
			}
		}
	}

}