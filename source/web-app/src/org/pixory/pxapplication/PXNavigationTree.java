// $Id: PXNavigationTree.java,v 1.7 2004/11/17 21:52:24 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxapplication;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStringBundle;
import org.pixory.pxfoundation.PXStringUtility;

public class PXNavigationTree extends Object
{
	private static final Log LOG = LogFactory.getLog( PXNavigationTree.class);

	public static final String PHOTOS_ROOT_NODE_NAME = "photos-root";
	public static final String PHOTOS_ROOT_LABEL_KEY = "photos-root-label";
	public static final String CONTACTS_ROOT_NODE_NAME = "contacts-root";
	public static final String CONTACTS_ROOT_LABEL_KEY = "contacts-root-label";
	public static final String SHARING_ROOT_NODE_NAME = "sharing-root";
	public static final String SHARING_ROOT_LABEL_KEY = "sharing-root-label";
	public static final String CONFIG_ROOT_NODE_NAME = "configure-root";
	public static final String CONFIG_ROOT_LABEL_KEY = "configure-root-label";
	public static final String LOGOUT_ROOT_NODE_NAME = "logout-root";
	public static final String LOGOUT_ROOT_LABEL_KEY = "logout-root-label";

	public static final String BYALBUM_NODE_NAME = "byalbum";
	public static final String BYALBUM_LABEL_KEY = "byalbum-label";

	public static final String LIGHTBOX_NODE_NAME = "lightbox";
	public static final String LIGHTBOX_LABEL_KEY = "lightbox-label";
	public static final String ATTRIBUTES_NODE_NAME = "attributes";
	public static final String ATTRIBUTES_LABEL_KEY = "attributes-label";
	public static final String FLOW_NODE_NAME = "flow";
	public static final String FLOW_LABEL_KEY = "flow-label";
	public static final String SHARING_NODE_NAME = "sharing";
	public static final String SHARING_LABEL_KEY = "sharing-label";
	public static final String COVER_NODE_NAME = "cover";
	public static final String COVER_LABEL_KEY = "cover-label";
	public static final String INVITE_NODE_NAME = "invite";
	public static final String INVITE_LABEL_KEY = "invite-label";
	public static final String TRANSFER_NODE_NAME = "transfer";
	public static final String TRANSFER_LABEL_KEY = "transfer-label";

	public static final String PAGE_TEXT_NODE_NAME = "page-text";
	public static final String PAGE_TEXT_LABEL_KEY = "page-text-label";
	public static final String PHOTO_INFO_NODE_NAME = "photo-info";
	public static final String PHOTO_INFO_LABEL_KEY = "photo-info-label";

	public static final String INDIVIDUALS_NODE_NAME = "individuals";
	public static final String INDIVIDUALS_LABEL_KEY = "individuals-label";
	public static final String GROUPS_NODE_NAME = "groups";
	public static final String GROUPS_LABEL_KEY = "groups-label";

	public static final String INDIVIDUAL_INFO_NODE_NAME = "individual-info";
	public static final String INDIVIDUAL_INFO_LABEL_KEY = "individual-info-label";
	public static final String MEMBERSHIPS_NODE_NAME = "memberships";
	public static final String MEMBERSHIPS_LABEL_KEY = "memberships-label";

	public static final String GROUP_INFO_NODE_NAME = "group-info";
	public static final String GROUP_INFO_LABEL_KEY = "group-info-label";

	public static final String BASIC_NODE_NAME = "basic";
	public static final String BASIC_LABEL_KEY = "basic-label";
	public static final String ADVANCED_NODE_NAME = "advanced";
	public static final String ADVANCED_LABEL_KEY = "advanced-label";

	// keys for labels on the root elements of the target paths
	public static final String ALBUMS_PATH_ROOT_LABEL_KEY = "albums-path-root-label";
	public static final String INDIVIDUALS_PATH_ROOT_LABEL_KEY = "individuals-path-root-label";
	public static final String GROUPS_PATH_ROOT_LABEL_KEY = "groups-path-root-label";
	public static final String SHARING_PATH_ROOT_LABEL_KEY = "sharing-path-root-label";
	public static final String BASIC_PATH_ROOT_LABEL_KEY = "basic-path-root-label";
	public static final String ADVANCED_PATH_ROOT_LABEL_KEY = "advanced-path-root-label";

	private static List _roots;
	/**
	 * this is just a convenience; derived from _roots
	 */
	private static List _rootNames;

