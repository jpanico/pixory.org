// $Id: PXApplicationEngine.java,v 1.2 2004/11/28 23:33:50 jpanico Exp $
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

package org.pixory.pxapplication;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import javax.servlet.ServletException;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionBindingEvent;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.PageRedirectException;
import org.apache.tapestry.RedirectException;
import org.apache.tapestry.StaleLinkException;
import org.apache.tapestry.StaleSessionException;
import org.apache.tapestry.engine.BaseEngine;
import org.apache.tapestry.engine.IComponentMessagesSource;
import org.apache.tapestry.request.RequestContext;
import org.apache.tapestry.request.ResponseOutputStream;
import org.apache.tapestry.util.exception.ExceptionAnalyzer;

import org.pixory.pxtapestry.PXComponentMessagesSource;
import org.pixory.pxtapestry.PXRequestContextUtility;
import org.pixory.pxtapestry.PXRequestCycleUtility;

import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.pages.Message;
import org.pixory.pxapplication.pages.viewer.ViewerAlbumPage;

public class PXApplicationEngine extends BaseEngine
{
	private static final Log LOG = LogFactory.getLog( PXApplicationEngine.class);

	public static final String MISSING_USERNAMEPASSWORD = "missing-username/password";
	public static final String INVALID_USERNAMEPASSWORD = "invalid-username/password";

   private transient boolean _killSession;

