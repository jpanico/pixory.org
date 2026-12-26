// $Id: PXShowMessage.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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
package org.pixory.pxtapestry;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.ILink;
import org.apache.tapestry.event.PageDetachListener;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.link.DirectLink;
import org.apache.tapestry.request.RequestContext;

/**
 * there's no default icon because it just doesn't make sense; contains nested
 * class to represent the message types as a "typesafe enum"-- instances
 * MessageType
 */
public class PXShowMessage extends BaseComponent implements PageDetachListener
{
	private static final Log LOG = LogFactory.getLog( PXShowMessage.class);

	private static final String ERROR_MESSAGE_CELL_CLASS = "error_message_cell";
	private static final String WARN_MESSAGE_CELL_CLASS = "warn_message_cell";
	private static final String SUCCESS_MESSAGE_CELL_CLASS = "success_message_cell";
	private static final String RUNNING_MESSAGE_CELL_CLASS = "running_message_cell";

	public static final PXShowMessage.MessageType ERROR = new PXShowMessage.MessageType(
		"error",
		"errorSignIcon");
	public static final PXShowMessage.MessageType WARN = new PXShowMessage.MessageType(
		"warn",
		"warnSignIcon");
	public static final PXShowMessage.MessageType SUCCESS = new PXShowMessage.MessageType(
		"success",
		"successSignIcon");
	public static final PXShowMessage.MessageType RUNNING = new PXShowMessage.MessageType(
		"running",
		"runningSignIcon");

	/**
	 * RUNNING refresh perdiod, in seconds
	 */
	private static final Integer DEFAULT_REFRESH = new Integer( 7);

	private IBinding _typeBinding;
	private IAsset _signIcon;
	private IBinding _runningRefreshBinding;
	private Integer _runningRefresh;

	public PXShowMessage()
	{
	}

	public IBinding getTypeBinding()
	{
		return _typeBinding;
	}

	public void setTypeBinding(IBinding value)
	{
		_typeBinding = value;
	}

	public IBinding getRunningRefreshBinding()
	{
		return _runningRefreshBinding;
	}

	public void setRunningRefreshBinding(IBinding value)
	{
		_runningRefreshBinding = value;
	}

	public IAsset getSignIcon()
	{
		if (_signIcon == null)
		{
			MessageType aMessageType = this.getMessageType();
			if (aMessageType != null)
			{
				String anIconName = aMessageType.getIconAssetName();
				if (anIconName != null)
				{
					_signIcon = this.getAsset( anIconName);
				}
			}
		}
		return _signIcon;
	}

	public PXShowMessage.MessageType getMessageType()
	{
		PXShowMessage.MessageType getMessageType = null;

		if (_typeBinding != null)
		{
			getMessageType = (PXShowMessage.MessageType) _typeBinding.getObject();
		}
		return getMessageType;
	}

	public String getMessageCellCssClass()
	{
		String getMessageCellCssClass = null;
		PXShowMessage.MessageType aMessageType = this.getMessageType();

		if (aMessageType != null)
		{
			if (aMessageType == SUCCESS)
			{
				getMessageCellCssClass = SUCCESS_MESSAGE_CELL_CLASS;
			}
			else if (aMessageType == RUNNING)
			{
				getMessageCellCssClass = RUNNING_MESSAGE_CELL_CLASS;
			}
			else if (aMessageType == WARN)
			{
				getMessageCellCssClass = WARN_MESSAGE_CELL_CLASS;
			}
			else if (aMessageType == ERROR)
			{
				getMessageCellCssClass = ERROR_MESSAGE_CELL_CLASS;
			}
		}
		return getMessageCellCssClass;
	}

	public Integer getRunningRefresh()
	{
		if (_runningRefresh == null)
		{
			if (_runningRefreshBinding != null)
			{
				Object aRawValue = _runningRefreshBinding.getObject();

				try
				{
					_runningRefresh = Integer.valueOf( (String) aRawValue);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}

			if (_runningRefresh == null)
			{
				_runningRefresh = DEFAULT_REFRESH;
			}
		}
		return _runningRefresh;
	}

	public boolean isRunning()
	{
		boolean isRunning = false;

		if (this.getMessageType() == RUNNING)
		{
			isRunning = true;
		}
		return isRunning;
	}

	public boolean getIncludeRunningLink()
	{
		return this.isRunning();
	}

	/**
	 * the ActionLink method callback from the http refresh
	 */
	public void checkRunning(IRequestCycle cycle)
	{
		PXRunning aPage = (PXRunning) this.getPage();

		aPage.checkRunning( cycle);
	}

	protected void prepareForRender(IRequestCycle cycle)
	{
		super.prepareForRender( cycle);

		if (this.isRunning())
		{
			RequestContext aRequestContext = cycle.getRequestContext();
			HttpServletResponse aResponse = aRequestContext.getResponse();
			DirectLink aLinkComponent = (DirectLink) this.getComponent( "runningLink");
			ILink aLink = aLinkComponent.getLink( cycle);
			String anUrl = aLink.getAbsoluteURL();

			if (anUrl != null)
			{
				Integer aRefresh = this.getRunningRefresh();
				String aHeaderValue = aRefresh.toString() + "; URL=" + anUrl;

				aResponse.setHeader( "Refresh", aHeaderValue);
			}
		}
	}

	/** PageDetachListener methods */
	public void pageDetached(PageEvent event)
	{
		_signIcon = null;
		_runningRefresh = null;
	}

	public static class MessageType extends Object implements Comparable
	{
		private static final Log LOG = LogFactory.getLog( MessageType.class);

		private static List _ordering;

		private String _iconAssetName;
		private String _toString;

		private MessageType(String toString, String iconAssetName)
		{
			_iconAssetName = iconAssetName;
			_toString = toString;
		}

		private static List getOrdering()
		{
			if (_ordering == null)
			{
				_ordering = new ArrayList();

				_ordering.add( SUCCESS);
				_ordering.add( WARN);
				_ordering.add( ERROR);
			}
			return _ordering;
		}

		public String getIconAssetName()
		{
			return _iconAssetName;
		}

		public String toString()
		{
			return _toString;
		}

		public int compareTo(Object target)
		{
			int compareTo = 1;

			if (target != null)
			{
				MessageType aTypedTarget = (MessageType) target;
				List anOrdering = getOrdering();
				int aSourceIndex = anOrdering.indexOf( this);
				int aTargetIndex = anOrdering.indexOf( aTypedTarget);

				if (aSourceIndex < aTargetIndex)
				{
					compareTo = -1;
				}
				else if (aSourceIndex == aTargetIndex)
				{
					compareTo = 0;
				}
				else
				{
					compareTo = 1;
				}
			}
			return compareTo;
		}
	}
}