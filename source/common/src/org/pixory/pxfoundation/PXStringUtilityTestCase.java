// $Id: PXStringUtilityTestCase.java,v 1.5 2004/11/18 21:42:33 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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

import java.util.Arrays;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXStringUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXStringUtilityTestCase.class);

	private static final String[] TEST_LINES = {
		"in this age of affordable beauty",
		"there was something heraldic about his lack of it" };
	private static final String TEST_TEXT = TEST_LINES[0] + "\n\n"
		+ TEST_LINES[1];

	public PXStringUtilityTestCase(String name)
	{
		super( name);
	}

	//	public void testCharactersDescription()
	//	{
	//		String string = "hello world";
	//		
	//		PXLog.log(
	//		this,
	//		"testCharactersDescription",
	//		PXStringUtility.getCharactersDescription(string),
	//		PXLog.WARN);
	//	}

	public void testTokens()
	{
		assertNull( PXStringUtility.tokens( null, null));
		assertNull( PXStringUtility.tokens( TEST_LINES[0], null));
		assertNull( PXStringUtility.tokens( null, "\n"));

		String[] someComponents = PXStringUtility.tokens( TEST_TEXT, "zzz");
		assertEquals( someComponents[0], TEST_TEXT);

	}

	public void testTokenList()
	{
		assertNull( PXStringUtility.tokenList( null, null));
		assertNull( PXStringUtility.tokenList( TEST_LINES[0], null));
		assertNull( PXStringUtility.tokenList( null, "\n"));

		List someComponents = PXStringUtility.tokenList( TEST_TEXT, "zzz");
		assertEquals( someComponents.get( 0), TEST_TEXT);
	}

	public void testStringByJoiningComponents()
	{
		String[] aComponentArray = new String[] {
			"in",
			"this",
			"age",
			"of",
			"affordable" };
		List someComponents = Arrays.asList( aComponentArray);
		String aPath = "in/this/age/of/affordable";
		String aComponentSeparator = "/";

		assertNull( PXStringUtility.stringByJoiningTokens( null, null));
		assertNull( PXStringUtility.stringByJoiningTokens( someComponents, null));
		assertNull( PXStringUtility.stringByJoiningTokens(
			null,
			aComponentSeparator));

		String aString = PXStringUtility.stringByJoiningTokens(
			someComponents,
			aComponentSeparator);
		assertEquals( aPath, aString);

		aComponentArray = new String[] { "hello" };
		someComponents = Arrays.asList( aComponentArray);
		aString = PXStringUtility.stringByJoiningTokens(
			someComponents,
			aComponentSeparator);
		assertEquals( aString, "hello");

		aComponentArray = new String[] { "" };
		someComponents = Arrays.asList( aComponentArray);
		aString = PXStringUtility.stringByJoiningTokens(
			someComponents,
			aComponentSeparator);
		assertEquals( aString, "");

		aComponentArray = new String[] { "/" };
		someComponents = Arrays.asList( aComponentArray);
		aString = PXStringUtility.stringByJoiningTokens(
			someComponents,
			aComponentSeparator);
		assertEquals( aString, "/");
	}

	public void testReplaceAllOccurences()
	{
		assertEquals( "in this age".replaceAll( "xxxx", "yyyy"), "in this age");
		assertEquals(
			"xxx in xxxxthis agexxxx".replaceAll( "xxxx", "yyyy"),
			"xxx in yyyythis ageyyyy");
		assertEquals(
			"xxx in xxxxthis agexxxx".replaceAll( "x{4}", "yyyy"),
			"xxx in yyyythis ageyyyy");
	}

	public void testRemovePrefix()
	{
		String aTestString = " in this age of affordable";
		String aPrefix = " in this age";

		assertNull( PXStringUtility.removePrefix( null, aPrefix));
		assertEquals( aTestString, PXStringUtility.removePrefix(
			aTestString,
			null));
		assertEquals( aTestString, PXStringUtility.removePrefix(
			aTestString,
			"four score"));
		assertEquals( " of affordable", PXStringUtility.removePrefix(
			aTestString,
			aPrefix));

	}

	public void testAlphaNumeric()
	{
		assertTrue( !PXStringUtility.isAlphaNumeric( null));
		assertTrue( !PXStringUtility.isAlphaNumeric( ""));
		assertTrue( !PXStringUtility.isAlphaNumeric( "!@#$!@#$"));
		assertTrue( PXStringUtility.isAlphaNumeric( "abc"));
		assertTrue( PXStringUtility.isAlphaNumeric( "123"));
		assertTrue( PXStringUtility.isAlphaNumeric( "a1b2c3"));
		assertTrue( !PXStringUtility.isAlphaNumeric( "a1b2c3_"));

	}

	public void testToAscii()
	{
		assertEquals( null, PXStringUtility.toAscii( null));
		assertEquals( "", PXStringUtility.toAscii( ""));
		assertEquals( "abcd", PXStringUtility.toAscii( "abcd"));
		assertEquals( "ab-cd", PXStringUtility.toAscii( "ab\u1500cd"));

		//		DecimalFormat aFormat = new DecimalFormat();
		//		
		//		aFormat.setMinimumIntegerDigits(4);
		//		aFormat.setGroupingUsed(false);
		//		
		//		PXLog.log(
		//			this,
		//			"testToAscii",
		//			"formatted: " + aFormat.format(15),
		//			PXLog.WARN);

	}
}