// $Id: PXTestSuite.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
package org.pixory.pxfoundation;

import junit.framework.Protectable;
import junit.framework.TestResult;
import junit.framework.TestSuite;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * I'm baffled why this isn't in JUnit to begin with; adds setup and teardown
 * for whole suite
 */
public class PXTestSuite extends TestSuite
{
	private static final Log LOG = LogFactory.getLog( PXTestSuite.class);

	public PXTestSuite(String name)
	{
		super( name);
	}

	public void run(TestResult result)
	{
		PXSuiteRunner aSuiteRunner = new PXSuiteRunner( this, result);

		result.runProtected( this, aSuiteRunner);
	}

	public void runBare(TestResult result) throws Throwable
	{

		setUp();
		try
		{
			super.run( result);
		}
		finally
		{
			tearDown();
		}
	}

	protected void setUp() throws java.lang.Exception
	{
	}

	protected void tearDown() throws java.lang.Exception
	{
	}

	public static class PXSuiteRunner extends Object implements Protectable
	{
		private static final Log LOG = LogFactory.getLog( PXSuiteRunner.class);

		private PXTestSuite _suite;
		private TestResult _testResult;

		private PXSuiteRunner(PXTestSuite suite, TestResult testResult)
		{
			_suite = suite;
			_testResult = testResult;
		}

		public void protect() throws Throwable
		{
			_suite.runBare( _testResult);
		}

	}
}