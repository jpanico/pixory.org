// $Id: PXTemplateTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
import java.util.HashMap;
import java.util.Map;

import junit.framework.TestCase;

import org.apache.commons.lang.ClassUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXTemplateTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXTemplateTestCase.class);

	public PXTemplateTestCase(String name)
	{
		super( name);
	}
	
	public void testSubstitute() throws Exception
	{
		File currentDir = PXFileUtility.getCurrentDirectory();
		File testDataDir = new File(
			currentDir,
			PXFoundationTestSuite.TEST_DATA_DIR_NAME);
		String templateName = ClassUtils.getShortClassName( PXTemplateTestCase.class)
			+ ".html";
		File templateFile = new File( testDataDir, templateName);
		String template = PXFileUtility.readContentsAsString( templateFile);

		// LOG.debug( "template: " + template);

		Map substitutionMap = new HashMap();

		substitutionMap.put("key0", "value0");
		substitutionMap.put("key1", Boolean.TRUE);
		substitutionMap.put("key2", "value2");
		substitutionMap.put("key3", "value3");
		
		String result = PXTemplate.substituteInTemplate( template, substitutionMap);
		
		assertTrue(StringUtils.contains(result, "[value0]"));
		assertTrue(StringUtils.contains(result, "[value2]"));
		assertTrue(StringUtils.contains(result, "[value3]"));
		assertTrue(! StringUtils.contains(result, "key1"));
		assertTrue( StringUtils.containsNone(result, new char[] { '{', '}' } ));
		assertEquals(2, StringUtils.countMatches(result, "[]"));
		
		substitutionMap.put("key1", Boolean.FALSE);
		result = PXTemplate.substituteInTemplate( template, substitutionMap);
		
		LOG.debug( "result: " + result);
		assertTrue( StringUtils.contains( result, "[value0]"));
		assertTrue( ! StringUtils.contains( result, "[value2]"));
		assertTrue( StringUtils.contains( result, "[value3]"));
		assertTrue( !StringUtils.contains( result, "key1"));
		assertTrue( StringUtils.containsNone( result, new char[] { '{', '}' }));
		assertEquals( 1, StringUtils.countMatches( result, "[]"));
		
		template = template.replace('{', '(').replace('}', ')');
		result = PXTemplate.substituteInTemplate( template, substitutionMap);

		assertEquals( template, result);
		
		substitutionMap.put("key1", Boolean.TRUE);
		result = PXTemplate.substituteInTemplate( template, substitutionMap);
		
		assertEquals( template, result);
	}
	
}