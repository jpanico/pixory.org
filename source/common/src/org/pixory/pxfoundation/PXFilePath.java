// $Id: PXFilePath.java,v 1.3 2005/01/15 01:42:08 jpanico Exp $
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
import java.io.FileFilter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.SystemUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Normalizes filesystem paths to Unix like paths: singly rooted at /, and
 * forward-slash as path separator. Some hacks to make things work properly on
 * Win32.
 */
public final class PXFilePath extends Object implements Serializable
{
	private static final Log LOG = LogFactory.getLog( PXFilePath.class);

	/**
	 * The separator that all output paths will use
	 */
	public static final String PATH_ELEMENT_SEPARATOR = "/";
	private static final String SYSTEM_PATH_ELEMENT_SEPARATOR = File.separator;
	private static final String CURRENT_DIRECTORY_PROPERTY_KEY = "user.dir";

	private ArrayList _pathElements;

	private transient File _file;

	public static PXFilePath getCurrentFilePath()
	{
		PXFilePath getCurrentFilePath = null;
		String aCurrentPathString = System.getProperty( CURRENT_DIRECTORY_PROPERTY_KEY);

		if (aCurrentPathString != null)
		{
			getCurrentFilePath = new PXFilePath( aCurrentPathString);
		}
		return getCurrentFilePath;
	}

	/**
	 * @param path
	 *           must be an absolute system dependent path, the type returned by
	 *           File.getAbsolutePath
	 */
	public PXFilePath(String path)
	{
		List somePathElements = null;

		if (path != null)
		{
			if ((!SystemUtils.IS_OS_WINDOWS) && path.equals( File.separator))
			{
				somePathElements = new ArrayList();
				somePathElements.add( File.separator);
			}
			else
			{
				somePathElements = PXStringUtility.tokenList(
					path,
					SYSTEM_PATH_ELEMENT_SEPARATOR);
			}
		}
		this.init( somePathElements);
	}

	public PXFilePath(File file)
	{
		this( file.getAbsolutePath());
	}

	public PXFilePath(List pathElements_)
	{
		if( (pathElements_ == null) || (pathElements_.isEmpty()) )
		{
			pathElements_ = new ArrayList();
			pathElements_.add(PATH_ELEMENT_SEPARATOR);
		}
		
		this.init( pathElements_);
	}

	/*
	 * designated initializer-- all constructors use this primitive
	 */
	private void init(List pathElements)
	{
		if ((pathElements != null) && (pathElements.size() > 0))
		{
			_pathElements = new ArrayList( pathElements);

			if (!_pathElements.get( 0).equals( PATH_ELEMENT_SEPARATOR))
			{
				if (_pathElements.get( 0).equals( SYSTEM_PATH_ELEMENT_SEPARATOR))
				{
					_pathElements.set( 0, PATH_ELEMENT_SEPARATOR);
				}
				else
				{
					_pathElements.add( 0, PATH_ELEMENT_SEPARATOR);
				}
			}
		}
		else
		{
			String aClassName = this.getClass().getName();
			throw new IllegalArgumentException( aClassName
				+ ".init does not accept null or empty arguments");
		}
	}

	public List getPathElements()
	{
		return _pathElements;
	}

	public String getLastPathElement()
	{
		String getLastPathElement = null;
		List someElements = this.getPathElements();

		if ((someElements != null) && (someElements.size() > 0))
		{
			getLastPathElement = (String) someElements.get( someElements.size() - 1);
		}

		return getLastPathElement;
	}

	/**
	 * 
	 * @return List of path elements that represent the difference between target
	 *         and receiver
	 * 
	 * @throws IllegalArgumentException
	 *            if one of the paths (target or receiver) is not an ancerstor of
	 *            the other
	 */
	public List getDifference(PXFilePath target)
	{
		List getDifference = null;
		List aReceiverList = this.getPathElements();
		List aTargetList = null;

		if (target != null)
		{
			aTargetList = target.getPathElements();
		}

		try
		{
			getDifference = PXListUtility.getDifference(
				aReceiverList,
				aTargetList);
		}
		catch (IllegalArgumentException e)
		{
			String aMessage = "One path must be an ancestor of the other";
			throw new IllegalArgumentException( aMessage);
		}

		return getDifference;
	}

	public String getPath()
	{
		String getPath = null;
		if (_pathElements != null)
		{
			if (_pathElements.size() > 1)
			{
				List aSublist = _pathElements.subList( 1, _pathElements.size());
				String aPath = PXStringUtility.stringByJoiningTokens(
					aSublist,
					PATH_ELEMENT_SEPARATOR);

				getPath = PATH_ELEMENT_SEPARATOR + aPath;
				// holy heinous hax Batman!
				if ((_pathElements.size() == 2) && ( SystemUtils.IS_OS_WINDOWS))
				{
					getPath = getPath + PATH_ELEMENT_SEPARATOR;
				}
			}
			else
			{
				getPath = (String) _pathElements.get( 0);
			}
		}
		return getPath;
	}

	public File getFile()
	{
		if (_file == null)
		{
			String thePath = this.getPath();
			if (thePath != null)
			{
				_file = new File( thePath);
			}
		}
		return _file;
	}

	public boolean isRoot()
	{
		boolean isRoot = false;
		String thePath = this.getPath();

		if ((thePath != null) && (thePath.equals( PATH_ELEMENT_SEPARATOR)))
		{
			isRoot = true;
		}
		return isRoot;
	}

	/**
	 * @return true if target_ is a subpath of the receiver, or in other words
	 * the receiver's path starts with target_ path. The comparison is based on 
	 * nominal paths, not conversion to canonical paths.
	 */
	public boolean isSubPath(PXFilePath target_)
	{
		boolean isSubPath = false;

		if (target_ != null)
		{
			String receiverPath = this.getPath();
			String targetPath = target_.getPath();

			if ((receiverPath != null) && (targetPath != null)
				&& (receiverPath.startsWith( targetPath)))
			{
				isSubPath = true;
			}
		}
		return isSubPath;
	}

