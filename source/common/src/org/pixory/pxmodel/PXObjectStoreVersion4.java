package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Arrays;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * This version introduces 2 database changes
 * It introduces 1 new class which contains system information.
 * And it adds a new shutdown procedure. Of course this does not need  a database
 * update. However the next Pixory will check if the previous is used.
 * @author Ronald Pulleman
 */
public class PXObjectStoreVersion4 extends PXObjectStoreVersion
{
    private static final int DEFAULT_SERVLET_PORT = 8081;
    private static final int DEFAULT_FTP_PORT = 9091;
    private static final Log LOG = LogFactory.getLog( PXObjectStoreVersion4.class);

    private static PXObjectStoreVersion4 _instance = new PXObjectStoreVersion4();

    private List _addedPersistentClasses = Arrays.asList( new Object[] {
      PXSettings.class
    });

    private PXObjectStoreVersion4()
    {
    }

    public static PXObjectStoreVersion4 getInstance()
    {
        return PXObjectStoreVersion4._instance;
    }

    List getAddedPersistentClasses()
    {
        return _addedPersistentClasses;
    }

    protected void applyDML(PXObjectStore objectStore)
    {
        try
        {
            this.copyPrefsToDB(objectStore);
        }
        catch (Exception e)
        {
            PXObjectStoreVersion4.LOG.warn( null, e);
        }
    }

    private void copyPrefsToDB(PXObjectStore objectStore)
            	throws HibernateException, PXObjectStoreException
    {

	   Session aSession = objectStore.createSession();
	   Transaction aTransaction = aSession.beginTransaction();
       PXSettings settings = new PXSettings();

       // The imagefolder and ignoredirectories was stored previously with the adminuser. This is changed.
       // So we are going to convert
       String findQuery = "from org.pixory.pxmodel.PXUserAccount as userAccount where userAccount.isAdmin = TRUE";
	   List someUsers = aSession.createQuery(findQuery).list();

	   if ((someUsers != null) && (someUsers.size() > 0))
       {
          PXUserAccount adminUser = (PXUserAccount)someUsers.get(0);
          String imageFolder = (String)adminUser.getConfiguration(PXConfigurationAttribute.IMAGE_ROOT);
          String ignoreDirs = (String)adminUser.getConfiguration(PXConfigurationAttribute.IGNORE_DIRECTORIES);
          settings.setImageDirectory(imageFolder);
          settings.setIgnoreDirectories(ignoreDirs);
          // and we clear the old value.
          adminUser.setConfiguration(PXConfigurationAttribute.IMAGE_ROOT,"");
          adminUser.setConfiguration(PXConfigurationAttribute.IGNORE_DIRECTORIES,""); 
          aSession.saveOrUpdate(adminUser);
       }

       // We transfer all preferences to the PXSettings
       // We don't use the default classes since this would create a dependency with pxfoundation package
       Preferences node = Preferences.userRoot().node("{default}/[pixory]");

       String allow = node.get("allowComposerWanLogin","false");
       settings.setAllowComposerWanlogin(Boolean.valueOf(allow));

       String authenticate = node.get("smtpAuthenticate","false");
       settings.setAuthenticate(Boolean.valueOf(authenticate));

       String backthumb = node.get("enableBackgroundThumbnailing","false");
       settings.setEnableBackthumb(Boolean.valueOf(backthumb));

       Integer ftpPort = new Integer(node.getInt("ftpPort",DEFAULT_FTP_PORT));
       settings.setFtpPort(ftpPort);

       String installed = node.get("installed","false");
       settings.setInstalled(Boolean.valueOf(installed));

       String maskWan = node.get("maskWanPort","false");
       settings.setMaskWanPort(Boolean.valueOf(maskWan));

       Integer servletPort = new Integer(node.getInt("servletPort", DEFAULT_SERVLET_PORT));
       settings.setServletPort(servletPort);

       String smtpHost = node.get("smtpHost","");
       settings.setSmtphost(smtpHost);

       String smtpPass = node.get("smtpPassword","");
       settings.setSmtppass(smtpPass);

       String smtpUser = node.get("smtpUsername","");
       settings.setSmtpuser(smtpUser);

       String wanHostname = node.get("wanHostname","");
       settings.setWanHostname(wanHostname);

       aSession.save(settings);

	   aTransaction.commit();
	   aSession.close();

    }
}
