// $Id: PXStringBundleTestCase.java,v 1.3 2005/02/05 02:29:36 jpanico Exp $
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
import java.util.Locale;
import java.util.MissingResourceException;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXStringBundleTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXStringBundleTestCase.class);

	private static final String LOAD_TEST_PROPERTIES_REGEX = ".*\\.properties.xml";

	public PXStringBundleTestCase(String name)
	{
		super( name);
	}

	/**
	 * N.B. the test execute in same directory that this class gets compiled to
	 */
	protected void setUpLoadTest() throws Exception
	{
		this.tearDownLoadTest();

		File currentDir = PXFileUtility.getCurrentDirectory();
		File testDataDir = new File( currentDir, PXFoundationTestSuite.TEST_DATA_DIR_NAME);

		assertTrue( testDataDir.isDirectory());

		FileFilter testFileFilter = new PXRegexFilenameFilter(
			LOAD_TEST_PROPERTIES_REGEX);
		PXFileUtility.copyFilesFromDirectory(
			testDataDir,
			currentDir,
			testFileFilter);
	}

	protected void tearDownLoadTest()
	{
		File currentDir = PXFileUtility.getCurrentDirectory();
		PXFileUtility.deleteMatching( currentDir, LOAD_TEST_PROPERTIES_REGEX);
	}

	public void testStrings() throws Exception
	{
		this.setUpLoadTest();

		ClassLoader classLoader = this.getClass().getClassLoader();
		String baseName = "org/pixory/pxfoundation/load-test";
		Locale locale = Locale.CANADA_FRENCH;
		PXStringBundle bundle = PXStringBundle.getBundle(
			baseName,
			locale,
			classLoader);

		LOG.debug( "got bundle: " + bundle);

		assertNotNull( bundle);
		assertEquals( Locale.CANADA_FRENCH, bundle.getLocale());
		assertEquals( "value_fr_CA_0", bundle.getString( "key_0"));
		assertEquals( "value_fr_CA_1", bundle.getString( "key_1"));
		assertEquals( "value_en_US_2", bundle.getString( "key_2"));
		assertEquals( "value_3", bundle.getString( "key_3"));
		assertNull( bundle.getString( "key_4"));

		PXStringBundle parent = bundle.getParent();
		assertNotNull( parent);
		assertEquals( new Locale( "en", "US"), parent.getLocale());

		PXStringBundle parentsParent = parent.getParent();
		assertNotNull( parentsParent);
		assertNull( parentsParent.getLocale());

		locale = new Locale( "en", "US");
		bundle = PXStringBundle.getBundle( baseName, locale, classLoader);

		LOG.debug( "got bundle: " + bundle);
		assertNotNull( bundle);
		assertEquals( "value_en_US_0", bundle.getString( "key_0"));
		assertEquals( "value_en_US_1", bundle.getString( "key_1"));
		assertEquals( "value_en_US_2", bundle.getString( "key_2"));
		assertEquals( "value_3", bundle.getString( "key_3"));

		parent = bundle.getParent();
		assertNotNull( parent);
		assertNull( parent.getLocale());
		assertNull( parent.getParent());

		bundle = PXStringBundle.getBundle(
			baseName,
			Locale.getDefault(),
			classLoader);

		// this should get us the default locale-- en_US
		LOG.debug( "got bundle: " + bundle);
		assertNotNull( bundle);
		assertEquals( "value_en_US_0", bundle.getString( "key_0"));
		assertEquals( "value_en_US_1", bundle.getString( "key_1"));
		assertEquals( "value_en_US_2", bundle.getString( "key_2"));
		assertEquals( "value_3", bundle.getString( "key_3"));

		parent = bundle.getParent();
		assertNotNull( parent);
		assertNull( parent.getLocale());
		assertNull( parent.getParent());

		locale = Locale.CHINA;
		bundle = PXStringBundle.getBundle( baseName, locale, classLoader);

		// this should get us the default locale-- en_US
		LOG.debug( "got bundle: " + bundle);
		assertNotNull( bundle);
		assertEquals( "value_en_US_0", bundle.getString( "key_0"));
		assertEquals( "value_en_US_1", bundle.getString( "key_1"));
		assertEquals( "value_en_US_2", bundle.getString( "key_2"));
		assertEquals( "value_3", bundle.getString( "key_3"));

		parent = bundle.getParent();
		assertNotNull( parent);
		assertNull( parent.getLocale());
		assertNull( parent.getParent());

		// clear the caches
		PXObjectUtility.invokeTargetMethod( "reset", null, PXStringBundle.class);

		// delete the the defaults
		File currentDirectory = PXFileUtility.getCurrentDirectory();
		File defaultProperties = new File(
			currentDirectory,
			"load-test.properties.xml");

		defaultProperties.delete();
		defaultProperties = new File(
			currentDirectory,
			"load-test_en_US.properties.xml");
		defaultProperties.delete();

		// try China again, this time should fail because no default
		try
		{
			bundle = PXStringBundle.getBundle( baseName, locale, classLoader);
			fail( "should have been a MissingResourceException");
		}
		catch (MissingResourceException e)
		{
			LOG.debug( e);
		}

		this.setUpLoadTest();

		// finally, try a base name that doesn't exist at all
		try
		{
			bundle = PXStringBundle.getBundle(
				"random",
				Locale.CANADA_FRENCH,
				classLoader);
			fail( "should have been a MissingResourceException");
		}
		catch (MissingResourceException e)
		{
			LOG.debug( e);
		}

		this.tearDownLoadTest();

	}

