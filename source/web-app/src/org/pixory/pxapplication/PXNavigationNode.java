// $Id: PXNavigationNode.java,v 1.7 2004/11/17 21:52:24 jpanico Exp $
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

package org.pixory.pxapplication;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxmodel.PXFileFilters;

/**
 * Nodes participate in 2 kinds of structures. They are nodes in the fixed,
 * static, PXNavigationTree. In that tree, they are addressable by a "navigation
 * tree path". They also participate in a "contextPath", which is derived from a
 * call-dependent context.
 */
public class PXNavigationNode extends Object
{
	private static final Log LOG = LogFactory.getLog( PXNavigationNode.class);

	public static final String PATH_SEPARATOR = ".";

	private String _name;
	private String _pageName;
	private String _labelKey;
	private PXNavigationNode _parent;
	private List _children;

	public PXNavigationNode(
		String name_,
		String labelKey_,
		String pageName_,
		PXNavigationNode parent_)
	{
		_name = name_;
		_labelKey = labelKey_;
		_pageName = pageName_;
		_parent = parent_;

		if (parent_ != null)
		{
			parent_.addChild( this);
		}
	}

	public String getName()
	{
		return _name;
	}

	public String getLabelKey()
	{
		return _labelKey;
	}

	public String getPageName()
	{
		return _pageName;
	}

	public PXNavigationNode getParent()
	{
		return _parent;
	}

	public List getChildren()
	{
		return _children;
	}

	public boolean hasChildren()
	{
		boolean hasChildren = false;

		if ((_children != null) && (_children.size() > 0))
		{
			hasChildren = true;
		}
		return hasChildren;
	}

	public PXNavigationNode getChild(int childIndex_)
	{
		PXNavigationNode getChild = null;

		if ((_children != null) && (childIndex_ >= 0)
			&& (childIndex_ < _children.size()))
		{
			getChild = (PXNavigationNode) _children.get( childIndex_);
		}
		return getChild;
	}

	public PXNavigationNode getChildNamed(String name_)
	{
		PXNavigationNode getChildNamed = null;
		if ((name_ != null) && (_children != null) && (_children.size() > 0))
		{
			Iterator childIterator = _children.iterator();
			while (childIterator.hasNext())
			{
				PXNavigationNode child = (PXNavigationNode) childIterator.next();
				if (name_.equals( child.getName()))
				{
					getChildNamed = child;
					break;
				}
			}
		}
		return getChildNamed;
	}

	public PXNavigationNode getChildLabelled(String label_, Locale locale_)
	{
		PXNavigationNode getChildLabelled = null;
		if ((label_ != null) && (_children != null) && (_children.size() > 0))
		{
			Iterator childIterator = _children.iterator();
			while (childIterator.hasNext())
			{
				PXNavigationNode child = (PXNavigationNode) childIterator.next();
				String childLabel = PXNavigationTree.getLabelForNode(
					child,
					locale_);

				if (StringUtils.equals( childLabel, label_))
				{
					getChildLabelled = child;
					break;
				}
			}
		}
		return getChildLabelled;
	}

	public void addChild(PXNavigationNode child_)
	{
		if (child_ != null)
		{
			if (_children == null)
			{
				_children = new ArrayList( 4);
			}
			_children.add( child_);
		}
	}

	public PXNavigationNode getRoot()
	{
		if (_parent == null)
		{
			return this;
		}
		else
		{
			return _parent.getRoot();
		}
	}

	/**
	 * the madness deepens
	 */
	public TopLevel getTopLevel()
	{
		if (this instanceof TopLevel)
		{
			return (TopLevel) this;
		}
		else
		{
			return _parent.getTopLevel();
		}
	}

	public String getNodePath()
	{
		if (_parent == null)
		{
			return _name;
		}
		else
		{
			return _parent.getNodePath() + PATH_SEPARATOR + _name;
		}
	}

	public PXNavigationNode getPeerNamed(String name_)
	{
		PXNavigationNode getPeerNamed = null;
		if (name_ != null)
		{
			PXNavigationNode parent = this.getParent();
			if (parent != null)
			{
				getPeerNamed = parent.getChildNamed( name_);
			}
		}
		return getPeerNamed;
	}

	public PXNavigationNode getPeerLabelled(String label_, Locale locale_)
	{
		PXNavigationNode getPeerLabelled = null;
		if (label_ != null)
		{
			PXNavigationNode parent = this.getParent();
			if (parent != null)
			{
				getPeerLabelled = parent.getChildLabelled( label_, locale_);
			}
		}
		return getPeerLabelled;
	}

	/**
	 * subclasses override this to handle targetPath traversal
	 */
	public boolean canHandleTargetPath(List targetPath)
	{
		return true;
	}

