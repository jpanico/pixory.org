// $Id: PXApplicationMailer.java,v 1.2 2005/02/05 02:29:42 jpanico Exp $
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

package org.pixory.pxapplication.net;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.pixory.pxfoundation.PXConfiguration;
import org.pixory.pxfoundation.SZNotification;
import org.pixory.pxmodel.PXSettings;
import org.pixory.pxnet.PXMailSender;

import javax.mail.MessagingException;
import java.util.List;
import java.util.Properties;

/**
 * A little Singleton that adapts PXMailSender to the configuration requirements
 * of the PXApplication environment
 */
public class PXApplicationMailer implements SZNotification.Observer
{
    private static final Log LOG = LogFactory.getLog( PXApplicationMailer.class);

    private static PXApplicationMailer _instance;

    private PXApplicationMailer()
    {
        SZNotification.Center.defaultCenter().addObserver(
            this,
            PXConfiguration.NOTIFICATION_NAME_DID_CHANGE,
            null);
    }

    public static PXApplicationMailer getInstance()
    {
        if (_instance == null)
        {
            _instance = new PXApplicationMailer();
        }
        return _instance;
    }

    /**
     * @see org.pixory.pxfoundation.SZNotification.Observer#notify(SZNotification)
     */
    public void notify(SZNotification aNotification)
    {
        if (aNotification.name().equals(
            PXConfiguration.NOTIFICATION_NAME_DID_CHANGE))
        {
            PXMailSender.clearConfiguration();
            LOG.info( "configuration changed");
        }
    }

    public boolean isEnabled()
    {
        boolean isEnabled = false;

        if (PXMailSender.isConfigured())
        {
            isEnabled = true;
        }
        else
        {
            if (this.configureMailSender())
            {
                isEnabled = true;
            }
        }
        return isEnabled;
    }

    public boolean send(
        String to,
        String from,
        String subject,
        List bodyParts,
        String multipartType) throws MessagingException
    {
        boolean send = false;

        if (this.isEnabled())
        {
            PXMailSender.send( to, from, subject, bodyParts, multipartType);
            send = true;
        }
        else
        {
            throw new IllegalStateException( "PXApplicationMailer is not enabled");
        }
        return send;
    }

    public boolean send(
        String to,
        String from,
        String subject,
        String messageText) throws MessagingException
    {
        boolean send = false;

        if (this.isEnabled())
        {
            PXMailSender.send( to, from, subject, messageText);
            send = true;
        }
        else
        {
            throw new IllegalStateException( "PXApplicationMailer is not enabled");
        }
        return send;
    }

    private boolean configureMailSender()
    {
        boolean configureMailSender = false;
        PXSettings settings = PXSettings.getSettings();

        String aMailHost = settings.getSmtphost();

        if (aMailHost != null)
        {
            Boolean anSmtpAuth = settings.getAuthenticate();
            String anSmtpAuthUsername = settings.getSmtpuser();
            String anSmtpAuthPassword = settings.getSmtppass();
            Properties someMailProperties = new Properties();

            someMailProperties.put( PXMailSender.MAIL_HOST_KEY, aMailHost);

            if (anSmtpAuth != null)
            {
                someMailProperties.put(
                    PXMailSender.MAIL_AUTH_KEY,
                    anSmtpAuth.toString());
            }
            if (anSmtpAuthUsername != null)
            {
                someMailProperties.put(
                    PXMailSender.MAIL_AUTH_USERNAME_KEY,
                    anSmtpAuthUsername);
            }
            if (anSmtpAuthPassword != null)
            {
                someMailProperties.put(
                    PXMailSender.MAIL_AUTH_PASSWORD_KEY,
                    anSmtpAuthPassword);
            }

            PXMailSender.setConfiguration( someMailProperties);
            configureMailSender = true;
        }
        return configureMailSender;
    }

}