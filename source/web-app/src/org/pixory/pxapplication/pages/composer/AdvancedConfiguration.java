// $Id: AdvancedConfiguration.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.SZNotification;

import org.pixory.pxtapestry.PXRunning;

import org.pixory.pxmodel.PXConfigurationAttribute;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConfiguration;
import org.pixory.pxapplication.classes.PXRebuildStoreRunner;

public class AdvancedConfiguration extends ApplicationComposerFormPage
	implements PXRunning
{
	private static final Log LOG = LogFactory.getLog( AdvancedConfiguration.class);

	public static final String DID_CHANGE_NOTIFICATION_NAME = "configuration.advanced.did.change";
	private static final String REBUILD_STORE_JOB_KEY = "rebuild";
	private static final String REBUILD_STORE_RUNNING_MESSAGE_KEY = "rebuilding-message";
	private static final String REBUILD_STORE_DONE_MESSAGE_KEY = "rebuilding-done-message";
	private static final String REBUILD_STORE_PROBLEM_MESSAGE_KEY = "rebuilding-error-message";
	private static final String SUCCESS_MESSAGE_KEY = "save-success-message";

	private String _wanHostname;
	private Boolean _maskWanPort;
	private Integer _port;
	private Integer _ftpPort;
	private Boolean _allowComposerWanLogin;
	private Boolean _enableBackgroundThumbnailing;
	private PXUserAccount _adminAccount;
	private PXApplicationConfiguration _applicationConfiguration;

	public PXUserAccount getAdminAccount()
	{
		if (_adminAccount == null)
		{
			_adminAccount = PXUserAccount.getAdminAccount();
		}
		return _adminAccount;
	}

	public PXApplicationConfiguration getApplicationConfiguration()
	{
		if (_applicationConfiguration == null)
		{
			_applicationConfiguration = PXApplication.getApplication().getConfiguration();
		}
		return _applicationConfiguration;
	}

	public String getWanHostname()
	{
		if (_wanHostname == null)
		{
			_wanHostname = this.getApplicationConfiguration().getWanHostname();
		}
		return _wanHostname;
	}

	public void setWanHostname(String wanHostname)
	{
		_wanHostname = wanHostname;
	}

	public Boolean getMaskWanPort()
	{
		if (_maskWanPort == null)
		{
			_maskWanPort = this.getApplicationConfiguration().getMaskWanPort();
		}
		return _maskWanPort;
	}

	public void setMaskWanPort(Boolean maskWanPort)
	{
		_maskWanPort = maskWanPort;
	}

	public Integer getPort()
	{
		if (_port == null)
		{
			_port = this.getApplicationConfiguration().getConfiguredServletPort();
		}
		return _port;
	}

	public void setPort(Integer port)
	{
		_port = port;
	}

	public Integer getFtpPort()
	{
		if (_ftpPort == null)
		{
			_ftpPort = this.getApplicationConfiguration().getFtpPort();
		}
		return _ftpPort;
	}

	public void setFtpPort(Integer port)
	{
		_ftpPort = port;
	}

	public Boolean getEnableBackgroundThumbnailing()
	{
		if (_enableBackgroundThumbnailing == null)
		{
			_enableBackgroundThumbnailing = this.getApplicationConfiguration().getBackgroundThumbnailingEnabled();
		}
		return _enableBackgroundThumbnailing;
	}

	public void setEnableBackgroundThumbnailing(Boolean enable)
	{
		_enableBackgroundThumbnailing = enable;
	}

	public Boolean getAllowComposerWanLogin()
	{
		if (_allowComposerWanLogin == null)
		{
			_allowComposerWanLogin = this.getApplicationConfiguration().getAllowComposerWanLogin();
		}
		return _allowComposerWanLogin;
	}

	public void setAllowComposerWanLogin(Boolean allowComposerWanLogin)
	{
		_allowComposerWanLogin = allowComposerWanLogin;
	}

	public String getIgnoreDirectories()
	{
		return (String) this.getAdminAccount().getConfiguration(
			PXConfigurationAttribute.IGNORE_DIRECTORIES);
	}

	public void setIgnoreDirectories(String ignoreDirectories)
	{
		this.getAdminAccount().setConfiguration(
			PXConfigurationAttribute.IGNORE_DIRECTORIES,
			ignoreDirectories);
	}

	public void submitForm(IRequestCycle cycle)
	{
		String aValidationFailure = this.validateFormValues( cycle);

		if (aValidationFailure == null)
		{
			PXApplicationConfiguration theApplicationConfiguration = PXApplication.getApplication().getConfiguration();

			theApplicationConfiguration.setConfiguredServletPort( _port);
			theApplicationConfiguration.setFtpPort( _ftpPort);
			theApplicationConfiguration.setWanHostname( _wanHostname);
			theApplicationConfiguration.setMaskWanPort( _maskWanPort);
			theApplicationConfiguration.setAllowComposerWanLogin( _allowComposerWanLogin);
			theApplicationConfiguration.setBackgroundThumbnailingEnabled( _enableBackgroundThumbnailing);

			PXUserAccount.saveAccount( this.getAdminAccount());

			this.notifyChangeListeners();

			String successMessage = this.getMessage( SUCCESS_MESSAGE_KEY);
			this.addSuccessMessage( successMessage);
		}
		else
		{
			this.addErrorMessage( aValidationFailure);
		}
	}

	private void notifyChangeListeners()
	{
		SZNotification.Center aCenter = SZNotification.Center.defaultCenter();
		SZNotification aNotification = new SZNotification(
			DID_CHANGE_NOTIFICATION_NAME,
			null,
			null);

		aCenter.postNotification( aNotification);
	}

	/**
	 * listener method
	 */
	public void rebuildAlbumStore(IRequestCycle cycle)
	{
		try
		{
			PXRebuildStoreRunner aRunner = new PXRebuildStoreRunner();

			PXJob aJob = new PXJob(
				aRunner,
				"rebuildAlbumStore",
				null,
				Thread.NORM_PRIORITY);

			this.runJobWithKey( aJob, REBUILD_STORE_JOB_KEY, cycle);
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	public String getRunningMessageForJob(
		PXJob job,
		String key,
		IRequestCycle cycle)
	{
		String getRunningMessage = null;

		if (key != null)
		{
			if (key.equals( REBUILD_STORE_JOB_KEY))
			{
				getRunningMessage = this.getMessage( REBUILD_STORE_RUNNING_MESSAGE_KEY);
			}
		}
		return getRunningMessage;
	}

	public void handleJobDone(PXJob job, String key, IRequestCycle cycle)
	{
		LOG.debug( "job: " + job + " key: " + key);

		if ((job != null) && (key != null))
		{
			if (key.equals( REBUILD_STORE_JOB_KEY))
			{
				if (job.getStatus() == PXJob.DONE)
				{
					String successMessage = this.getMessage( REBUILD_STORE_DONE_MESSAGE_KEY);

					this.addSuccessMessage( successMessage);
				}
				else if (job.getStatus() == PXJob.ABORTED)
				{
					String errorMessage = this.getMessage( REBUILD_STORE_PROBLEM_MESSAGE_KEY);

					this.addErrorMessage( errorMessage);
				}
				// ack! how the hell did we get there?
				else
				{
					LOG.warn( "invalid job status: " + job.getStatus()
						+ " for key: " + key);
				}
			}
		}
		else
		{
			LOG.warn( "null job or key");
		}
	}

	public void detach()
	{
		_adminAccount = null;
		_applicationConfiguration = null;

		_wanHostname = null;
		_maskWanPort = null;
		_port = null;
		_ftpPort = null;
		_allowComposerWanLogin = null;
		_enableBackgroundThumbnailing = null;

		super.detach();
	}

}