// $Id: PXListTraversor.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;

public class PXListTraversor extends BaseComponent
{
	private static final Log LOG = LogFactory.getLog( PXListTraversor.class);

	/**
	 * all these constants are *asset* names (handles)
	 */
	private static final String ACTIVE_FIRST_ICON_NAME = "firstIcon";
	private static final String INACTIVE_FIRST_ICON_NAME = "firstIcon_inactive";
	private static final String ACTIVE_PREVIOUS_ICON_NAME = "previousIcon";
	private static final String INACTIVE_PREVIOUS_ICON_NAME = "previousIcon_inactive";
	private static final String ACTIVE_NEXT_ICON_NAME = "nextIcon";
	private static final String INACTIVE_NEXT_ICON_NAME = "nextIcon_inactive";
	private static final String ACTIVE_LAST_ICON_NAME = "lastIcon";
	private static final String INACTIVE_LAST_ICON_NAME = "lastIcon_inactive";

	private static final String EMPTY_LABEL_KEY = "empty-label";
	private static final String OF_KEY = "of";

	private IBinding _delegateBinding;
	private String _emptyLabel;
	private String _ofString;

	public IBinding getDelegateBinding()
	{
		return _delegateBinding;
	}

	public void setDelegateBinding(IBinding value)
	{
		_delegateBinding = value;
	}

	public String getEmptyLabel()
	{
		if (_emptyLabel == null)
		{
			_emptyLabel = this.getMessage( EMPTY_LABEL_KEY);
		}
		return _emptyLabel;
	}

	public String getOfString()
	{
		if (_ofString == null)
		{
			_ofString = this.getMessage( OF_KEY);
		}
		return _ofString;
	}

	public PXListTraversorDelegate getDelegate()
	{
		PXListTraversorDelegate getDelegate = null;

		if (_delegateBinding != null)
		{
			getDelegate = (PXListTraversorDelegate) _delegateBinding.getObject();
		}
		return getDelegate;
	}

	public boolean isFirst()
	{
		boolean isFirst = false;
		PXListTraversorDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			int aCurrentIndex = aDelegate.getSelectionIndex();
			int aBatchSize = aDelegate.getTraversalBatchSize();
			int aCurrentBatch = aCurrentIndex / aBatchSize;

			if (aCurrentBatch == 0)
			{
				isFirst = true;
			}
		}
		return isFirst;
	}

	public boolean getPreviousDisabled()
	{
		return this.isFirst();
	}

	public boolean isLast()
	{
		boolean isLast = false;
		PXListTraversorDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			int aCurrentIndex = aDelegate.getSelectionIndex();
			int aBatchSize = aDelegate.getTraversalBatchSize();
			int aListSize = aDelegate.getSize();
			int aCurrentBatch = aCurrentIndex / aBatchSize;
			int aLastBatch = (aListSize - 1) / aBatchSize;

			if (aCurrentBatch == aLastBatch)
			{
				isLast = true;
			}
		}
		return isLast;
	}

	public boolean getNextDisabled()
	{
		return this.isLast();
	}

	public IAsset getFirstIcon()
	{
		String anIconName = ACTIVE_FIRST_ICON_NAME;

		if (this.isFirst())
		{
			anIconName = INACTIVE_FIRST_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getPreviousIcon()
	{
		String anIconName = ACTIVE_PREVIOUS_ICON_NAME;

		if (this.isFirst())
		{
			anIconName = INACTIVE_PREVIOUS_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getNextIcon()
	{
		String anIconName = ACTIVE_NEXT_ICON_NAME;

		if (this.isLast())
		{
			anIconName = INACTIVE_NEXT_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getLastIcon()
	{
		String anIconName = ACTIVE_LAST_ICON_NAME;

		if (this.isLast())
		{
			anIconName = INACTIVE_LAST_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public String getBatchLabel()
	{
		String getBatchLabel = null;
		PXListTraversorDelegate aDelegate = this.getDelegate();

		if (aDelegate != null)
		{
			int aListSize = aDelegate.getSize();
			if (aListSize > 0)
			{
				int aBatchSize = aDelegate.getTraversalBatchSize();
				int aStartIndex = aDelegate.getSelectionIndex() + 1;
				StringBuffer aBuffer = new StringBuffer();

				aBuffer.append( aStartIndex);
				if (aBatchSize > 1)
				{
					int anEndIndex = aStartIndex + aBatchSize - 1;

					if (anEndIndex > aListSize)
					{
						anEndIndex = aListSize;
					}

					aBuffer.append( " - ");
					aBuffer.append( anEndIndex);
				}
				aBuffer.append( " " + this.getOfString() + " ");
				aBuffer.append( aListSize);

				getBatchLabel = aBuffer.toString();
			}
			else
			{
				getBatchLabel = this.getEmptyLabel();
			}
		}
		return getBatchLabel;
	}

	/** action/listener methods */
	public void selectFirst(IRequestCycle cycle)
	{
		PXListTraversorDelegate aDelegate = this.getDelegate();
		if (aDelegate != null)
		{
			aDelegate.setSelectionIndex( 0, cycle);
		}
	}

	public void selectPrevious(IRequestCycle cycle)
	{
		PXListTraversorDelegate aDelegate = this.getDelegate();
		if (aDelegate != null)
		{
			int aCurrentIndex = aDelegate.getSelectionIndex();
			int aBatchSize = aDelegate.getTraversalBatchSize();
			int aCurrentBatch = aCurrentIndex / aBatchSize;

			aDelegate.setSelectionIndex( (aCurrentBatch - 1) * aBatchSize, cycle);
		}
	}

	public void selectNext(IRequestCycle cycle)
	{
		PXListTraversorDelegate aDelegate = this.getDelegate();
		if (aDelegate != null)
		{
			int aCurrentIndex = aDelegate.getSelectionIndex();
			int aBatchSize = aDelegate.getTraversalBatchSize();
			int aCurrentBatch = aCurrentIndex / aBatchSize;

			aDelegate.setSelectionIndex( (aCurrentBatch + 1) * aBatchSize, cycle);
		}
	}

	public void selectLast(IRequestCycle cycle)
	{
		PXListTraversorDelegate aDelegate = this.getDelegate();
		if (aDelegate != null)
		{
			int aListSize = aDelegate.getSize();
			int aBatchSize = aDelegate.getTraversalBatchSize();
			int aLastBatch = (aListSize - 1) / aBatchSize;

			LOG.info( "aListSize: " + aListSize);
			aDelegate.setSelectionIndex( aLastBatch * aBatchSize, cycle);
		}
	}

}