	public boolean service(RequestContext context) throws ServletException,
		IOException
	{
		boolean service = false;

		LOG.debug( "servicing: "
			+ PXRequestContextUtility.getRequestDescription( context));

		PXObjectStore theObjectStore = PXObjectStore.getInstance();

		theObjectStore.viewWillOpen();

		try
		{
			service = super.service( context);
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
		finally
		{
			try
			{
				theObjectStore.viewHasClosed();
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}

		LOG.debug( "done servicing: "
			+ PXRequestContextUtility.getRequestDescription( context));

		return service;
	}

	public void killSession(IRequestCycle cycle_)
	{
		RequestContext context = cycle_.getRequestContext();

		_killSession = true;

		// redirect to the Login page
		String url = PXRequestCycleUtility.getPageUrl( cycle_, "Login");

		LOG.debug( "redirecting to url: " + url);

		throw new RedirectException( url);
	}

	/**
	 * This gets rid of those annoying "stalelinkexception" pages when you hit
	 * the reload or back buttons, or when underlying collection changes on an
	 * iterator that iterates some action
	 */
	protected void handleStaleLinkException(
		StaleLinkException ex,
		IRequestCycle cycle,
		ResponseOutputStream output) throws IOException, ServletException
	{
		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
		String aRedirectPage = null;

		LOG.info( "handling stale link exception");

		// if they are not logged in, e.g. the session timed out, show
		// them the front door
		if ((aVisit == null) || (!aVisit.getVisitorIsLoggedIn()))
		{
			aRedirectPage = "Login";
		}
		else
		{
			aRedirectPage = aVisit.getLastPageRendered();
		}

		// if it's still null, do the best you can
		if (aRedirectPage == null)
		{
			aRedirectPage = cycle.getPage().getPageName();
		}

		// the page you would ideally redirect to may not pass validation
		// (something nasty may have happened, e.g. moved album path).
		try
		{
			IPage aRedirectPageInstance = cycle.getPage( aRedirectPage);

			if (aRedirectPageInstance != null)
			{
				aRedirectPageInstance.validate( cycle);
			}
		}
		catch (PageRedirectException anException)
		{
			aRedirectPage = anException.getTargetPageName();
		}

		LOG.info( "redirecting to page: " + aRedirectPage);
		this.redirect( aRedirectPage, cycle, output, ex);
	}

	protected void handleStaleSessionException(
		StaleSessionException ex,
		IRequestCycle cycle,
		ResponseOutputStream output) throws IOException, ServletException
	{
		this.redirect( "Login", cycle, output, ex);
	}

	/**
	 * extend the super method so that we can record the name of the last page
	 * successfully rendered, for the handlestalelink hack
	 */
	public void renderResponse(IRequestCycle cycle_, ResponseOutputStream output_)
		throws ServletException, IOException
	{
		super.renderResponse( cycle_, output_);

		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
		IPage aPage = cycle_.getPage();

		if ((aVisit != null) && (aPage != null))
		{
			aVisit.setLastPageRendered( aPage.getPageName());
		}
	}

	/**
	 * override the super implementation so that we can have different exception
	 * pages for Composer vs. Viewer
	 */
	protected void activateExceptionPage(
		IRequestCycle cycle,
		ResponseOutputStream output,
		Throwable cause) throws ServletException
	{
		// we're in developer mode, so use default tapestry exception
		// presentation is all its glory
		if (PXApplication.getApplication().getConfiguration().isExceptionDisplayEnabled())
		{
			super.activateExceptionPage( cycle, output, cause);
		}
		else
		{
			try
			{
				IPage aPage = cycle.getPage();
				String aMessageSelector = Message.COMPOSER_EXCEPTION_MESSAGE;
				String anExceptionPageName = "Message";

				if (aPage instanceof ViewerAlbumPage)
				{
					aMessageSelector = Message.VIEWER_EXCEPTION_MESSAGE;
				}

				LOG.warn( getExceptionReport( cause));

				Message anExceptionPage = (Message) cycle.getPage( anExceptionPageName);

				anExceptionPage.setMessageSelector( aMessageSelector);

				cycle.activate( anExceptionPageName);

				this.renderResponse( cycle, output);
			}
			// fuck it, let Tapestry take over
			catch (Throwable t)
			{
				LOG.warn( t);

				super.activateExceptionPage( cycle, output, cause);
			}
		}
	}

	public IComponentMessagesSource createComponentStringsSource(
		RequestContext context)
	{
		return new PXComponentMessagesSource();
	}

	/**
	 * Invoked at the end of the request cycle to release any resources specific
	 * to the request cycle.
	 *  
	 */
	protected void cleanupAfterRequest(IRequestCycle cycle)
	{
		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
		if (aVisit != null)
		{
			aVisit.cleanupAfterRequest( cycle);
		}

		if(_killSession)
		{
         try
			{
				HttpSession session = cycle.getRequestContext().getSession();

				if (session != null)
				{
					session.invalidate();
				}
			}
			catch (IllegalStateException e)
			{
				LOG.warn(null, e);
			}			
		}
		
		super.cleanupAfterRequest( cycle);
	}

	/**
	 * creates different PXApplicationVisit types depending on the type of
	 * account; this may displace an existing, generic, PXApplicationVisit,
	 * depending on when it is called; we allow null account for the one special
	 */
	private PXApplicationVisit createVisit(
		PXUserAccount account_,
		IRequestCycle cycle_)
	{
		PXApplicationVisit createVisit = null;

		if ((account_ != null) && (cycle_ != null))
		{

			PXUserAccount.Type accountType = account_.getType();
			PXApplicationVisit currentVisit = (PXApplicationVisit) this.getVisit();

			if (accountType == PXUserAccount.Type.COMPOSER)
			{
				createVisit = new PXComposerVisit( account_, currentVisit);
			}
			else if (accountType == PXUserAccount.Type.VIEWER)
			{
				createVisit = new PXApplicationVisit( account_, currentVisit);
			}
			else
			{
				// how the hell did this happen?
				LOG.error( "unrecognized account type");
			}

			LOG.debug( "created visit: " + createVisit);

			// because this might (or might not) be the first time a visit
			// is created for this Engine. we need to mimic what is done in
			// the AbstractEngine createVisit method
			cycle_.getRequestContext().createSession();
			setStateful();
		}
		return createVisit;
	}

	/**
	 * @return null if the login succeeded, an error message otherwise
	 * 
	 * there is a special case where the application has not yet been configured;
	 * we allow anonymous (dummy) login for consistency with rest of app
	 */
	public String login(String username, String password, IRequestCycle cycle)
	{
		String login = null;
		PXApplicationConfiguration anAppConfiguration = PXApplicationConfiguration.getInstance();

		if (!anAppConfiguration.isConfigured())
		{
			PXUserAccount aDummyAccount = new PXUserAccount(
				"for setup",
				"for setup");

			aDummyAccount.setIsAdmin( Boolean.TRUE);

			this.setupVisitForAccount( aDummyAccount, cycle);

			LOG.info( "logged in dummy account: " + aDummyAccount);
		}
		else if ((anAppConfiguration.isLoginDisabled())
			&& (PXRequestContextUtility.isRequestFromLan( cycle.getRequestContext())))
		{
			PXUserAccount anAdminAccount = PXUserAccount.getAdminAccount();

			if (anAdminAccount != null)
			{
				this.setupVisitForAccount( anAdminAccount, cycle);

				LOG.info( "auto logged in admin account: " + anAdminAccount);
			}
		}
		else
		{
			if ((username != null) && (password != null))
			{
				PXUserAccount anUserAccount = PXUserAccount.fetchAccount(
					username,
					password,
					null);

				if (anUserAccount != null)
				{
					this.setupVisitForAccount( anUserAccount, cycle);
				}
				else
				{
					login = INVALID_USERNAMEPASSWORD;
				}
			}
			else
			{
				login = MISSING_USERNAMEPASSWORD;
			}
		}
		return login;
	}

	private void setupVisitForAccount(PXUserAccount account, IRequestCycle cycle)
	{
		if (account != null)
		{
			PXApplicationVisit aVisit = this.createVisit( account, cycle);

			this.setVisit( aVisit);

			if (aVisit instanceof PXComposerVisit)
			{
				String aSessionId = PXRequestCycleUtility.getSessionId( cycle);

				PXComposerVisit.setAuthenticatedSessionId(
					account.getUsername(),
					aSessionId);
			}

			LOG.info( "set visit: " + aVisit + " for account: '"
				+ account.getUsername() + "'");
		}
		else
		{
			String aMessage = "Internal screw up!! Null account!";
			LOG.warn( aMessage);
		}
	}

	public void logout(IRequestCycle cycle)
	{
		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

		if (aVisit != null)
		{
			String anUserName = aVisit.getUsername();

			if (aVisit instanceof PXComposerVisit)
			{
				PXComposerVisit.removeAuthenticatedSessionId( anUserName);
			}
		}

		this.killSession( cycle);
		this.setVisit( null);

	}

	/**
	 * extend the super implementation
	 */
	public void valueUnbound(HttpSessionBindingEvent event)
	{
		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

		if (aVisit != null)
		{
			aVisit.cleanupVisit( this);
		}

		super.valueUnbound( event);
	}

	/**
	 * extract same formatted output from throwable that the Tapestry exception
	 * page displays.
	 */
	private static String getExceptionReport(Throwable throwable)
	{
		String getExceptionReport = null;

		if (throwable != null)
		{
			ByteArrayOutputStream aBuffer = new ByteArrayOutputStream();
			PrintStream aCaptureStream = new PrintStream( aBuffer);

			new ExceptionAnalyzer().reportException( throwable, aCaptureStream);

			getExceptionReport = aBuffer.toString();
		}
		return getExceptionReport;
	}

}