	/**
	 * sets up the global navigation tree.
	 */
	static
	{
		_roots = new ArrayList( 5);

		PXNavigationNode aParentNode = new PXNavigationNode(
			PHOTOS_ROOT_NODE_NAME,
			PHOTOS_ROOT_LABEL_KEY,
			"AlbumBrowser",
			null);
		_roots.add( aParentNode);

		PXNavigationNode aChildNode = new PXNavigationNode.AlbumBrowser(
			BYALBUM_NODE_NAME,
			BYALBUM_LABEL_KEY,
			"AlbumBrowser",
			aParentNode,
			ALBUMS_PATH_ROOT_LABEL_KEY);

		aParentNode = aChildNode;
		aChildNode = new PXNavigationNode.Album(
			LIGHTBOX_NODE_NAME,
			LIGHTBOX_LABEL_KEY,
			"Lightbox",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			ATTRIBUTES_NODE_NAME,
			ATTRIBUTES_LABEL_KEY,
			"AlbumAttributesEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			FLOW_NODE_NAME,
			FLOW_LABEL_KEY,
			"AlbumFlowEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			SHARING_NODE_NAME,
			SHARING_LABEL_KEY,
			"AlbumSharingEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			COVER_NODE_NAME,
			COVER_LABEL_KEY,
			"AlbumCoverEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			INVITE_NODE_NAME,
			INVITE_LABEL_KEY,
			"AlbumInvitor",
			aParentNode);
		aChildNode = new PXNavigationNode.Album(
			TRANSFER_NODE_NAME,
			TRANSFER_LABEL_KEY,
			"AlbumTransfer",
			aParentNode);

		aParentNode = aParentNode.getChildNamed( LIGHTBOX_NODE_NAME);
		aChildNode = new PXNavigationNode.Photo(
			PAGE_TEXT_NODE_NAME,
			PAGE_TEXT_LABEL_KEY,
			"AlbumPageEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.Photo(
			PHOTO_INFO_NODE_NAME,
			PHOTO_INFO_LABEL_KEY,
			"PhotoInfoEditor",
			aParentNode);

		aParentNode = new PXNavigationNode(
			CONTACTS_ROOT_NODE_NAME,
			CONTACTS_ROOT_LABEL_KEY,
			null,
			null);
		_roots.add( aParentNode);
		aChildNode = new PXNavigationNode.TopLevel(
			INDIVIDUALS_NODE_NAME,
			INDIVIDUALS_LABEL_KEY,
			"IndividualListEditor",
			aParentNode,
			INDIVIDUALS_PATH_ROOT_LABEL_KEY);
		aChildNode = new PXNavigationNode.TopLevel(
			GROUPS_NODE_NAME,
			GROUPS_LABEL_KEY,
			"GroupListEditor",
			aParentNode,
			GROUPS_PATH_ROOT_LABEL_KEY);

		aParentNode = aParentNode.getChildNamed( INDIVIDUALS_NODE_NAME);
		aChildNode = new PXNavigationNode.PXIdentity(
			INDIVIDUAL_INFO_NODE_NAME,
			INDIVIDUAL_INFO_LABEL_KEY,
			"IndividualInfoEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.PXIdentity(
			MEMBERSHIPS_NODE_NAME,
			MEMBERSHIPS_LABEL_KEY,
			"Memberships",
			aParentNode);
		aChildNode = new PXNavigationNode.PXIdentity(
			SHARING_NODE_NAME,
			SHARING_LABEL_KEY,
			"IdentityShares",
			aParentNode);

		aParentNode = aParentNode.getPeerNamed( GROUPS_NODE_NAME);
		aChildNode = new PXNavigationNode.PXIdentity(
			GROUP_INFO_NODE_NAME,
			GROUP_INFO_LABEL_KEY,
			"GroupInfoEditor",
			aParentNode);
		aChildNode = new PXNavigationNode.PXIdentity(
			MEMBERSHIPS_NODE_NAME,
			MEMBERSHIPS_LABEL_KEY,
			"Memberships",
			aParentNode);
		aChildNode = new PXNavigationNode.PXIdentity(
			SHARING_NODE_NAME,
			SHARING_LABEL_KEY,
			"IdentityShares",
			aParentNode);

		aParentNode = new PXNavigationNode(
			SHARING_ROOT_NODE_NAME,
			SHARING_ROOT_LABEL_KEY,
			null,
			null);
		_roots.add( aParentNode);
		aChildNode = new PXNavigationNode.TopLevel(
			SHARING_NODE_NAME,
			SHARING_LABEL_KEY,
			"Sharing",
			aParentNode,
			SHARING_PATH_ROOT_LABEL_KEY);

		aParentNode = new PXNavigationNode(
			CONFIG_ROOT_NODE_NAME,
			CONFIG_ROOT_LABEL_KEY,
			null,
			null);
		_roots.add( aParentNode);
		aChildNode = new PXNavigationNode.TopLevel(
			BASIC_NODE_NAME,
			BASIC_LABEL_KEY,
			"BasicConfiguration",
			aParentNode,
			BASIC_PATH_ROOT_LABEL_KEY);
		aChildNode = new PXNavigationNode.TopLevel(
			ADVANCED_NODE_NAME,
			ADVANCED_LABEL_KEY,
			"AdvancedConfiguration",
			aParentNode,
			ADVANCED_PATH_ROOT_LABEL_KEY);

		aParentNode = new PXNavigationNode(
			LOGOUT_ROOT_NODE_NAME,
			LOGOUT_ROOT_LABEL_KEY,
			"Logout",
			null);
		_roots.add( aParentNode);
	}

