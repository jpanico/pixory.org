// $Id: Logout.java,v 1.4 2005/01/14 21:49:47 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.util.ArrayList;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.form.IPropertySelectionModel;

import org.pixory.pxtapestry.PXEnumeratedSelectionModel;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationEngine;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.PXSubject;

public class Logout extends ApplicationComposerPage
{
	private static final Log LOG = LogFactory.getLog( Logout.class);

	public static final String OK_BUTTON_VALUE = "ok";
	public static final String CANCEL_BUTTON_VALUE = "cancel";

	private static final String LOGOUT_OPTION_VALUE = "logout";
	private static final String LOGOUT_LABEL_KEY = "logout-label";
	private static final String SHUTDOWN_OPTION_VALUE = "shutdown";
	private static final String SHUTDOWN_LABEL_KEY = "shutdown-label";
	private static final String GOODBYE_PAGE_NAME = "Goodbye";

	private static final String OK_BUTTON_LABEL_KEY = "ok-label";
	private static final String CANCEL_BUTTON_LABEL_KEY = "cancel-label";

	private IPropertySelectionModel _actionModel;
	private String _selectedActionValue;
	private String _selectedButtonValue;

	public IPropertySelectionModel getActionModel()
	{
		if (_actionModel == null)
		{
			ArrayList actionOptionValues = new ArrayList( 2);
			ArrayList actionOptionLabels = new ArrayList( 2);
			String logoutLabel = this.getMessage( LOGOUT_LABEL_KEY);

			actionOptionValues.add( LOGOUT_OPTION_VALUE);
			actionOptionLabels.add( logoutLabel);

			if (PXApplication.getApplication().getConfiguration().isStandalone())
			{
				String shutdownLabel = this.getMessage( SHUTDOWN_LABEL_KEY);

				actionOptionValues.add( SHUTDOWN_OPTION_VALUE);
				actionOptionLabels.add( shutdownLabel);
			}

			Object[] optionValues = actionOptionValues.toArray();
			String[] optionLabels = new String[actionOptionLabels.size()];

			optionLabels = (String[]) actionOptionLabels.toArray( optionLabels);

			_actionModel = new PXEnumeratedSelectionModel(
				optionLabels,
				optionValues);
		}
		return _actionModel;
	}

	public String getSelectedActionValue()
	{
		if (_selectedActionValue == null)
		{
			_selectedActionValue = LOGOUT_OPTION_VALUE;
		}
		return _selectedActionValue;
	}

	public void setSelectedActionValue(String value_)
	{
		_selectedActionValue = value_;
	}

	public String getSelectedButtonValue()
	{
		return _selectedButtonValue;
	}

	public void setSelectedButtonValue(String value_)
	{
		_selectedButtonValue = value_;
	}

	public void submitForm(IRequestCycle cycle_)
	{
		String actionValue = this.getSelectedActionValue();
		String buttonValue = this.getSelectedButtonValue();

		if (actionValue != null && buttonValue != null)
		{
			if (buttonValue.equals( CANCEL_BUTTON_VALUE))
			{
				this.cancel( cycle_);
			}
			else if (buttonValue.equals( OK_BUTTON_VALUE)
				&& actionValue.equals( LOGOUT_OPTION_VALUE))
			{
				this.logout( cycle_);
			}
			else if (buttonValue.equals( OK_BUTTON_VALUE)
				&& actionValue.equals( SHUTDOWN_OPTION_VALUE))
			{
				cycle_.activate( GOODBYE_PAGE_NAME);
				PXApplication.getApplication().shutdown(cycle_);
			}
		}
	}

	public void detach()
	{
		_selectedActionValue = null;
		_selectedButtonValue = null;

		super.detach();
	}

	private void cancel(IRequestCycle cycle_)
	{
		PXNavigator navigator = this.getNavigator();

		navigator.selectArea(PXSubject.PHOTO_AREA, cycle_);
	}

	private void logout(IRequestCycle cycle)
	{
		PXApplicationEngine anEngine = (PXApplicationEngine) cycle.getEngine();

		anEngine.logout( cycle);
	}
}