//		public void testLoad() throws Exception
//		{
//			this.setUpLoadTest();
//			
//			String baseName = "org/pixory/pxfoundation/load-test";
//			Locale locale = Locale.CANADA_FRENCH;
//			ClassLoader loader = this.getClass().getClassLoader();
//	
//			Object[] args = new Object[] { baseName, locale, loader };
//	
//			PXStringBundle bundle = (PXStringBundle)
//	 PXObjectUtility.invokeTargetMethod(
//				"loadBundle",
//				args,
//				PXStringBundle.class);
//			
//			LOG.debug( "loaded bundle: " + bundle);
//			// "loadBundle" returns PXStringBundle.NOT_FOUND_BUNDLE, not null, when
//			// it fails to find a bundle
//			assertEquals(Locale.CANADA_FRENCH, bundle.getLocale());
//			assertNull(bundle.getParent());
//			assertEquals("value_fr_CA_0", bundle.getString("key_0") );
//			assertEquals("value_fr_CA_1", bundle.getString("key_1") );
//			
//			// try a null locale
//			args[1] = null;
//			
//			bundle = (PXStringBundle) PXObjectUtility.invokeTargetMethod(
//				"loadBundle",
//				args,
//				PXStringBundle.class);
//			
//			LOG.debug( "loaded bundle: " + bundle);
//			
//			assertNull(bundle.getLocale());
//			assertEquals("value_1", bundle.getString("key_1") );
//			
//			this.tearDownLoadTest();
//		}
		
		public void testCacheKey() throws Exception
		{
			Locale locale = Locale.CANADA_FRENCH;
			String baseName = "test";
			Object[] arguments = new Object[3];
	
			arguments[0] = baseName;
			arguments[1] = locale;
			arguments[2] = this.getClass().getClassLoader();
	
			String key = (String) PXObjectUtility.invokeTargetMethod(
				"getBundleCacheKey",
				arguments,
				PXStringBundle.class);
	
			LOG.debug( "key: " + key);
			LOG.debug( "key length: " + key.length() );
		
			assertTrue(key.matches("^test\\|fr_CA\\|(\\d{7}|\\d{8})") );
			arguments[1] = null;
			
			key = (String) PXObjectUtility.invokeTargetMethod(
				"getBundleCacheKey",
				arguments,
				PXStringBundle.class);
	
			LOG.debug( "key: " + key);
			
			assertTrue(key.matches("^test\\|(\\d{7}|\\d{8})") );
			
		}
		
//	public void testCreateLocaleHierarchy() throws Exception
//	{
//		Locale startLocale = new Locale( "fr", "CA", "quebecoise");
//		Object[] args = { startLocale };
//		List createdLocales = (List) PXObjectUtility.invokeTargetMethod(
//			"createLocaleHierarcy",
//			args,
//			PXStringBundle.class);
//
//		assertNotNull( createdLocales);
//
//		Iterator localeIterator = createdLocales.iterator();
//		while (localeIterator.hasNext())
//		{
//			Locale locale = (Locale) localeIterator.next();
//
//			LOG.debug( "locale: " + locale);
//		}
//
//		Locale defaultLocale = Locale.getDefault();
//
//		assertTrue( createdLocales.contains( Locale.CANADA_FRENCH));
//		assertTrue( createdLocales.contains( Locale.FRENCH));
//		assertTrue( createdLocales.contains( defaultLocale));
//
//		assertNull( PXListUtility.getLast( createdLocales));
//	}
//		
//		public void testResourceFileNamm() throws Exception
//		{
//			Locale startLocale = new Locale( "fr", "CA", "quebecoise");
//			String baseName = "org.pixory.pxfoundation.test";
//			Object[] args = new Object[] { baseName, startLocale };
//	
//			String resourceFileName = (String) PXObjectUtility.invokeTargetMethod(
//				"getResourceFileName",
//				args,
//				PXStringBundle.class);
//	
//			assertNotNull( resourceFileName);
//			assertEquals(
//				"org.pixory.pxfoundation.test_fr_CA_quebecoise.properties.xml",
//				resourceFileName);
//	
//		}
}