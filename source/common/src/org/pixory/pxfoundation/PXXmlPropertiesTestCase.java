// $Id: PXXmlPropertiesTestCase.java,v 1.5 2004/11/20 16:14:19 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
package org.pixory.pxfoundation;

import java.io.File;
import java.io.FileInputStream;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * This class can read the XML based properties files from Java 5.
 * 
 * <!-- DTD for properties --> <!ELEMENT properties ( comment?, entry* ) >
 * <!ATTLIST properties version CDATA #FIXED "1.0"> <!ELEMENT comment (#PCDATA) >
 * <!ELEMENT entry (#PCDATA) > <!ATTLIST entry key CDATA #REQUIRED>
 */
public class PXXmlPropertiesTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXXmlPropertiesTestCase.class);

	private static final String PROPERTIES_TEST_FILE_NAME = "test.properties.xml";

	public PXXmlPropertiesTestCase(String name_)
	{
		super( name_);
	}

	public void testLoad() throws Exception
	{
		File testDataDir = new File( PXFoundationTestSuite.TEST_DATA_DIR_NAME);
		File testLoadFile = new File( testDataDir, PROPERTIES_TEST_FILE_NAME);
		FileInputStream testLoadInputStream = new FileInputStream( testLoadFile);
		PXXmlProperties properties = new PXXmlProperties();

		properties.loadFromXML( testLoadInputStream);

		assertEquals( "bar", properties.get( "foo"));
		assertEquals( "baz", properties.get( "fu"));
		assertNull( properties.get( "test"));

		//PXLog.log(this, "testLoad", "loaded properties: " + properties,
		// PXLog.DEBUG);
	}

}