// $Id: PXNavigator.java,v 1.7 2004/11/17 21:52:24 jpanico Exp $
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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.PageRedirectException;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pxtapestry.PXBasePage;
import org.pixory.pxtapestry.PXMenuBarDelegate;
import org.pixory.pxtapestry.PXMenuPaneDelegate;
import org.pixory.pxtapestry.PXPathBarDelegate;

/**
 * This guy stores all of the session navigational state for Composer. It's
 * stored in the Visit, so it potentially gets serialized
 */
public class PXNavigator extends Object implements PXMenuBarDelegate,
	PXMenuPaneDelegate, PXPathBarDelegate, Serializable
{
	private static final Log LOG = LogFactory.getLog( PXNavigator.class);

	public static final String TARGET_PATH_DELIMETER = ">";

	/**
	 * initial values, before user has made any selections
	 */
	private static SelectionRecord[] _startingSelectionRecords;

	private int _currentSelectionRecordIndex;
	/**
	 * one SelectionRecord for each root
	 */
	private SelectionRecord[] _selectionRecords = new SelectionRecord[PXNavigationTree.getRoots().size()];

	static
	{
		_startingSelectionRecords = new SelectionRecord[PXNavigationTree.getRoots().size()];

		// set up a starting SelectionRecord for each root
		String aStartingTargetPath = PXNavigationTree.ALBUMS_PATH_ROOT_LABEL_KEY;
		String aStartingNodePath = PXNavigationTree.PHOTOS_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR + PXNavigationTree.BYALBUM_NODE_NAME;
		int aRootIndex = PXNavigationTree.getRootIndexForPath( aStartingNodePath);

		_startingSelectionRecords[aRootIndex] = new SelectionRecord(
			aStartingNodePath,
			aStartingTargetPath);

		aStartingTargetPath = PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY;
		aStartingNodePath = PXNavigationTree.CONTACTS_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR
			+ PXNavigationTree.INDIVIDUALS_NODE_NAME;
		aRootIndex = PXNavigationTree.getRootIndexForPath( aStartingNodePath);

		_startingSelectionRecords[aRootIndex] = new SelectionRecord(
			aStartingNodePath,
			aStartingTargetPath);

		aStartingTargetPath = PXNavigationTree.SHARING_PATH_ROOT_LABEL_KEY;
		aStartingNodePath = PXNavigationTree.SHARING_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR + PXNavigationTree.SHARING_NODE_NAME;
		aRootIndex = PXNavigationTree.getRootIndexForPath( aStartingNodePath);

		_startingSelectionRecords[aRootIndex] = new SelectionRecord(
			aStartingNodePath,
			aStartingTargetPath);

		aStartingTargetPath = PXNavigationTree.BASIC_PATH_ROOT_LABEL_KEY;
		aStartingNodePath = PXNavigationTree.CONFIG_ROOT_NODE_NAME
			+ PXNavigationNode.PATH_SEPARATOR + PXNavigationTree.BASIC_NODE_NAME;
		aRootIndex = PXNavigationTree.getRootIndexForPath( aStartingNodePath);

		_startingSelectionRecords[aRootIndex] = new SelectionRecord(
			aStartingNodePath,
			aStartingTargetPath);

		aStartingTargetPath = null;
		aStartingNodePath = PXNavigationTree.LOGOUT_ROOT_NODE_NAME;
		aRootIndex = PXNavigationTree.getRootIndexForPath( aStartingNodePath);

		_startingSelectionRecords[aRootIndex] = new SelectionRecord(
			aStartingNodePath,
			aStartingTargetPath);
	}

	public PXNavigator()
	{
		for (int i = (_selectionRecords.length - 1); i >= 0; i--)
		{
			SelectionRecord aStartingRecord = _startingSelectionRecords[i];
			this.recordSelection(
				aStartingRecord.getNavigationNodePath(),
				aStartingRecord.getTargetPath());
		}
	}

	public PXNavigationNode getCurrentNode()
	{
		PXNavigationNode getCurrentNode = null;
		SelectionRecord aSelectionRecord = this.getCurrentSelectionRecord();

		if (aSelectionRecord != null)
		{
			getCurrentNode = PXNavigationTree.getNodeAtPath( aSelectionRecord.getNavigationNodePath());
		}
		return getCurrentNode;
	}

	public String getCurrentNavigationNodePath()
	{
		String getCurrent = null;
		SelectionRecord aSelectionRecord = this.getCurrentSelectionRecord();

		if (aSelectionRecord != null)
		{
			getCurrent = aSelectionRecord.getNavigationNodePath();
		}
		return getCurrent;
	}

	public String getCurrentTargetPath()
	{
		String getCurrentTargetPath = null;
		SelectionRecord aSelectionRecord = this.getCurrentSelectionRecord();

		if (aSelectionRecord != null)
		{
			getCurrentTargetPath = aSelectionRecord.getTargetPath();
		}
		return getCurrentTargetPath;
	}

	public List getCurrentTargetPathElements()
	{
		List getCurrent = null;
		SelectionRecord aSelectionRecord = this.getCurrentSelectionRecord();

		if (aSelectionRecord != null)
		{
			getCurrent = aSelectionRecord.getTargetPathElements();
		}
		return getCurrent;
	}

	/**
	 * @return a List PXNavigationNodes that are siblings of the currentNode(),
	 *         including the currentNode itself
	 */
	public List getCurrentPeers()
	{
		List getCurrentPeers = null;
		PXNavigationNode theCurrentNode = this.getCurrentNode();

		if (theCurrentNode != null)
		{
			PXNavigationNode theParent = theCurrentNode.getParent();
			if (theParent != null)
			{
				getCurrentPeers = theParent.getChildren();
			}
			else
			{
				getCurrentPeers = new ArrayList( 1);
				getCurrentPeers.add( theCurrentNode);
			}
		}

		return getCurrentPeers;
	}

	/**
	 * selects the peer, of current node, having label; peers use the same
	 * targetPath, except at TopLevel Nodes, where the targetPath changes
	 */
	private void selectPeerLabelled(String label_, IRequestCycle cycle_)
	{
		Locale locale = cycle_.getEngine().getLocale();
		PXNavigationNode currentNode = this.getCurrentNode();
		PXNavigationNode peerNode = currentNode.getPeerLabelled( label_, locale);
		SelectionRecord currentRecord = this.getCurrentSelectionRecord();
		String newTargetPath = currentRecord.getTargetPath();
		String newNavigationPath = peerNode.getNodePath();

		if (peerNode instanceof PXNavigationNode.TopLevel)
		{
			newTargetPath = ((PXNavigationNode.TopLevel) peerNode).getTargetPathRoot();
		}

		this.selectNodeAtPath( newNavigationPath, newTargetPath, cycle_);
	}

	public void redirectToNodeAtPath(
		String navigationNodePath,
		String targetPath,
		String message,
		IRequestCycle cycle)
	{
		this.selectNodeAtPath( navigationNodePath, targetPath, cycle);

		PXNavigationNode aNode = PXNavigationTree.getNodeAtPath( navigationNodePath);

		if (aNode != null)
		{
			throw new PageRedirectException(
				message,
				null,
				null,
				aNode.getPageName());
		}
	}

	/**
	 * select root at index and use whatever previously recorded selection
	 * information is there
	 */
	public void selectRoot(int index, IRequestCycle cycle)
	{
		SelectionRecord aSelectionRecord = this.getSelectionRecord( index);

		// this implementation just re-records the already recorded ;)
		if (aSelectionRecord != null)
		{
			this.selectNodeAtPath(
				aSelectionRecord.getNavigationNodePath(),
				aSelectionRecord.getTargetPath(),
				cycle);
		}
	}

	/**
	 * this is node selection primitive that all node selection methods should go
	 * through
	 */
	public void selectNodeAtPath(
		String navigationNodePath,
		String targetPath,
		IRequestCycle cycle)
	{
		LOG.debug( "navigationNodePath: " + navigationNodePath + " targetPath: "
			+ targetPath);

		if (navigationNodePath != null)
		{
			PXNavigationNode aNode = this.recordSelection(
				navigationNodePath,
				targetPath);

			PXBasePage aPage = null;

			try
			{
				aPage = (PXBasePage) cycle.getPage( aNode.getPageName());

				cycle.activate( aPage);
			}
			catch (PageRedirectException e)
			{
				LOG.info( e);
				cycle.activate( e.getTargetPageName());
			}
		}
		else
		{
			LOG.warn( "null node");
		}
	}

	/**
	 * resets selction state under specified root to its starting value, without
	 * changing the currentSelectionIndex
	 */
	public void clearSelectionUnderRoot(String rootName, IRequestCycle cycle)
	{
		if (rootName != null)
		{
			int aCurrentIndex = _currentSelectionRecordIndex;
			int aClearIndex = PXNavigationTree.getRootIndexForPath( rootName);
			SelectionRecord aStartingRecord = _startingSelectionRecords[aClearIndex];

			this.recordSelection(
				aStartingRecord.getNavigationNodePath(),
				aStartingRecord.getTargetPath());

			_currentSelectionRecordIndex = aCurrentIndex;
		}
	}

	/**
	 */
	private SelectionRecord getCurrentSelectionRecord()
	{
		return this.getSelectionRecord( _currentSelectionRecordIndex);
	}

	/**
	 * ensures that record will be instantiated if it doesn't already exist
	 */
	private SelectionRecord getSelectionRecord(int index)
	{
		if (_selectionRecords[index] == null)
		{
			_selectionRecords[index] = new SelectionRecord( null, null);
		}
		return _selectionRecords[index];
	}

	/**
	 * @return the selected Node
	 */
	private PXNavigationNode recordSelection(
		String navigationNodePath,
		String targetPath)
	{
		PXNavigationNode recordSelection = null;

		if (navigationNodePath != null)
		{
			recordSelection = PXNavigationTree.getNodeAtPath( navigationNodePath);
			if (recordSelection != null)
			{
				_currentSelectionRecordIndex = PXNavigationTree.getRootIndexForNode( recordSelection);
				SelectionRecord aSelectionRecord = this.getSelectionRecord( _currentSelectionRecordIndex);

				aSelectionRecord.setNavigationNodePath( navigationNodePath);
				aSelectionRecord.setTargetPath( targetPath);
			}
		}
		return recordSelection;
	}

	//	===========================================================================
	//	PXMenuBarDelegate method(s)
	//	---------------------------------------------------------------------------
	/**
	 * @return a List of Strings
	 */
	public List getMenuBarLabels(IRequestCycle cycle_)
	{
		Locale locale = cycle_.getEngine().getLocale();

		return PXNavigationTree.getRootLabels( locale);
	}

	public String getSelectedMenuBarLabel(IRequestCycle cycle_)
	{
		String getSelectedLabel = null;
		PXNavigationNode selectedRootNode = PXNavigationTree.getRoot( _currentSelectionRecordIndex);
		Locale locale = cycle_.getEngine().getLocale();

		if (selectedRootNode != null)
		{
			getSelectedLabel = PXNavigationTree.getLabelForNode(
				selectedRootNode,
				locale);
		}

		if (getSelectedLabel == null)
		{
			LOG.warn( "could not find selected label");

			getSelectedLabel = (String) this.getMenuBarLabels( cycle_).get( 0);
		}

		LOG.debug( "getSelectedLabel: " + getSelectedLabel);

		return getSelectedLabel;
	}

	public void selectMenuBarLabel(String label_, IRequestCycle cycle_)
	{
		if (label_ != null)
		{
			List rootLabels = this.getMenuBarLabels( cycle_);
			int rootIndex = rootLabels.indexOf( label_);

			this.selectRoot( rootIndex, cycle_);
		}
	}

	//	===========================================================================
	//	PXMenuPaneDelegate method(s)
	//	---------------------------------------------------------------------------
	public List getMenuPaneLabels(IRequestCycle cycle_)
	{
		List getMenuPaneLabels = null;
		List currentPeers = this.getCurrentPeers();

		if ((currentPeers != null) && (currentPeers.size() > 0))
		{
			getMenuPaneLabels = new ArrayList( currentPeers.size());

			Locale locale = cycle_.getEngine().getLocale();
			Iterator peerIterator = currentPeers.iterator();

			while (peerIterator.hasNext())
			{
				PXNavigationNode peer = (PXNavigationNode) peerIterator.next();
				String label = PXNavigationTree.getLabelForNode( peer, locale);
				getMenuPaneLabels.add( label);
			}
		}
		return getMenuPaneLabels;
	}

	public String getSelectedMenuPaneLabel(IRequestCycle cycle_)
	{
		String getSelectedLabel = null;
		PXNavigationNode currentNode = this.getCurrentNode();

		if (currentNode != null)
		{
			Locale locale = cycle_.getEngine().getLocale();

			getSelectedLabel = PXNavigationTree.getLabelForNode(
				currentNode,
				locale);
		}

		LOG.debug( "selected menu pane label: " + getSelectedLabel);

		return getSelectedLabel;
	}

	public void selectMenuPaneLabel(String label_, IRequestCycle cycle_)
	{
		this.selectPeerLabelled( label_, cycle_);
	}

	/**
	 * PXPathBarDelegate method
	 */
	public List getPathElements(IRequestCycle cycle_)
	{
		List getPathElements = null;
		String targetPath = this.getCurrentTargetPath();

		getPathElements = PXStringUtility.tokenList(
			targetPath,
			TARGET_PATH_DELIMETER);

		if ((getPathElements != null) && (getPathElements.size() > 0))
		{
			Locale locale = cycle_.getEngine().getLocale();
			String candidateRootLabelKey = (String) getPathElements.get( 0);
			String candidateRootLabel = PXNavigationTree.getLabel(
				candidateRootLabelKey,
				locale);

			if (candidateRootLabel != null)
			{
				getPathElements.set( 0, candidateRootLabel);
			}
		}
		return getPathElements;
	}

	/**
	 * PXPathBarDelegate method
	 */
	public void selectPath(List path_, IRequestCycle cycle_)
	{
		if (path_ != null)
		{
			List selectedPath = new ArrayList( path_);
			PXNavigationNode currentNode = this.getCurrentNode();
			PXNavigationNode.TopLevel currentTopLevel = currentNode.getTopLevel();

			if ((currentTopLevel != null) && (selectedPath.size() > 0))
			{
				String rootLabelKey = currentTopLevel.getTargetPathRoot();

				selectedPath.set( 0, rootLabelKey);
			}

			PXNavigationNode handlingNode = currentNode;
			while (handlingNode != null)
			{
				if (handlingNode.canHandleTargetPath( selectedPath))
				{
					break;
				}
				handlingNode = handlingNode.getParent();
			}

			if (handlingNode != null)
			{
				String handlingNodePath = handlingNode.getNodePath();
				String targetPath = PXStringUtility.stringByJoiningTokens(
					selectedPath,
					TARGET_PATH_DELIMETER);

				this.selectNodeAtPath( handlingNodePath, targetPath, cycle_);
			}
		}
	}

	/**
	 * in this case, targetPath is interpreted relative to imageRoot
	 */
	public static PXFilePath getFilePathForTargetPath(List targetPath_)
	{
		PXFilePath getFilePath = null;
		PXFilePath imageRoot = PXApplicationConfiguration.getInstance().getImageRoot();

		if ((imageRoot != null) && (targetPath_ != null)
			&& (targetPath_.size() > 0))
		{
			LOG.debug( "targetPath_: " + targetPath_);

			// the target path starts with Albums root identifier, which has to be
			// stripped
			List albumPathElements = targetPath_.subList( 1, targetPath_.size());

			LOG.debug( "albumPathElements: " + albumPathElements);
			getFilePath = imageRoot.pathByAppendingPathElements( albumPathElements);

			LOG.debug( "getFilePath: " + getFilePath);
		}
		return getFilePath;
	}

	/**
	 * the inverse of the above method
	 */
	public static String getTargetPathForFilePath(PXFilePath filePath)
	{
		String getTargetPath = null;
		PXFilePath anImageRoot = PXApplicationConfiguration.getInstance().getImageRoot();

		LOG.debug( "filePath: " + filePath);

		LOG.debug( "anImageRoot: " + anImageRoot);

		if ((filePath != null) && (anImageRoot != null))
		{
			List someTargetPathElements = new ArrayList();

			someTargetPathElements.add( PXNavigationTree.ALBUMS_PATH_ROOT_LABEL_KEY);

			List someDifferenceElements = filePath.getDifference( anImageRoot);

			if (someDifferenceElements != null)
			{
				someTargetPathElements.addAll( someDifferenceElements);
			}

			getTargetPath = PXStringUtility.stringByJoiningTokens(
				someTargetPathElements,
				PXNavigator.TARGET_PATH_DELIMETER);
		}

		LOG.debug( "getTargetPath: " + getTargetPath);

		return getTargetPath;
	}

	/**
	 * state needed to record selection of node
	 */
	private static class SelectionRecord extends Object
	{
		private static final Log LOG = LogFactory.getLog( SelectionRecord.class);

		private String _navigationNodePath;
		private String _targetPath;

		private SelectionRecord(String navigationNodePath, String targetPath)
		{
			_navigationNodePath = navigationNodePath;
			_targetPath = targetPath;
		}

		private String getNavigationNodePath()
		{
			return _navigationNodePath;
		}

		private void setNavigationNodePath(String navigationNodePath)
		{
			_navigationNodePath = navigationNodePath;
		}

		private String getTargetPath()
		{
			return _targetPath;
		}

		private List getTargetPathElements()
		{
			List getTargetPathElements = null;
			String aTargetPath = this.getTargetPath();

			if (aTargetPath != null)
			{
				getTargetPathElements = PXStringUtility.tokenList(
					aTargetPath,
					TARGET_PATH_DELIMETER);
			}
			return getTargetPathElements;
		}

		private void setTargetPath(String targetPath)
		{
			_targetPath = targetPath;
		}

		private void setTargetPath(List pathElements)
		{
			if ((pathElements != null) && (pathElements.size() > 0))
			{
				String aTargetPath = PXStringUtility.stringByJoiningTokens(
					pathElements,
					TARGET_PATH_DELIMETER);

				this.setTargetPath( aTargetPath);
			}
			else
			{
				this.setTargetPath( (String) null);
			}
		}
	}
}