// $Id: PXDateUtilityTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.util.Date;
import java.util.GregorianCalendar;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXDateUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXDateUtilityTestCase.class);

	public PXDateUtilityTestCase(String name)
	{
		super( name);
	}

	public void testEqualsWithinMinute()
	{
		GregorianCalendar aSourceCalendar = new GregorianCalendar(
			1984,
			2,
			1,
			1,
			1,
			1);
		GregorianCalendar aTargetCalendar = new GregorianCalendar(
			1984,
			2,
			1,
			1,
			1,
			59);

		assertTrue( PXDateUtility.equalsWithinMinute(
			aSourceCalendar.getTime(),
			aTargetCalendar.getTime()));

		assertTrue( PXDateUtility.equalsWithinMinute(
			aTargetCalendar.getTime(),
			aSourceCalendar.getTime()));

		aTargetCalendar = new GregorianCalendar( 1984, 2, 1, 1, 2, 1);

		assertTrue( PXDateUtility.equalsWithinMinute(
			aSourceCalendar.getTime(),
			aTargetCalendar.getTime()));

		aTargetCalendar = new GregorianCalendar( 1984, 2, 1, 1, 2, 2);

		assertTrue( !PXDateUtility.equalsWithinMinute(
			aSourceCalendar.getTime(),
			aTargetCalendar.getTime()));

		Date aTargetDate = new Date();

		assertTrue( !PXDateUtility.equalsWithinMinute(
			aSourceCalendar.getTime(),
			aTargetDate));

	}

	public void testEqualsWithinSecond() throws InterruptedException
	{
		Date aSourceDate = new Date();
		Date aTargetDate = new Date();

		// N.B. !!! this assertion is not guaranteed-- just very, very likely.
		// It's
		// possible to be violated through the vagaries of the VM
		assertTrue( PXDateUtility.equalsWithinSecond( aSourceDate, aTargetDate));

		Thread.sleep( 1100);

		aTargetDate = new Date();
		assertTrue( !PXDateUtility.equalsWithinSecond( aSourceDate, aTargetDate));
	}

	public void testCompareWithinSecond() throws InterruptedException
	{
		Date aSourceDate = new Date();
		Date aTargetDate = new Date();

		// N.B. !!! this assertion is not guaranteed-- just very, very likely.
		// It's
		// possible to be violated through the vagaries of the VM
		assertEquals( 0, PXDateUtility.compareWithinSecond(
			aSourceDate,
			aTargetDate));

		Thread.sleep( 1100);

		aTargetDate = new Date();
		assertEquals( -1, PXDateUtility.compareWithinSecond(
			aSourceDate,
			aTargetDate));
	}

	public void testNewDateWithinSecond()
	{
		long aTime = 1234567890;
		Date aDate = new Date( aTime);
		Date aNewDate = PXDateUtility.newDateWithinSecond( aDate);

		assertEquals( 1234567000, aNewDate.getTime());
	}

	public void testUnixDate()
	{
		String aDateString = PXDateUtility.getUnixDate( new Date());

		assertNotNull( aDateString);
	}

	public void testGetYear()
	{
		int aYear = 1984;
		// damn this is weird-- months are 0 based, but days are 1 based?
		GregorianCalendar aCalendar = new GregorianCalendar( 1984, 0, 1);
		Date aDate = aCalendar.getTime();

		Integer aTestYear = PXDateUtility.getYear( aDate);

		assertEquals( aYear, aTestYear.intValue());
	}
}