	/**
	 * These are the Nodes directly under the roots. Each one represents a root
	 * of a target path.
	 */
	public static class TopLevel extends PXNavigationNode
	{
		private static final Log LOG = LogFactory.getLog( TopLevel.class);

		private String _targetPathRoot;

		public TopLevel(
			String name_,
			String labelKey_,
			String pageName_,
			PXNavigationNode parent_,
			String targetPathRoot_)
		{
			super( name_, labelKey_, pageName_, parent_);

			_targetPathRoot = targetPathRoot_;
		}

		public String getTargetPathRoot()
		{
			return _targetPathRoot;
		}
	}

	/**
	 * Corresponds to the AlbumBrowser page; context here is PXFilePath
	 */
	public static class AlbumBrowser extends TopLevel
	{
		private static final Log LOG = LogFactory.getLog( AlbumBrowser.class);

		public AlbumBrowser(
			String name_,
			String labelKey_,
			String pageName_,
			PXNavigationNode parent_,
			String targetPathRoot_)
		{
			super( name_, labelKey_, pageName_, parent_, targetPathRoot_);
		}

		public boolean canHandleTargetPath(List targetPath_)
		{
			boolean canHandleTargetPath = false;
			PXFilePath absoluteFilePath = PXNavigator.getFilePathForTargetPath( targetPath_);

			LOG.debug( "targetPath: " + targetPath_);

			if (absoluteFilePath != null)
			{
				if (absoluteFilePath.isAcceptedBy( PXFileFilters.getPXDirectoryFileFilter()))
				{
					canHandleTargetPath = true;
				}
			}

			LOG.debug( "canHandleTargetPath: " + canHandleTargetPath);

			return canHandleTargetPath;
		}
	}

	/**
	 * corresponds to all of the Album oriented pages (e.g. Lightox, etc.)
	 */
	public static class Album extends PXNavigationNode
	{
		private static final Log LOG = LogFactory.getLog( Album.class);

		public Album(
			String name_,
			String labelKey_,
			String pageName_,
			PXNavigationNode parent_)
		{
			super( name_, labelKey_, pageName_, parent_);
		}

		public boolean canHandleTargetPath(List targetPath_)
		{
			boolean canHandleTargetPath = false;

			LOG.debug( "targetPath: " + targetPath_);

			PXFilePath absoluteFilePath = PXNavigator.getFilePathForTargetPath( targetPath_);

			LOG.debug( "anAbsoluteFilePath: " + absoluteFilePath);

			if (absoluteFilePath != null)
			{
				if (absoluteFilePath.isAcceptedBy( PXFileFilters.getPXAlbumFileFilter()))
				{
					canHandleTargetPath = true;
				}
			}

			LOG.debug( "canHandleTargetPath: " + canHandleTargetPath);

			return canHandleTargetPath;
		}
	}

	/**
	 * corresponds to all of the Photo oriented pages (e.g. AlbumPageEditor);
	 */
	public static class Photo extends PXNavigationNode
	{
		private static final Log LOG = LogFactory.getLog( Photo.class);

		public Photo(
			String name_,
			String labelKey_,
			String pageName_,
			PXNavigationNode parent_)
		{
			super( name_, labelKey_, pageName_, parent_);
		}

		public boolean canHandleTargetPath(List targetPath_)
		{
			boolean canHandleTargetPath = false;
			PXFilePath absoluteFilePath = PXNavigator.getFilePathForTargetPath( targetPath_);

			LOG.debug( "targetPath: " + targetPath_);

			if (absoluteFilePath != null)
			{
				if (absoluteFilePath.isAcceptedBy( PXFileFilters.getPXImageFileFilter()))
				{
					canHandleTargetPath = true;
				}
			}

			LOG.debug( "canHandleTargetPath: " + canHandleTargetPath);

			return canHandleTargetPath;
		}
	}

	/**
	 * Nodes oriented around a PXIdentity (e.g. IndividualInfoEditor);
	 */
	public static class PXIdentity extends PXNavigationNode
	{
		private static final Log LOG = LogFactory.getLog( PXIdentity.class);

		public PXIdentity(
			String name_,
			String labelKey_,
			String pageName_,
			PXNavigationNode parent_)
		{
			super( name_, labelKey_, pageName_, parent_);
		}

		public boolean canHandleTargetPath(List targetPath_)
		{
			boolean canHandleTargetPath = false;

			LOG.debug( "targetPath: " + targetPath_);

			if ((targetPath_ != null) && (targetPath_.size() == 2))
			{
				String aLeadElement = (String) targetPath_.get( 0);
				if ((aLeadElement.equals( PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY))
					|| (aLeadElement.equals( PXNavigationTree.GROUPS_PATH_ROOT_LABEL_KEY)))
				{
					canHandleTargetPath = true;
				}
			}

			LOG.debug( "canHandleTargetPath: " + canHandleTargetPath);
			return canHandleTargetPath;
		}
	}

}