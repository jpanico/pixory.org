// $Id: PXFoundationTestSuite.java,v 1.3 2005/01/14 21:49:50 jpanico Exp $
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

import junit.framework.Test;
import junit.framework.TestSuite;

import org.pixory.pxfoundation.concurrent.PXLockManagerTestCase;
import org.pixory.pxfoundation.concurrent.PXPoolTestCase;
import org.pixory.pxfoundation.concurrent.PXSemaphoreTestCase;

public class PXFoundationTestSuite extends TestSuite
{
	public static final String TEST_DATA_DIR_NAME = "test.data";

	public PXFoundationTestSuite(String name)
	{
		super( name);
	}

	public static Test suite()
	{
		PXLogConfiguration.configure();
		
		TestSuite suite = new TestSuite();
		
		suite.addTestSuite( PXTemplateTestCase.class);
		suite.addTestSuite( PXResourceLocatorTestCase.class);
		suite.addTestSuite( PXStringBundleTestCase.class);
		suite.addTestSuite( PXXmlPropertiesTestCase.class);
		suite.addTestSuite( PXConfigurationTestCase.class);
		suite.addTest( new PXFileUtilityTestCase());
		suite.addTestSuite( PXObjectUtilityTestCase.class);
		suite.addTest( new PXPathUtilityTestCase());
		suite.addTestSuite( PXStringUtilityTestCase.class);
		suite.addTestSuite( PXArrayUtilityTestCase.class);
		suite.addTestSuite( PXFilePathTestCase.class);
		suite.addTestSuite( PXCipherTestCase.class);
		suite.addTestSuite( PXStreamUtilityTestCase.class);
		suite.addTestSuite( SZNotificationTestCase.class);
		suite.addTestSuite( PXExtensionFileFilterTestCase.class);
		suite.addTestSuite( PXCacheMapTestCase.class);
		suite.addTestSuite( PXFixedDepthListTestCase.class);
		suite.addTestSuite( PXRationalTestCase.class);
		suite.addTestSuite( PXDateUtilityTestCase.class);
		suite.addTestSuite( SZRuntimeTestCase.class);
		suite.addTestSuite( SZPrivilegedTestCase.class);
		suite.addTestSuite( SZKeyValueTestCase.class);
		suite.addTestSuite( PXKeyValueUtilityTestCase.class);
		suite.addTestSuite( PXRegexFilenameFilterTestCase.class);
		suite.addTestSuite( PXZipTestCase.class);
		suite.addTestSuite( PXJobTestCase.class);
		suite.addTestSuite( PXComparableUtilityTestCase.class);
		suite.addTestSuite( SZQualifierTestCase.class);
		suite.addTestSuite( PXIntegerIteratorTestCase.class);
		suite.addTestSuite( PXPasswordGeneratorTestCase.class);
		suite.addTestSuite( PXListUtilityTestCase.class);
		suite.addTestSuite( PXBooleanUtilityTestCase.class);

		suite.addTestSuite( PXLockManagerTestCase.class);
		suite.addTestSuite( PXSemaphoreTestCase.class);
		suite.addTestSuite( PXPoolTestCase.class);

		return suite;
	}

}