package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Persistent class that contains the global settings of Pixory. There is only 1 row
 * @author Ronald Pulleman
 */
public class PXSettings extends PXPersistentObject
{
    private static final Log LOG = LogFactory.getLog( PXSettings.class);

    private String _imageDirectory;        //old: from AdminUser.PXConfiguration

    private String _ignoreDirectories;     //   old: from AdminUser.PXConfiguration

    private String _smtphost;              //   old: from Prefs
    private String _smtpuser;              //   old: from Prefs
    private String _smtppass;              //   old: from Prefs
    private Boolean _authenticate;         //   old: from Prefs
    private Boolean _allowComposerWanlogin; //   old: from Prefs
    private Boolean _enableBackthumb;       //   old: from Prefs
    private Integer _ftpPort;               //   old: from Prefs
    private Boolean _installed;             //   old: from Prefs
    private Boolean _maskWanPort;           //   old: from Prefs
    private Integer _servletPort;           //   old: from Prefs
    private String  _wanHostname;           //   old: from Prefs


    public PXSettings()
    {
        this( null);
    }

    public PXSettings(String id)
    {
        super( id);
    }


    public String getImageDirectory() {
        return _imageDirectory;
    }

    public void setImageDirectory(String _imageDirectory) {
        this._imageDirectory = _imageDirectory;
    }

    public String getIgnoreDirectories() {
        return _ignoreDirectories;
    }

    public void setIgnoreDirectories(String ignoreDirectories) {
        this._ignoreDirectories = ignoreDirectories;
    }

    public String getSmtphost() {
        return _smtphost;
    }

    public void setSmtphost(String _smtphost) {
        this._smtphost = _smtphost;
    }

    public String getSmtpuser() {
        return _smtpuser;
    }

    public void setSmtpuser(String _smtpuser) {
        this._smtpuser = _smtpuser;
    }

    public String getSmtppass() {
        return _smtppass;
    }

    public void setSmtppass(String _smtppass) {
        this._smtppass = _smtppass;
    }

    public Boolean getAuthenticate() {
        return _authenticate;
    }

    public void setAuthenticate(Boolean _authenticate) {
        this._authenticate = _authenticate;
    }

    public Boolean getAllowComposerWanlogin() {
        return _allowComposerWanlogin;
    }

    public void setAllowComposerWanlogin(Boolean _allowComposerWanlogin) {
        this._allowComposerWanlogin = _allowComposerWanlogin;
    }

    public Boolean getEnableBackthumb() {
        return _enableBackthumb;
    }

    public void setEnableBackthumb(Boolean _enableBackthumb) {
        this._enableBackthumb = _enableBackthumb;
    }

    public Integer getFtpPort() {
        return _ftpPort;
    }

    public void setFtpPort(Integer _ftpPort) {
        this._ftpPort = _ftpPort;
    }

    public Boolean getInstalled() {
        return _installed;
    }

    public void setInstalled(Boolean _installed) {
        this._installed = _installed;
    }

    public Boolean getMaskWanPort() {
        return _maskWanPort;
    }

    public void setMaskWanPort(Boolean _maskWanPort) {
        this._maskWanPort = _maskWanPort;
    }

    public Integer getServletPort() {
        return _servletPort;
    }

    public void setServletPort(Integer _servletPort) {
        this._servletPort = _servletPort;
    }

    public String getWanHostname() {
        return _wanHostname;
    }

    public void setWanHostname(String _wanHostname) {
        this._wanHostname = _wanHostname;
    }

    /**
     * This method fetches the one instance of settings
     *
     */
    public static PXSettings getSettings(){
        PXSettings setting = null;

        try{
		  Session aSession = PXObjectStore.getInstance().createSession();
          Criteria aCriteria = aSession.createCriteria(PXSettings.class);
          List settings = aCriteria.list();
          setting = (PXSettings)settings.get(0);
          PXObjectStore.getInstance().closeThreadSession();
        }
        catch (Exception e)
		{
			LOG.warn( null, e);
		}
        return setting;
    }

    /**
     * This method updates the one instance of settings
     *
     */
    public static void updateSettings(PXSettings settings) {
        try{
           Session aSession = PXObjectStore.getInstance().createSession();
           Transaction transaction = aSession.beginTransaction();
           aSession.update(settings);
           transaction.commit();
           aSession.close();
        }
        catch (Exception e)
		{
			LOG.warn( null, e);
		}
    }

    /**
     * This method clears the imagefolder. This will trigger a new configuration, where
     * the user can reenter all (including a new password)
     *
     */
	public static void unconfigure() {
		PXSettings settings = PXSettings.getSettings();
		settings.setImageDirectory("");
		PXSettings.updateSettings(settings);
	}
}