	/**
	 * @return a new PXFilePath that represents the parent path of the receiver
	 */
	public PXFilePath getParent()
	{
		PXFilePath getParent = null;
		File aFile = this.getFile();

		if (aFile != null)
		{
			File aParentFile = aFile.getParentFile();
			if (aParentFile != null)
			{
				getParent = new PXFilePath( aParentFile);
			}
		}
		return getParent;
	}

	/**
	 * Lists fileNames in receiver Directory; Uses provided FileFilter for
	 * definition of 'file'
	 */
	public String[] listFileNames(FileFilter filter)
	{
		String[] listFileNames = null;
		File theDirectory = this.getFile();

		if (theDirectory != null)
		{
			if ((!this.isRoot()) || (!SystemUtils.IS_OS_WINDOWS))
			{
				if ((theDirectory.exists()) && (theDirectory.isDirectory()))
				{
					File[] someFiles = theDirectory.listFiles( filter);
					if (someFiles != null)
					{
						listFileNames = new String[someFiles.length];
						for (int i = 0; i < someFiles.length; i++)
						{
							listFileNames[i] = someFiles[i].getName();
						}
					}
				}
			}
			else
			{
				File[] someRoots = File.listRoots();
				if (someRoots != null)
				{
					ArrayList someFileNames = new ArrayList( someRoots.length);
					for (int i = 0; i < someRoots.length; i++)
					{
						if ((filter == null) || (filter.accept( someRoots[i])))
						{
							String aRootName = someRoots[i].getPath();
							if (aRootName != null)
							{
								aRootName = aRootName.substring(
									0,
									aRootName.length() - 1);
							}
							someFileNames.add( aRootName);
						}
					}
					listFileNames = (String[]) someFileNames.toArray( new String[someFileNames.size()]);
				}
			}

		}
		return listFileNames;
	}

	public boolean isAcceptedBy(FileFilter fileFilter)
	{
		boolean isAccepted = false;
		File aFile = this.getFile();

		if ((aFile != null) && (fileFilter != null)
			&& (fileFilter.accept( aFile)))
		{
			isAccepted = true;
		}
		return isAccepted;
	}

	/* this is the absolute path */
	public String getNativePath()
	{
		String getNativePath = null;
		File theFile = this.getFile();

		if (theFile != null)
		{
			getNativePath = theFile.getAbsolutePath();
		}
		return getNativePath;
	}

	/**
	 * @return a new PXFilePath whose pathElements are the receiver's path
	 * elements + the pathElements in the argument
	 */
	public PXFilePath pathByAppendingPathElements(List pathElements)
	{
		PXFilePath pathByAppending = this;

		if (pathElements != null)
		{
			List someNewElements = new ArrayList();
			List someReceiverElements = this.getPathElements();

			if (someReceiverElements != null)
			{
				someNewElements.addAll( someReceiverElements);
			}

			someNewElements.addAll( pathElements);

			pathByAppending = new PXFilePath( someNewElements);
		}
		return pathByAppending;
	}

	public PXFilePath pathByAppendingPathElement(String element_)
	{
		PXFilePath pathByAppending = this;
		
		if( element_ != null)
		{
			List elementsToAppend = new ArrayList();
			
			elementsToAppend.add( element_);
			
			pathByAppending = this.pathByAppendingPathElements(elementsToAppend);
		}
		return pathByAppending;
	}
	
	/**
	 * @return a new PXFilePath
	 */
	public PXFilePath pathByRemovingLastPathElement()
	{
		return this.pathByTruncatingPathElements(1);
	}

	/**
	 * @return a new PXFilePath formed by removing extent_ path elements
	 * from the receiver
	 */
	public PXFilePath pathByTruncatingPathElements(int extent_)
	{
		List receiverElements = this.getPathElements();
		int receiverSize = receiverElements.size();
		int newSize = receiverSize - extent_;
		
		// any PXFilePath must contain at least 1 element, because of this
		// constraint checking in the init()
		Validate.isTrue(newSize > 0);
		
		// create new Collection to be independent of old one
		List newElements = new ArrayList(receiverElements);
		
		newElements = newElements.subList(0, newSize);

		return new PXFilePath( newElements);
	}
	/**
	 * @return a new PXFilePath
	 */
	public PXFilePath pathByReplacingLastPathElement(String lastElement_)
	{
		List currentElements = this.getPathElements();
		List newElements = null;
		
		if( currentElements != null)
		{
			newElements = new ArrayList(currentElements);
		}
		
		if ( (newElements != null) && (newElements.size() > 0) )
		{
			newElements.remove(newElements.size() -1);
			newElements.add(lastElement_);
		}

		return new PXFilePath(newElements);
	}
	
	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXFilePath)
		{
			PXFilePath aPath = (PXFilePath) object;
			List somePathElements = aPath.getPathElements();

			equals = (_pathElements == null ? somePathElements == null
				: _pathElements.equals( somePathElements));
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		if (_pathElements != null)
		{
			for (int i = 0; i < _pathElements.size(); i++)
			{
				String anElement = (String) _pathElements.get( i);
				hashCode = 37 * hashCode
					+ (anElement == null ? 0 : anElement.hashCode());
			}
		}

		return hashCode;
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( "PXFilePath@");
		aBuffer.append( Integer.toHexString( hashCode()));

		aBuffer.append( "[path=");
		aBuffer.append( this.getPath());

		aBuffer.append( ']');

		return aBuffer.toString();
	}

}