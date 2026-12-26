// $Id: PXDateUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class PXDateUtility extends Object
{
	/**
	 * 1000 millis/second
	 */
	private static final long SECOND_PRECISION = 1000l;
	private static final long MINUTE_PRECISION = 60 * 1000;

	public static final String[] MONTHS = {
		"Jan",
		"Feb",
		"Mar",
		"Apr",
		"May",
		"Jun",
		"Jul",
		"Aug",
		"Sep",
		"Oct",
		"Nov",
		"Dec" };

	/**
	 * N.B. DateFormatters are not thread-safe
	 */
	private static final SimpleDateFormat AFTER_SIX = new SimpleDateFormat(
		" yyyy");
	private static final SimpleDateFormat BEFORE_SIX = new SimpleDateFormat(
		"HH:mm");

	private static GregorianCalendar _gregorianCalendar = new GregorianCalendar();

	private PXDateUtility()
	{
	}

	/**
	 * creates a new Date whose time is argument truncated to nearest second
	 */
	public static Date newDateWithinSecond(Date sourceDate)
	{
		Date newDateToSecond = null;

		if (sourceDate != null)
		{
			newDateToSecond = new Date( (sourceDate.getTime() / 1000) * 1000);
		}
		return newDateToSecond;
	}

	public static boolean equalsWithinMinute(Date sourceDate, Date targetDate)
		throws IllegalArgumentException
	{
		boolean equalsWithinMinute = false;

		if ((sourceDate != null) && (targetDate != null))
		{
			if (compareWithinMinute( sourceDate, targetDate) == 0)
			{
				equalsWithinMinute = true;
			}
		}
		return equalsWithinMinute;
	}

	public static boolean equalsWithinSecond(Date sourceDate, Date targetDate)
		throws IllegalArgumentException
	{
		boolean equalsWithinSecond = false;

		if ((sourceDate != null) && (targetDate != null))
		{
			if (compareWithinSecond( sourceDate, targetDate) == 0)
			{
				equalsWithinSecond = true;
			}
		}
		return equalsWithinSecond;
	}

	public static int compareWithinMinute(Date sourceDate, Date targetDate)
		throws IllegalArgumentException
	{
		return compareWithin( sourceDate, targetDate, MINUTE_PRECISION);
	}

	public static int compareWithinSecond(Date sourceDate, Date targetDate)
		throws IllegalArgumentException
	{
		return compareWithin( sourceDate, targetDate, SECOND_PRECISION);
	}

	/**
	 * @param tolerance
	 *           milliseconds; must be positive
	 * @return return values are same as Comparator.compare()
	 */
	private static int compareWithin(
		Date sourceDate,
		Date targetDate,
		long tolerance)
	{
		int compareWithin = 0;

		if ((sourceDate != null) && (targetDate != null))
		{
			if (tolerance >= 0)
			{
				long aDifference = sourceDate.getTime() - targetDate.getTime();

				if (aDifference > tolerance)
				{
					compareWithin = 1;
				}
				else if (aDifference < (-1 * tolerance))
				{
					compareWithin = -1;
				}
			}
			else
			{
				String aMessage = "tolerance must be positive";
				throw new IllegalArgumentException( aMessage);
			}
		}
		else
		{
			String aMessage = "compareWithin does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}

		return compareWithin;
	}

	/**
	 * returns the year according to the Gregorian calendar
	 */
	public static Integer getYear(Date date)
	{
		Integer getYear = null;

		if (date != null)
		{
			int aYear = -1;
			synchronized (_gregorianCalendar)
			{
				_gregorianCalendar.setTime( date);

				aYear = _gregorianCalendar.get( Calendar.YEAR);
			}

			if (aYear > -1)
			{
				getYear = new Integer( aYear);
			}
		}
		return getYear;
	}

	/**
	 * Get unix style date string.
	 */
	public static String getUnixDate(Date date)
	{
		String getUnixDate = "------------";

		long dateTime = date.getTime();
		if (dateTime < 0)
		{
			return getUnixDate;
		}

		Calendar cal = new GregorianCalendar();
		cal.setTime( date);
		String firstPart = MONTHS[cal.get( Calendar.MONTH)] + ' ';

		String dateStr = String.valueOf( cal.get( Calendar.DATE));
		if (dateStr.length() == 1)
		{
			dateStr = ' ' + dateStr;
		}
		firstPart += dateStr + ' ';

		long nowTime = System.currentTimeMillis();
		if (Math.abs( nowTime - dateTime) > 183L * 24L * 60L * 60L * 1000L)
		{
			synchronized (AFTER_SIX)
			{
				getUnixDate = firstPart + AFTER_SIX.format( date);
			}
		}
		else
		{
			synchronized (BEFORE_SIX)
			{
				getUnixDate = firstPart + BEFORE_SIX.format( date);
			}
		}

		return getUnixDate;
	}
}