	private PXNavigationTree()
	{
	}

	public static List getRoots()
	{
		return _roots;
	}

	public static PXNavigationNode getRoot(int rootIndex)
	{
		PXNavigationNode getRoot = null;

		if ((rootIndex >= 0) && (rootIndex < _roots.size()))
		{
			getRoot = (PXNavigationNode) _roots.get( rootIndex);
		}
		return getRoot;
	}

	public static PXNavigationNode getRootNamed(String name)
	{
		PXNavigationNode getRootNamed = null;
		if (name != null)
		{
			List theRootNames = getRootNames();
			int aRootIndex = theRootNames.indexOf( name);

			getRootNamed = getRoot( aRootIndex);
		}
		return getRootNamed;
	}

	public static List getRootNames()
	{
		if (_rootNames == null)
		{
			_rootNames = new ArrayList();

			Iterator rootIterator = _roots.iterator();
			while (rootIterator.hasNext())
			{
				PXNavigationNode node = (PXNavigationNode) rootIterator.next();
				_rootNames.add( node.getName());
			}
		}
		return _rootNames;
	}

	public static List getRootLabels(Locale locale_)
	{
		Validate.notNull( locale_);

		List getRootLabels = new ArrayList();
		Iterator rootIterator = _roots.iterator();

		while (rootIterator.hasNext())
		{
			PXNavigationNode node = (PXNavigationNode) rootIterator.next();
			String label = getLabelForNode( node, locale_);

			getRootLabels.add( label);
		}

		return getRootLabels;
	}

	public static String getLabelForNode(PXNavigationNode node_, Locale locale_)
	{
		String getLabelForNode = null;

		LOG.debug( "node_: " + node_ + " locale_: " + locale_);

		if ((node_ != null) && (locale_ != null))
		{
			String labelKey = node_.getLabelKey();

			LOG.debug( "labelKey: " + labelKey);
			getLabelForNode = getLabel( labelKey, locale_);

			if (getLabelForNode == null)
			{
				// signal that the key was processed by the string lookup, but
				// that no string was found for supplied key
				getLabelForNode = "(" + labelKey + ")";
			}
		}

		LOG.debug( "getLabelForNode: " + getLabelForNode);
		return getLabelForNode;
	}

	public static int getRootIndexForNode(PXNavigationNode node)
	{
		int getRootIndex = -1;
		if (node != null)
		{
			PXNavigationNode aRoot = node.getRoot();

			getRootIndex = _roots.indexOf( aRoot);
		}
		return getRootIndex;
	}

	public static int getRootIndexForPath(String path)
	{
		int getRootIndex = -1;
		if (path != null)
		{
			PXNavigationNode aNode = getNodeAtPath( path);

			getRootIndex = getRootIndexForNode( aNode);
		}
		return getRootIndex;
	}

	public static PXNavigationNode getNodeAtPath(String path)
	{
		PXNavigationNode getNodeAtPath = null;
		if (path != null)
		{
			List somePathComponents = PXStringUtility.tokenList(
				path,
				PXNavigationNode.PATH_SEPARATOR);
			if (somePathComponents != null)
			{
				Iterator anIterator = somePathComponents.iterator();
				String aRootName = (String) anIterator.next();

				getNodeAtPath = getRootNamed( aRootName);

				while ((getNodeAtPath != null) && (anIterator.hasNext()))
				{
					String aChildName = (String) anIterator.next();

					getNodeAtPath = getNodeAtPath.getChildNamed( aChildName);
				}
			}
		}
		return getNodeAtPath;
	}

	static String getLabel(String labelKey_, Locale locale_)
	{
		String getLabel = null;

		if ((labelKey_ != null) && (locale_ != null))
		{
			PXStringBundle strings = getStrings( locale_);

			getLabel = strings.getString( labelKey_);
		}
		return getLabel;
	}

	private static PXStringBundle getStrings(Locale locale_)
	{
		PXStringBundle getStrings = null;

		if (locale_ != null)
		{
			getStrings = PXStringBundle.getBundle( PXNavigationTree.class, locale_);
		}
		return getStrings;
	}
}