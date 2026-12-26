/// $Id: PXAlbumPageService.java,v 1.2 2005/02/05 02:29:40 jpanico Exp $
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

package org.pixory.pxapplication.components;



import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.ApplicationRuntimeException;
import org.apache.tapestry.IComponent;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.AbstractService;
import org.apache.tapestry.engine.IEngineServiceView;
import org.apache.tapestry.engine.ILink;
import org.apache.tapestry.link.StaticLink;
import org.apache.tapestry.request.RequestContext;
import org.apache.tapestry.request.ResponseOutputStream;
import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConfiguration;
import org.pixory.pxfoundation.PXInvocation;
import org.pixory.pxfoundation.PXMethodNotImplementedException;
import org.pixory.pxmodel.PXSettings;
import org.pixory.pxtapestry.PXRequestContextUtility;

import javax.servlet.ServletException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * For linking to ViewerAlbumPage pages
 * 
 * works like ExternalService/Link/Page, with these notable differences:
 * 
 * a) activateAlbumPage is called <em>before</em> validate b) the service has
 * knowledge of the ApplicationConfiguration, and will use "wanHostname"/port in
 * generated URLs where appropriate c) The service not only activates the target
 * page, but can also invoke a listener method on it, like DirectLink/Service,
 * before rendering
 */
public class PXAlbumPageService extends AbstractService
{
     private static final Log LOG = LogFactory.getLog( PXAlbumPageService.class);

    public static final String NAME = "pxalbumpage";

    public void service(
        IEngineServiceView engine_,
        IRequestCycle cycle_,
        ResponseOutputStream output_)
        throws ServletException, IOException
    {
        String[] context = this.getServiceContext( cycle_.getRequestContext());

        if ((context == null) || (context.length < 1) || (context.length > 2))
        {
            String message = "wrong number of context parameters for service: "
                + this.getName();

            throw new ApplicationRuntimeException( message);
        }

        String targetPageName = context[0];
        PXAlbumPage targetPage = null;

        try
        {
            targetPage = (PXAlbumPage) cycle_.getPage( targetPageName);
        }
        catch (ClassCastException ex)
        {
            String message = "page: " + targetPage + " is not compatible with the expected interface for this service: " + PXAlbumPage.class;
            throw new ApplicationRuntimeException( message, ex);
        }

        Object[] parameters = this.getParameters(cycle_);

        cycle_.setServiceParameters(parameters);

        String albumId = null;
        Integer albumPageNumber = null;

        if( (parameters != null) && (parameters.length > 0) )
        {
            albumId = (String)parameters[0];

            if (parameters.length > 1)
            {
                albumPageNumber = new Integer( (String)parameters[1]);
            }
        }

        targetPage.activateAlbumPage(albumId, albumPageNumber, cycle_);

        cycle_.activate(targetPage);

        if (context.length == 2)
        {
            String listenerMethodName = context[1];
            Object[] listenerArgs = { cycle_ };
            PXInvocation listenerInvocation = new PXInvocation(
                listenerMethodName,
                listenerArgs);

            try
            {
                listenerInvocation.invoke( targetPage);
            }
            catch (Exception e)
            {
                String message = "could invoke listener method: "
                    + listenerMethodName + " on target page: " + targetPageName;
                throw new ApplicationRuntimeException( message, e);
            }
        }

        // Render the response.
        engine_.renderResponse(cycle_, output_);
    }

    /**
     * I don't understand why this is in the IEngineService Interface. It does
     * not look generalized enough to me, and it is only called by the
     * corresponding Component anyhow.
     */
    public ILink getLink(
        IRequestCycle cycle_,
        IComponent component_,
        Object[] parameters_)
    {
        String message = "You should be using getLink(IRequestCycle,IComponent,String, String, Object[]) instead";
        throw new PXMethodNotImplementedException( message);
    }

    public static String constructUrl(
        IRequestCycle cycle_,
        IComponent component_,
        String targetPageName_,
        String listenerMethodName_,
        String albumId_,
        Integer albumPageNumber_,
        boolean forceWan_)
    {
        String constructUrl = null;

        if (targetPageName_ == null)
        {
            String message = "Missing required parameter 'targetPageName_'";

            throw new ApplicationRuntimeException( message, component_, null, null);
        }

        if (albumId_ == null)
        {
            String message = "Missing required parameter 'albumId_'";

            throw new ApplicationRuntimeException( message, component_, null, null);
        }

        List contextList = new ArrayList();

        contextList.add( targetPageName_);

        if (listenerMethodName_ != null)
        {
            contextList.add( listenerMethodName_);
        }

        String[] context = new String[contextList.size()];

        context = (String[]) contextList.toArray( context);

        List parameterList = new ArrayList();

        parameterList.add( albumId_);

        if (albumPageNumber_ != null)
        {
            parameterList.add( albumPageNumber_.toString());
        }

        String[] parameters = new String[parameterList.size()];

        parameters = (String[]) parameterList.toArray( parameters);

        PXAlbumPageService service = (PXAlbumPageService) cycle_.getEngine().getService(
            NAME);
        ILink link = service.constructLink(
            cycle_,
            NAME,
            context,
            parameters,
            false);

        if (link != null)
        {
            RequestContext requestContext = cycle_.getRequestContext();
            boolean forWan = !PXRequestContextUtility.isRequestFromLan( requestContext);

            if (forceWan_ || forWan)
            {
                PXApplication application = PXApplication.getApplication();
                PXApplicationConfiguration configuration = application.getConfiguration();

                String wanHostname = PXSettings.getSettings().getWanHostname();
                Integer wanPortInteger = configuration.getWanPort();
                int wanPort = 0;

                if (wanPortInteger != null)
                {
                    wanPort = wanPortInteger.intValue();
                }

                constructUrl = link.getAbsoluteURL(
                    requestContext.getScheme(),
                    wanHostname,
                    wanPort,
                    null,
                    true);
            }
            else
            {
                constructUrl = link.getAbsoluteURL();
            }
        }

        return constructUrl;
    }

    public ILink getLink(
        IRequestCycle cycle_,
        IComponent component_,
        String targetPageName_,
        String listenerMethodName_,
        String albumId_,
        Integer albumPageNumber_,
        boolean forceWan_)
    {
        ILink getLink = null;
        String url = constructUrl(
            cycle_,
            component_,
            targetPageName_,
            listenerMethodName_,
            albumId_,
            albumPageNumber_,
            forceWan_);

        if (url != null)
        {
            getLink = new StaticLink( url);
        }
        return getLink;
    }

    public String getName()
    {
        return NAME;
    }
}