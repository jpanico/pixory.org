// $Id: PXLogConfiguration.java,v 1.2 2005/02/05 02:29:36 jpanico Exp $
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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.lang.ClassUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.log4j.xml.DOMConfigurator;

public class PXLogConfiguration extends Object
{
	/**
	 * upon config load, this System property gets set. It can be used in the
	 * log4j config file variable substitution scheme
	 */
	public static final String CONFIGURATION_DIR_PROPERTY_KEY = "log4j.config.dir";
	public static final String CONFIGURATION_DIR_NAME = "log";
	public static final String CONFIGURATION_FILE_NAME = "log.configuration.xml";

	private static final String SHORT_CLASS_NAME = ClassUtils.getShortClassName(PXLogConfiguration.class);
	
	/**
	 * these are used for internal logging, not the ultimate commons logging
	 */
	private static final String INTERNAL_LEVEL_INFO = "INFO";
	private static final String INTERNAL_LEVEL_ERROR = "ERROR";

	private static List _configurationSearchPath;
	private static String _configurationPath;
	private static boolean _isConfigured;

	private PXLogConfiguration()
	{
	}

	/**
	 * removes configuration information so that next loggin invocation will
	 * cause a reconfiguration
	 */
	public static synchronized void unconfigure()
	{
		_isConfigured = false;
		_configurationPath = null;
		_configurationSearchPath = null;
	}

	public static synchronized List configurationSearchPaths()
	{
		if (_configurationSearchPath == null)
		{
			_configurationSearchPath = new ArrayList( 3);

			String currentDir = PXFileUtility.getCurrentDirectoryPath();
			if (currentDir != null)
			{
				String aLocalConfigurationDir = PXPathUtility.pathByAppendingPathComponent(
					currentDir,
					CONFIGURATION_DIR_NAME);

				_configurationSearchPath.add( aLocalConfigurationDir);
			}

			String libraryAppDir = PXFileUtility.getApplicationLibraryDirectoryPath();

			if (libraryAppDir != null)
			{
				String aLibraryConfigurationDir = PXPathUtility.pathByAppendingPathComponent(
					libraryAppDir,
					CONFIGURATION_DIR_NAME);

				_configurationSearchPath.add( aLibraryConfigurationDir);
			}

			String homeDir = PXFileUtility.getHomeDirectoryPath();
			if (homeDir != null)
			{
				String aGlobalConfigurationDir = PXPathUtility.pathByAppendingPathComponent(
					homeDir,
					CONFIGURATION_DIR_NAME);

				_configurationSearchPath.add( aGlobalConfigurationDir);
			}
		}
		return _configurationSearchPath;
	}

	public static synchronized String configurationFilePath()
	{
		if (_configurationPath == null)
		{
			List searchPaths = configurationSearchPaths();

			if (searchPaths != null)
			{
				Iterator pathIterator = searchPaths.iterator();
				while (pathIterator.hasNext())
				{
					String path = (String) pathIterator.next();

					path = PXPathUtility.pathByAppendingPathComponent(
						path,
						CONFIGURATION_FILE_NAME);

					File configFile = new File( path);

					if (configFile.exists())
					{
						_configurationPath = path;
						break;
					}
				}
			}
			else
			{
				logInternal( "No configuration search paths found", INTERNAL_LEVEL_ERROR);
			}
		}

		return _configurationPath;
	}

	/**
	 * this method has no effect if it has already been configured (without subsequent
	 * unconfigure).
	 */
	public static void configure(String pixoryHome)
	{
		if (!_isConfigured)
		{
			String configurationPath = null;
			try
			{
				if ((pixoryHome != null) || (!pixoryHome.equals("")))
				{
					configurationPath = PXPathUtility.pathByAppendingPathComponent(
							pixoryHome,
							CONFIGURATION_DIR_NAME);
					configurationPath = PXPathUtility.pathByAppendingPathComponent(
							configurationPath,
							CONFIGURATION_FILE_NAME);
				}
				else
				{
				   configurationPath = configurationFilePath();
				}
				if (configurationPath != null)
				{
					logInternal(
						"Configured from file " + configurationPath,
						INTERNAL_LEVEL_INFO);

					String configDir = PXPathUtility.pathByRemovingLastPathComponent( configurationPath);

					System.setProperty( CONFIGURATION_DIR_PROPERTY_KEY, configDir);
					DOMConfigurator.configure( configurationPath);
				}
				else
				{
					logInternal(
						"No logging configuration file found, using default configuration",
						INTERNAL_LEVEL_INFO);
				}
			}
			catch (Exception e)
			{
				logInternal( e, INTERNAL_LEVEL_ERROR);
			}

			_isConfigured = true;
		}
	}

	public static void configure()
	{
		configure(null);
	}
	
	/**
	 * log messages about the LogConfiguration process; they're sent to
	 * System.out
	 */
	private static void logInternal(Object message_, String level_)
	{
		if ((message_ != null) && (level_ != null))
		{
			String messageString = message_.toString();

			if (message_ instanceof Throwable)
			{
				messageString = ExceptionUtils.getStackTrace( (Throwable) message_);
			}

			System.out.println( SHORT_CLASS_NAME + "." + level_ + " - "
				+ messageString);
		}
	}
}