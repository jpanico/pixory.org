// $Id: PXResourceLocatorTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.io.File;
import java.io.FileFilter;
import java.net.URL;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import junit.framework.TestCase;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXResourceLocatorTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXResourceLocatorTestCase.class);

	private static final String TEST_FILES_REGEX = "PXResourceLocatorTestCase.*\\.txt";

	public PXResourceLocatorTestCase(String name)
	{
		super( name);
	}

	/**
	 * N.B. the test execute in same directory that this class gets compiled to
	 */
	protected void setUp() throws Exception
	{
		this.tearDown();

		File currentDir = PXFileUtility.getCurrentDirectory();
		File testDataDir = new File( currentDir, PXFoundationTestSuite.TEST_DATA_DIR_NAME);

		assertTrue( testDataDir.isDirectory());

		FileFilter testFileFilter = new PXRegexFilenameFilter(
			TEST_FILES_REGEX);
		
		PXFileUtility.copyFilesFromDirectory(
			testDataDir,
			currentDir,
			testFileFilter);
	}

	protected void tearDown()
	{
		File currentDir = PXFileUtility.getCurrentDirectory();
		PXFileUtility.deleteMatching( currentDir, TEST_FILES_REGEX);
	}

	public void testLocation() throws Exception
	{
		ClassLoader thisClassLoader = this.getClass().getClassLoader();
		
		PXResourceLocation test_en_thisLoader_0 = new PXResourceLocation("test", Locale.ENGLISH, thisClassLoader);
		PXResourceLocation test_en_thisLoader_1 = new PXResourceLocation("test", Locale.ENGLISH, thisClassLoader);
		PXResourceLocation test_fr_thisLoader = new PXResourceLocation("test", Locale.FRENCH, thisClassLoader);
		PXResourceLocation world_en_thisLoader = new PXResourceLocation("world", Locale.ENGLISH, thisClassLoader);
		PXResourceLocation test_en_parentLoader = new PXResourceLocation("world", Locale.ENGLISH, thisClassLoader.getParent());
		
		LOG.debug("test_en_thisLoader_0: " + test_en_thisLoader_0);
		
		assertEquals(test_en_thisLoader_0, test_en_thisLoader_1);
		assertTrue( ! test_en_thisLoader_0.equals(test_fr_thisLoader));
		assertTrue( ! test_en_thisLoader_0.equals(world_en_thisLoader));
		assertTrue( ! test_en_thisLoader_1.equals(test_en_parentLoader));
		
		HashSet set = new HashSet();
		
		set.add(test_en_thisLoader_1);
		
		assertTrue( set.contains(test_en_thisLoader_0));
		assertTrue( set.contains(test_en_thisLoader_1));
		assertTrue( ! set.contains(test_en_parentLoader));
	}
	
	/**
	 * passing this test assumes the default Locale is en_US
	 */
	public void testLocateFirst() throws Exception
	{
		//this.setUpLocateTest();

		ClassLoader thisClassLoader = this.getClass().getClassLoader();
		String baseName = this.getClass().getName() + "0";

		baseName = baseName.replace( '.', '/');

		String resourceName = baseName + ".txt";

		LOG.debug( "resourceName: " + resourceName);

		Locale locale = new Locale( "en", "US", "mac");
		PXResourceLocation location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);

		assertNotNull( location);
		assertEquals( locale, location.getLocale());
		assertEquals( thisClassLoader, location.getClassLoader());
		
		URL locationUrl = location.getUrl();
		
		assertNotNull( locationUrl);
		
		String locationPath = locationUrl.getPath();
		assertTrue( StringUtils.contains(locationPath, baseName));
		assertTrue( locationPath.endsWith(".txt"));
		
		locale = new Locale( "en", "US", "win");
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNotNull( location);
		
		Locale expectedLocale = new Locale("en", "US");
		
		assertEquals( expectedLocale, location.getLocale());
		
		locale = new Locale( "en", "US");
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertEquals( expectedLocale, location.getLocale());
		
		locale = new Locale( "en", "UK", "mac");
		expectedLocale = new Locale( "en");
		
		locale = Locale.JAPANESE;
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNotNull( location);
		LOG.debug("location: " + location);
		
		Locale enUsLocale = new Locale("en","US");
				
		if( Locale.getDefault().equals(enUsLocale))
		{
			assertEquals(enUsLocale, location.getLocale());
		}
		
		baseName = this.getClass().getName() + "1";
		baseName = baseName.replace( '.', '/');
		resourceName = baseName + ".txt";
		locale = Locale.FRENCH;		
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNotNull(location);
		assertEquals( locale, location.getLocale());
		
		locale = Locale.JAPANESE;
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNotNull(location);
		assertNull( location.getLocale());
		
		baseName = this.getClass().getName() + "2";
		baseName = baseName.replace( '.', '/');
		resourceName = baseName + ".txt";
		locale = Locale.FRENCH;		
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNotNull(location);
		assertEquals( locale, location.getLocale());
		
		locale = Locale.JAPANESE;
		location = PXResourceLocator.locateFirst(
			resourceName,
			locale,
			thisClassLoader);
		
		assertNull(location);
		
		//this.tearDownLocateTest();
	}
	
	public void testLocateAll() throws Exception
	{
		//this.setUpLocateTest();
		
		ClassLoader thisClassLoader = this.getClass().getClassLoader();
		String baseName = this.getClass().getName() + "0";

		baseName = baseName.replace( '.', '/');

		String resourceName = baseName + ".txt";
		Locale enUsMacLocale = new Locale( "en", "US", "mac");

		PXResourceLocation[] locations = PXResourceLocator.locateAll(
			resourceName,
			enUsMacLocale,
			thisClassLoader);

		assertNotNull( locations);
		assertEquals( 4, locations.length);
		assertEquals(enUsMacLocale, locations[0].getLocale());
		assertEquals(Locale.US, locations[1].getLocale());
		assertEquals(Locale.ENGLISH, locations[2].getLocale());
		assertNull(  locations[3].getLocale());
		
		baseName = this.getClass().getName() + "1";
		baseName = baseName.replace( '.', '/');
		resourceName = baseName + ".txt";
		locations = PXResourceLocator.locateAll(
			resourceName,
			Locale.FRANCE,
			thisClassLoader);
		
		assertNotNull( locations);
		assertEquals( 2, locations.length);
		assertEquals(Locale.FRENCH, locations[0].getLocale());
		assertNull(  locations[1].getLocale());
		
		baseName = this.getClass().getName() + "2";
		baseName = baseName.replace( '.', '/');
		resourceName = baseName + ".txt";
		locations = PXResourceLocator.locateAll(
			resourceName,
			Locale.JAPAN,
			thisClassLoader);
		
		assertNull(locations);
		
	//	this.tearDownLocateTest();
	}
	
		
	public void testLocateResource() throws Exception
	{
		Locale locale = new Locale( "en", "US", "mac");
		ClassLoader loader = this.getClass().getClassLoader();
		String baseName = this.getClass().getName() + "0";

		baseName = baseName.replace( '.', '/');

		String resourceName = baseName + ".txt";
		Object[] args = { resourceName, locale, loader };
		PXResourceLocation location = (PXResourceLocation) PXObjectUtility.invokeTargetMethod(
			"locateResource",
			args,
			PXResourceLocator.class);

		LOG.debug("location: " + location);
		
		assertNotNull( location);
		assertEquals( locale, location.getLocale());
		
		URL locationUrl = location.getUrl();
		
		assertNotNull( locationUrl);
		
		String locationPath = locationUrl.getPath();
		assertTrue( StringUtils.contains(locationPath, baseName));
		assertTrue( locationPath.endsWith(".txt"));
	}
	
	public void testCreateLocaleHierarchy() throws Exception
	{
		Locale startLocale = new Locale( "fr", "CA", "quebecoise");
		Object[] args = { startLocale };
		List createdLocales = (List) PXObjectUtility.invokeTargetMethod(
			"createLocaleHierarcy",
			args,
			PXResourceLocator.class);

		assertNotNull( createdLocales);

		Iterator localeIterator = createdLocales.iterator();
		while (localeIterator.hasNext())
		{
			Locale locale = (Locale) localeIterator.next();

			LOG.debug( "locale: " + locale);
		}

		Locale defaultLocale = Locale.getDefault();

		assertTrue( createdLocales.contains( Locale.CANADA_FRENCH));
		assertTrue( createdLocales.contains( Locale.FRENCH));
		assertTrue( createdLocales.contains( defaultLocale));

		assertNull( PXListUtility.getLast( createdLocales));
	}
	
	public void testLocalizedResourceName() throws Exception
	{
		Locale startLocale = new Locale( "fr", "CA", "quebecoise");
		String baseName = "org/pixory/pxfoundation/test.txt";
		Object[] args = new Object[] { baseName, startLocale };

		String resourceFileName = (String) PXObjectUtility.invokeTargetMethod(
			"getLocalizedResourceName",
			args,
			PXResourceLocator.class);

		assertNotNull( resourceFileName);
		assertEquals(
			"org/pixory/pxfoundation/test_fr_CA_quebecoise.txt",
			resourceFileName);

	}
}