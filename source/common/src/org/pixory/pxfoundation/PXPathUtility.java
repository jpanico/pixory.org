// $Id: PXPathUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.File;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A set of convenience methods for manipulating abstract paths. N.B. the paths
 * here are abstract, not necessarily just filesystem paths, unless indicated
 * otherwise by the method name. A path is basically just any sequence of
 * strings that are separated by some String 'separator'. If no separator is
 * provided, defaults to file.separator
 */
public class PXPathUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXPathUtility.class);

	public static final char FILE_NAME_EXTENSION_SEPARATOR_CHAR = '.';
	public static final String FILE_NAME_EXTENSION_SEPARATOR = ".";
	public static final String DEFAULT_SEPARATOR = File.separator;

	private PXPathUtility()
	{
	}

	public static String pathByAppendingPathComponent(
		String path,
		String component,
		String pathSeparator)
	{
		String pathByAppending = path;

		if (pathSeparator != null)
		{
			if (component != null)
			{
				if (pathByAppending != null)
				{
					if (pathByAppending.length() > 0)
					{
						pathByAppending += pathSeparator;
					}
					pathByAppending += component;
				}
				else
				{
					pathByAppending = component;
				}
			}
		}
		else
		{
			throw new IllegalArgumentException( "PXPathUtility.pathByAppending "
				+ "does not accept null 'pathSeparator'");
		}
		return pathByAppending;
	}

	public static String pathByNormalizingSeparators(String path)
	{
		String pathByNormalizing = null;

		if (path != null)
		{
			char aTargetSeparator = '\\';
			if (File.separatorChar == aTargetSeparator)
			{
				aTargetSeparator = '/';
			}
			pathByNormalizing = path.replace( aTargetSeparator, File.separatorChar);

		}
		return pathByNormalizing;
	}

	/**
	 * This convenience method calls
	 * pathByAppendingPathComponent(...,...,DEFAULT_SEPARATOR)
	 */
	public static String pathByAppendingPathComponent(
		String path,
		String component)
	{
		return pathByAppendingPathComponent( path, component, File.separator);
	}

	/**
	 * This method returns an Array of Strings containing the modified pathString
	 * (first) as well as the removed component (second).
	 *  
	 */
	public static String[] pathAndComponentByRemovingLastComponent(
		String path,
		String pathSeparator)
	{
		String pathByRemoving = null;
		String lastComponent = null;

		if (pathSeparator != null)
		{
			if (path != null)
			{
				int aSeparatorIndex = path.lastIndexOf( pathSeparator);
				if (aSeparatorIndex > -1)
				{
					pathByRemoving = path.substring( 0, aSeparatorIndex);
					if (aSeparatorIndex < (path.length() - 1))
					{
						lastComponent = path.substring(
							aSeparatorIndex + 1,
							path.length());
					}
				}
			}
		}
		else
		{
			throw new IllegalArgumentException(
				"PXPathUtility.pathAndComponentByRemovingLastComponent "
					+ "does not accept null 'pathSeparator'");
		}

		String[] pathAndComponent = new String[2];

		pathAndComponent[0] = pathByRemoving;
		pathAndComponent[1] = lastComponent;

		return pathAndComponent;
	}

	/**
	 * This method returns the modified pathString
	 */
	public static String pathByRemovingLastPathComponent(
		String path,
		String pathSeparator)
	{
		String pathByRemoving = null;

		String[] pathAndComponent = PXPathUtility.pathAndComponentByRemovingLastComponent(
			path,
			pathSeparator);

		if (pathAndComponent != null)
		{
			pathByRemoving = pathAndComponent[0];
		}

		return pathByRemoving;
	}

	/**
	 * This convenience method calls
	 * pathByRemovingLastPathComponent(...,DEFAULT_PATH_SEPARATOR)
	 */
	public static String pathByRemovingLastPathComponent(String path)
	{
		return pathByRemovingLastPathComponent( path, DEFAULT_SEPARATOR);
	}

	public static String pathByReplacingLastPathComponent(
		String path,
		String replacementComponent,
		String pathSeparator)
	{
		String pathByReplacing = null;

		if (pathSeparator != null)
		{
			if (path != null)
			{
				pathByReplacing = pathByRemovingLastPathComponent(
					path,
					pathSeparator);
				if (pathByReplacing != null)
				{
					pathByReplacing = pathByAppendingPathComponent(
						pathByReplacing,
						replacementComponent,
						pathSeparator);
				}
				else
				{
					pathByReplacing = replacementComponent;
				}
			}
		}
		else
		{
			throw new IllegalArgumentException(
				"PXPathUtility.pathByReplacingLastPathComponent "
					+ "does not accept null 'pathSeparator'");
		}
		return pathByReplacing;
	}

	/**
	 * This convenience method calls
	 * pathByReplacingLastPathComponent(...,...,DEFAULT_SEPARATOR)
	 */
	public static String pathByReplacingLastPathComponent(
		String path,
		String replacementComponent)
	{
		return pathByReplacingLastPathComponent(
			path,
			replacementComponent,
			DEFAULT_SEPARATOR);
	}

	public static String lastPathComponent(String path, String pathSeparator)
	{
		String lastPathComponent = null;

		if (pathSeparator != null)
		{
			if (path != null)
			{
				String[] someComponents = PXStringUtility.tokens(
					path,
					pathSeparator);
				if ((someComponents != null) && (someComponents.length > 0))
				{
					lastPathComponent = someComponents[someComponents.length - 1];
				}
			}
		}
		else
		{
			throw new IllegalArgumentException( "PXPathUtility.lastPathComponent "
				+ "does not accept null 'pathSeparator'");
		}
		return lastPathComponent;
	}

	/**
	 * This convenience method calls lastPathComponent(...,DEFAULT_SEPARATOR)
	 */
	public static String lastPathComponent(String path)
	{
		return lastPathComponent( path, DEFAULT_SEPARATOR);
	}

	/**
	 * last path component, stripped of any extension
	 */
	public static String filePathBaseName(String path)
	{
		String pathBaseName = null;
		if (path != null)
		{
			pathBaseName = lastPathComponent( path);
			if (pathBaseName != null)
			{
				int aSeparatorIndex = pathBaseName.lastIndexOf( FILE_NAME_EXTENSION_SEPARATOR_CHAR);
				if (aSeparatorIndex > 0)
				{
					pathBaseName = pathBaseName.substring( 0, aSeparatorIndex);
				}
			}
		}
		return pathBaseName;
	}

	/**
	 * file extension (the stuff after the dot)
	 */
	public static String filePathExtension(String path_)
	{
		String pathExtension = null;
		if (path_ != null)
		{
			int separatorIndex = path_.lastIndexOf( FILE_NAME_EXTENSION_SEPARATOR_CHAR);
			if ((separatorIndex >= 0) && (separatorIndex < (path_.length() - 1)))
			{
				pathExtension = path_.substring( separatorIndex + 1, path_.length());
			}
		}
		return pathExtension;
	}
}