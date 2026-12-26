// $Id: PXConfigurationTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXConfigurationTestCase extends TestCase implements
	SZNotification.Observer
{
	private static final Log LOG = LogFactory.getLog( PXConfigurationTestCase.class);

	private boolean _configurationChanged;

	public PXConfigurationTestCase(String name)
	{
		super( name);
	}

	/**
	 * @see org.pixory.pxfoundation.SZNotification.Observer#notify(SZNotification)
	 */
	public void notify(SZNotification aNotification)
	{
		if (aNotification.name().equals(
			PXConfiguration.NOTIFICATION_NAME_DID_CHANGE))
		{
			this.setConfigurationChanged( true);
		}
	}

	public void testChangeListener()
	{
		this.setConfigurationChanged( false);
		SZNotification.Center.defaultCenter().addObserver(
			this,
			PXConfiguration.NOTIFICATION_NAME_DID_CHANGE,
			null);

		String aKeyPath = "_test_._test_._testkey_";
		String aValue = "_value_";

		PXConfiguration.putString( aKeyPath, aValue, null, null);
		assertEquals( true, this.getConfigurationChanged());

		this.setConfigurationChanged( false);

		SZNotification.Center.defaultCenter().removeObserver(
			this,
			PXConfiguration.NOTIFICATION_NAME_DID_CHANGE,
			null);
		PXConfiguration.putString( aKeyPath, aValue, null, null);
		assertEquals( false, this.getConfigurationChanged());
	}

	public void testConfigurationStrings()
	{
		String aKeyPath = "_test_._test_._testKey_";
		String aUser = null;
		String aDomain = null;
		String aDefault = null;

		String aResult = PXConfiguration.getString(
			aKeyPath,
			aUser,
			aDomain,
			aDefault);
		assertNull( aResult);

		aDefault = "_value_";
		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, aDefault);
		assertEquals( aDefault, aResult);

		aKeyPath = null;
		try
		{
			aResult = PXConfiguration.getString(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "test<test>test.com";
		try
		{
			aResult = PXConfiguration.getString(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "_test_._test_._testkey_";
		aUser = "petite.abeille";
		try
		{
			aResult = PXConfiguration.getString(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aUser = null;
		String aValue = "_value_";
		aKeyPath = "_test_._test_._testkey_";
		PXConfiguration.putString( aKeyPath, aValue, aUser, aDomain);

		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, null);
		assertEquals( aValue, aResult);

		aKeyPath = "_test_._test_";
		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, null);
		assertNull( aResult);

		PXConfiguration.remove( aKeyPath, aUser, aDomain);
		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, null);
		assertNull( aResult);

		aKeyPath = "_test_._test_._testkey_";
		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, null);
		assertEquals( aValue, aResult);

		PXConfiguration.remove( aKeyPath, null, aDomain);
		aResult = PXConfiguration.getString( aKeyPath, aUser, aDomain, null);
		assertNull( aResult);

		String aKey = "_test_";
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);

		aValue = "_value0_";
		aUser = null;
		PXConfiguration.putString( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertEquals( aValue, aResult);

		PXConfiguration.remove( String.class, aKey, null, aDomain);
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);

		aKey = "_test_";
		aUser = "reimer";
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);

		aValue = "_value0_";
		PXConfiguration.putString( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertEquals( aValue, aResult);

		PXConfiguration.remove( String.class, aKey, aUser, aDomain);
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);

		aDomain = "pixory";
		PXConfiguration.putString( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			null,
			null);
		assertNull( aResult);

		aUser = "joe";
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);

		aUser = "reimer";
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertEquals( aValue, aResult);

		aDomain = "hello.world";
		try
		{
			aResult = PXConfiguration.getString(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aDomain = "pixory";
		PXConfiguration.remove( String.class, aKey, aUser, aDomain);
		aResult = PXConfiguration.getString(
			String.class,
			aKey,
			aUser,
			aDomain,
			null);
		assertNull( aResult);
	}

	public void testConfigurationBooleans()
	{
		String aKeyPath = "_test_._test_._testKey_";
		String aUser = null;
		String aDomain = null;
		boolean aDefault = false;

		boolean aResult = PXConfiguration.getBoolean(
			aKeyPath,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aDefault == aResult);

		aDefault = true;
		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aDefault == aResult);

		aKeyPath = null;
		try
		{
			aResult = PXConfiguration.getBoolean(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "test<test>test.com";
		try
		{
			aResult = PXConfiguration.getBoolean(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "_test_._test_._testkey_";
		aUser = "petite.abeille";
		try
		{
			aResult = PXConfiguration.getBoolean(
				aKeyPath,
				aUser,
				aDomain,
				aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aUser = null;
		boolean aValue = true;
		aKeyPath = "_test_._test_._testkey_";
		PXConfiguration.putBoolean( aKeyPath, aValue, aUser, aDomain);

		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, false);
		assertTrue( aValue == aResult);

		aKeyPath = "_test_._test_";
		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, false);
		assertTrue( aResult == false);

		PXConfiguration.remove( aKeyPath, null, aDomain);
		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, false);
		assertTrue( aResult == false);

		aKeyPath = "_test_._test_._testkey_";
		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, false);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( aKeyPath, null, aDomain);
		aResult = PXConfiguration.getBoolean( aKeyPath, aUser, aDomain, false);
		assertTrue( aResult == false);

		String aKey = "_test_";
		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aResult == false);

		aValue = true;
		aUser = null;
		PXConfiguration.putBoolean( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( String.class, aKey, null, aDomain);
		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aResult == false);

		aKey = "_test_";
		aUser = "reimer";
		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aResult == false);

		aValue = true;
		PXConfiguration.putBoolean( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( String.class, aKey, aUser, aDomain);
		aResult = PXConfiguration.getBoolean(
			String.class,
			aKey,
			aUser,
			aDomain,
			false);
		assertTrue( aResult == false);

	}

	public void testConfigurationInts()
	{
		String aKeyPath = "_test_._test_._testKey_";
		String aUser = null;
		String aDomain = null;
		int aDefault = -1;

		int aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aDefault == aResult);

		aDefault = 1;
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aDefault == aResult);

		aKeyPath = null;
		try
		{
			aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "test<test>test.com";
		try
		{
			aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aKeyPath = "_test_._test_._testkey_";
		aUser = "petite.abeille";
		try
		{
			aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		aUser = null;
		int aValue = 256;
		aKeyPath = "_test_._test_._testkey_";
		PXConfiguration.putInt( aKeyPath, aValue, aUser, aDomain);

		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aValue == aResult);

		aKeyPath = "_test_._test_";
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aResult == aDefault);

		PXConfiguration.remove( aKeyPath, null, aDomain);
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aResult == aDefault);

		aKeyPath = "_test_._test_._testkey_";
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( aKeyPath, null, aDomain);
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aResult == aDefault);

		String aKey = "_test_";
		aResult = PXConfiguration.getInt( aKeyPath, aUser, aDomain, aDefault);
		assertTrue( aResult == aDefault);

		aValue = 16;
		aUser = null;
		PXConfiguration.putInt( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( String.class, aKey, null, aDomain);
		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aResult == aDefault);

		aKey = "_test_";
		aUser = "reimer";
		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aResult == aDefault);

		aValue = 8;
		PXConfiguration.putInt( String.class, aKey, aValue, aUser, aDomain);

		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			null,
			aDomain,
			aDefault);
		assertTrue( aResult == aDefault);

		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aValue == aResult);

		PXConfiguration.remove( String.class, aKey, aUser, aDomain);
		aResult = PXConfiguration.getInt(
			String.class,
			aKey,
			aUser,
			aDomain,
			aDefault);
		assertTrue( aResult == aDefault);

	}

	private boolean getConfigurationChanged()
	{
		return _configurationChanged;
	}

	private void setConfigurationChanged(boolean configurationChanged)
	{
		_configurationChanged = configurationChanged;
	}

}