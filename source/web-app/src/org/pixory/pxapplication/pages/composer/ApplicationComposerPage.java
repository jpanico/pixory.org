// $Id: ApplicationComposerPage.java,v 1.3 2004/12/18 22:18:15 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.IResourceResolver;
import org.apache.tapestry.Tapestry;
import org.apache.tapestry.asset.PrivateAsset;
import org.apache.tapestry.request.RequestContext;
import org.apache.tapestry.resource.ClasspathResourceLocation;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.PXMethodNotImplementedException;
import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxtapestry.PXRequestCycleUtility;
import org.pixory.pxtapestry.PXRunning;
import org.pixory.pxtapestry.PXShowMessage;

import org.pixory.pxftp.PXFtpServer;

import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.pages.ApplicationPage;

/**
 * The base class for all application pages that fall under the 'Composer' role
 */
public abstract class ApplicationComposerPage extends ApplicationPage implements
	PXRunning
{
	private static final Log LOG = LogFactory.getLog( ApplicationComposerPage.class);

	private static final String STYLE_SHEET_PATH = "/org/pixory/pxapplication/PXApplicationComposer.css";
	private static final String NO_JOBID_MESSAGE = "Couldn't complete job because of internal inconsistency";

	private static final PXUserAccount.Type[] ACCESS_TYPES = { PXUserAccount.Type.COMPOSER };

	private static IAsset _stylesheet;

	private PXPerson _user;
	private String _runningJobId;

	static
	{
		try
		{
			IResourceResolver aResolver = PXApplication.getInstance().getResourceResolver();

			ClasspathResourceLocation aResourceLocation = new ClasspathResourceLocation(
				aResolver,
				STYLE_SHEET_PATH);

			_stylesheet = new PrivateAsset( aResourceLocation, null);
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	// XXX TEST ME!!!
	public static String getFtpUrlForCurrentAlbum(IRequestCycle cycle_)
	{
		String getUrl = null;

		if (cycle_ != null)
		{
			PXComposerVisit visit = (PXComposerVisit) cycle_.getEngine().getVisit();
			if (visit != null)
			{
				String username = visit.getUsername();
				String sessionId = PXComposerVisit.getAuthenticatedSessionId( username);

				if ((username != null) && (sessionId != null))
				{
					PXNavigator navigator = visit.getNavigator();
					PXFilePath currentFilePath = navigator.getPathUnderImageRoot();
					PXFilePath imageRoot = PXApplication.getApplication().getConfiguration().getImageRoot();
					List ftpPathElements = imageRoot.getDifference( currentFilePath);

					if (ftpPathElements == null)
					{
						ftpPathElements = new ArrayList();
					}

					PXFilePath urlPath = new PXFilePath( ftpPathElements);

					LOG.debug( "urlPath: " + urlPath);

					RequestContext requestContext = cycle_.getRequestContext();
					PXFtpServer ftpServer = PXApplication.getApplication().getFtpServer();
					String serverName = requestContext.getServerName();
					String port = Integer.toString( ftpServer.getPort());

					LOG.debug( "urlPath: " + urlPath);

					getUrl = "ftp://" + username + ":" + sessionId + "@"
						+ requestContext.getServerName() + ":" + port
						+ urlPath.getPath();

				}
			}
		}
		return getUrl;
	}

	public IAsset getStylesheet()
	{
		return _stylesheet;
	}

	public PXUserAccount.Type[] getAccessTypes()
	{
		return ACCESS_TYPES;
	}

	public PXNavigator getNavigator()
	{
		PXNavigator getNavigator = null;
		PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();

		if (aVisit != null)
		{
			getNavigator = aVisit.getNavigator();
		}

		if (getNavigator == null)
		{
			LOG.warn( "woops, couldn't get PXNavigator");
		}
		return getNavigator;
	}

	public PXPerson getUser()
	{
		if (_user == null)
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			_user = aVisit.getUser();
		}
		return _user;
	}

	public void setRunningMessage(String message)
	{
		this.setDisplayMessage( message);
		this.setDisplayMessageType( PXShowMessage.RUNNING);
	}

	public String getRunningJobId()
	{
		return _runningJobId;
	}

	public void setRunningJobId(String runningJobId)
	{
		_runningJobId = runningJobId;

		Tapestry.fireObservedChange( this, "runningJobId", runningJobId);
	}

	public void runJobWithKey(PXJob job, String key, IRequestCycle cycle)
	{
		LOG.debug( "job: " + job + " key: " + key);
		if ((job != null) && (key != null))
		{
			try
			{
				String aJobId = this.getJobIdForKey( key, cycle);

				job.start();

				PXApplication.getApplication().addJob( aJobId, job);

				this.setRunningJobId( aJobId);

				String aRunningMessage = this.getRunningMessageForJob(
					job,
					key,
					cycle);

				this.setRunningMessage( aRunningMessage);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);

				this.addErrorMessage( anException.getMessage());
			}
		}
		else
		{
			String aMessage = "ApplicationComposerPage.runJobWithKey() does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}
	}

	public String getJobIdForKey(String key, IRequestCycle cycle)
	{
		String getJobId = null;

		if (key != null)
		{
			String aSessionId = PXRequestCycleUtility.getSessionId( cycle);
			String aComponentId = this.getId();

			getJobId = aSessionId + "." + aComponentId + "." + key;
		}
		return getJobId;
	}

	public String getKeyFromJobId(String jobId)
	{
		String getKeyFromJobId = null;

		if (jobId != null)
		{
			getKeyFromJobId = PXPathUtility.lastPathComponent( jobId, ".");
		}
		return getKeyFromJobId;
	}

	/**
	 * this is the callback from the PXMessage component
	 */
	public void checkRunning(IRequestCycle cycle)
	{
		String aJobId = this.getRunningJobId();

		if (aJobId != null)
		{
			PXApplication theApplication = PXApplication.getApplication();
			PXJob aJob = theApplication.getJob( aJobId);

			if (aJob != null)
			{
				try
				{
					String aJobKey = this.getKeyFromJobId( aJobId);

					if (aJob.getStatus() == PXJob.RUNNING)
					{
						String aRunningMessage = this.getRunningMessageForJob(
							aJob,
							aJobKey,
							cycle);

						this.setRunningMessage( aRunningMessage);
					}
					else
					{
						theApplication.removeJob( aJobId);
						this.setRunningJobId( null);
						this.handleJobDone( aJob, aJobKey, cycle);
					}
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);

					this.addErrorMessage( anException.getMessage());
				}
			}
			else
			{
				LOG.warn( "couldn't find job for id '" + aJobId + "'");
				this.addWarnMessage( NO_JOBID_MESSAGE);
			}
		}
	}

	/**
	 * subclasses need to override this
	 */
	public String getRunningMessageForJob(
		PXJob job,
		String key,
		IRequestCycle cycle)
	{
		throw new PXMethodNotImplementedException( null);
	}

	public void handleJobDone(PXJob job, String key, IRequestCycle cycle)
	{
		throw new PXMethodNotImplementedException( null);
	}

	public void detach()
	{
		_user = null;
		_runningJobId = null;

		super.detach();
	}

}