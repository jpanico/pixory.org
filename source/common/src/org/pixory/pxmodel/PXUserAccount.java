// $Id: PXUserAccount.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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
package org.pixory.pxmodel;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXCipher;
import org.pixory.pxfoundation.PXPasswordGenerator;
import org.pixory.pxfoundation.SZQualifier;

/**
 */
public class PXUserAccount extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXUserAccount.class);

	public static final Boolean DEFAULT_IS_ADMIN = Boolean.FALSE;

	private static final byte AUTO_GENERATED_PASSWORD_LENGTH = 6;

	private String _username; //persistent
	/**
	 * cyphertext password
	 */
	private String _password; //persistent
	private String _clearPassword; // persistent
	private Boolean _isAdmin = DEFAULT_IS_ADMIN; //persistent
	private PXPerson _person;
	private Set _configurationValues;

	// derived
	private Type _type;

	public PXUserAccount()
	{
		this( null, null);
	}

	public PXUserAccount(String username, String clearPassword)
	{
		super( null);

		this.setUsername( username);
		this.setPasswordFromClear( clearPassword);
	}

	/**
	 * the Account is considered 'configured' if there is a non-null imageRoot
	 * value
	 */
	public static Boolean existsConfiguredAdminAccount()
	{
		Boolean exists = Boolean.FALSE;
		PXUserAccount anAdminAccount = getAdminAccount();

		if (anAdminAccount != null)
		{
			try
			{
				if (anAdminAccount.getConfiguration( PXConfigurationAttribute.IMAGE_ROOT) != null)
				{
					exists = Boolean.TRUE;
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return exists;
	}

	/**
	 * removes the IMAGE_ROOT configuration value from the admin account, if it
	 * exists
	 */
	public static void unconfigureAdminAccount()
	{
		PXUserAccount anAdminAccount = getAdminAccount();

		if (anAdminAccount != null)
		{
			anAdminAccount.setConfiguration(
				PXConfigurationAttribute.IMAGE_ROOT,
				null);

			saveAccount( anAdminAccount);
		}
	}

	/**
	 * right now there should be only 1 admin account; this method first tries to
	 * fetch the Account, and if it doesn't find anything it then creates an
	 * account and returns it
	 */
	public static PXUserAccount getAdminAccount()
	{
		PXUserAccount getAdminAccount = null;

		try
		{
			List someAccounts = fetchAccounts( null, null, Boolean.TRUE);
			if ((someAccounts != null) && (someAccounts.size() > 0))
			{
				if (someAccounts.size() == 1)
				{
					getAdminAccount = (PXUserAccount) someAccounts.get( 0);
				}
				else
				{
					String aMessage = "more than 1 admin account!";
					LOG.warn( aMessage);
				}
			}
			else
			{
				getAdminAccount = createAdminAccount();
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
		return getAdminAccount;
	}

	/**
	 * try to fetch it ( getViewerAccount() ) and if the fetch returns nothing,
	 * try to create it ( createViewerAccount() )
	 */
	public static PXUserAccount ensureViewerAccount(String emailAddress)
	{
		PXUserAccount ensureViewerAccount = null;

		if (emailAddress != null)
		{
			ensureViewerAccount = getViewerAccount( emailAddress);

			if (ensureViewerAccount == null)
			{
				ensureViewerAccount = createViewerAccount( emailAddress);
			}
		}
		return ensureViewerAccount;
	}

	/**
	 * N.B. a Viewer's username is always his email address.
	 * 
	 * @return null if no account matches the emailAddress/username or if the
	 *         matching account is not in the contact list of the admin user
	 */
	public static PXUserAccount getViewerAccount(String emailAddress)
	{
		PXUserAccount getViewerAccount = null;

		if (emailAddress != null)
		{
			try
			{
				List someAccounts = fetchAccounts(
					emailAddress,
					null,
					Boolean.FALSE);
				if ((someAccounts != null) && (someAccounts.size() > 0))
				{
					if (someAccounts.size() == 1)
					{
						PXUserAccount anAccount = (PXUserAccount) someAccounts.get( 0);
						PXPerson aPerson = anAccount.getPerson();
						if ((aPerson != null) && (aPerson.isContactOfAdmin()))
						{
							getViewerAccount = anAccount;
						}
					}
					else
					{
						String aMessage = "more than 1 account for same username: "
							+ emailAddress;
						LOG.warn( aMessage);
					}
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return getViewerAccount;
	}

	/**
	 * creates and saves a UserAccount attached to existing PXPerson in the
	 * admin's contact list
	 * 
	 * @param emailAddress
	 *           of the viewer, who must be a contact of the admin user
	 * @return the newly created PXUserAccount, or null if there is no matching
	 *         emailAddress in the admin's contact list. The new PXUserAccount
	 *         has username = emailAddress and a randomly assigned clear
	 *         password; all this action takes place in the threadSession
	 */
	static PXUserAccount createViewerAccount(String emailAddress)
	{
		PXUserAccount createViewerAccount = null;

		if (emailAddress != null)
		{
			PXUserAccount anAdminAccount = PXUserAccount.getAdminAccount();
			if (anAdminAccount != null)
			{
				PXPerson anAdmin = anAdminAccount.getPerson();
				if (anAdmin != null)
				{
					PXPerson aViewer = anAdmin.getContactForPrimaryAddress( emailAddress);
					if (aViewer != null)
					{
						String aPassword = PXPasswordGenerator.generate( AUTO_GENERATED_PASSWORD_LENGTH);

						createViewerAccount = new PXUserAccount( emailAddress, null);
						createViewerAccount.storeClearPassword( aPassword);

						Transaction aTransaction = null;

						try
						{
							Session aSession = PXObjectStore.getInstance().getThreadSession();
							aTransaction = aSession.beginTransaction();

							aViewer.setUserAccont( createViewerAccount);

							aTransaction.commit();
						}
						catch (Exception e)
						{
							LOG.warn( null, e);

							if (aTransaction != null)
							{
								try
								{
									aTransaction.rollback();
								}
								catch (Exception f)
								{
								}
							}
							createViewerAccount = null;
						}
					}
				}
			}
		}
		return createViewerAccount;
	}

	/**
	 * convenience method that calls fetchAccounts, but returns at most 1
	 */
	public static PXUserAccount fetchAccount(
		String username,
		String clearPassword,
		Boolean isAdmin)
	{
		PXUserAccount fetchAccount = null;
		List someAccounts = fetchAccounts( username, clearPassword, isAdmin);

		if ((someAccounts != null) && (someAccounts.size() == 1))
		{
			fetchAccount = (PXUserAccount) someAccounts.get( 0);
		}
		return fetchAccount;
	}

	/**
	 * uses the thread Session XXX. Watch out!! This uses Criteria interface,
	 * which has some serious bugs associated with it/
	 * RP: So why use it? And does this still hold true for Hibernate3.1?
	 */
	public static List fetchAccounts(
		String username,
		String clearPassword,
		Boolean isAdmin)
	{
		List fetchAccounts = null;
		try
		{
			Session aSession = PXObjectStore.getInstance().getThreadSession();
			Criteria aCriteria = aSession.createCriteria( PXUserAccount.class);

			if (username != null)
			{
				aCriteria.add( Expression.eq( "username", username));
			}
			if (clearPassword != null)
			{
				String aCipherPassword = PXCipher.getCipherText( clearPassword);
				aCriteria.add( Expression.eq( "password", aCipherPassword));
			}
			if (isAdmin != null)
			{
				aCriteria.add( Expression.eq( "isAdmin", isAdmin));
			}

			fetchAccounts = aCriteria.list();
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}

		return fetchAccounts;
	}

	/**
	 * convenience method that calls fetchAccounts, but returns at most 1
	 */
	public static PXUserAccount fetchAccount(String accountId)
	{
		PXUserAccount fetchAccount = null;

		if (accountId != null)
		{
			try
			{
				Session aSession = PXObjectStore.getInstance().getThreadSession();

				fetchAccount = (PXUserAccount) aSession.load(
					PXUserAccount.class,
					accountId);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return fetchAccount;
	}

	/**
	 * commits any changes in the argument to the DB in a single transaction
	 * using the Thread Session
	 */
	public static void saveAccount(PXUserAccount userAccount)
	{
		if (userAccount != null)
		{
			try
			{
				Session aSession = PXObjectStore.getInstance().getThreadSession();
				Transaction aTransaction = aSession.beginTransaction();

				aSession.saveOrUpdate( userAccount);
				aTransaction.commit();
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
	}

	/**
	 * @return a newly created admin account that has related person and primary
	 *         email address references. The returned object is _not_ known to
	 *         Hibernate
	 */
	private static PXUserAccount createAdminAccount()
	{
		PXUserAccount createAdminAccount = new PXUserAccount();
		PXEmailAddress anAddress = new PXEmailAddress();
		PXPerson aPerson = new PXPerson( null, anAddress);

		aPerson.setUserAccont( createAdminAccount);
		createAdminAccount.setIsAdmin( Boolean.TRUE);

		return createAdminAccount;
	}

	//	====================================================
	//	Persistent bean properties
	//	----------------------------------------------------

	/**
	 * the encrypted password
	 */
	public void setPassword(String password)
	{
		_password = password;
	}

	/**
	 * the encrypted password
	 */
	public String getPassword()
	{
		return _password;
	}

	public String getClearPassword()
	{
		return _clearPassword;
	}

	public void setClearPassword(String clearPassword)
	{
		_clearPassword = clearPassword;
	}

	public String getUsername()
	{
		return _username;
	}

	public void setUsername(String username)
	{
		_username = username;
	}

	public PXPerson getPerson()
	{
		return _person;
	}

	public Boolean getIsAdmin()
	{
		return _isAdmin;
	}

	public void setIsAdmin(Boolean isAdmin)
	{
		_isAdmin = isAdmin;
	}

	public void setPerson(PXPerson person)
	{
		_person = person;
	}

	public Set getConfigurationValues()
	{
		return _configurationValues;
	}

	public void setConfigurationValues(Set configurationValues)
	{
		_configurationValues = configurationValues;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	//	====================================================
	//	custom logic
	//	----------------------------------------------------
	/**
	 * set the clear and cypher password properties from the supplied clear. For
	 * users who store their passwords in both forms so admin can see
	 */
	public void storeClearPassword(String clearPassword)
	{
		this.setPasswordFromClear( clearPassword);
		this.setClearPassword( clearPassword);
	}

	public Type getType()
	{
		if (_type == null)
		{
			_type = Type.VIEWER;

			Boolean isAdmin = this.getIsAdmin();
			if ((isAdmin != null) && (isAdmin.booleanValue() == true))
			{
				_type = Type.COMPOSER;
			}
		}
		return _type;
	}

	/**
	 * encrypts the clearPassword argument and then calls setPassword
	 */
	public void setPasswordFromClear(String clearPassword)
	{
		if (clearPassword != null)
		{
			String aCipherPassword = PXCipher.getCipherText( clearPassword);

			this.setPassword( aCipherPassword);
		}
	}

	public Object getConfiguration(PXConfigurationAttribute attribute)
	{
		Object getConfiguration = null;

		if (attribute != null)
		{
			try
			{
				Set someConfigurationValues = this.getConfigurationValues();
				if ((someConfigurationValues != null)
					&& (someConfigurationValues.size() > 0))
				{
					SZQualifier aQualifier = new SZQualifier.KeyValue(
						"attribute",
						SZQualifier.Equal,
						attribute);
					Collection someMatching = SZQualifier.filteredCollectionWithQualifier(
						someConfigurationValues,
						aQualifier);
					if (someMatching != null)
					{
						if (someMatching.size() == 1)
						{
							PXConfigurationValue aValue = (PXConfigurationValue) someMatching.iterator().next();
							getConfiguration = aValue.getValue();
						}
						else
						{
							String aMessage = "cannot have more than one value for attribute: "
								+ attribute;
							throw new PXObjectStoreException( aMessage);
						}
					}
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		else
		{
			String aMessage = "PXUserAccount.getConfigurationAttribute does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
		return getConfiguration;
	}

	/**
	 * 
	 * @param attribute
	 * @param Value--
	 *           null to remove any existing configuration value
	 */
	public void setConfiguration(PXConfigurationAttribute attribute, Object value)
	{
		if (attribute != null)
		{
			try
			{
				if (value != null)
				{
					PXConfigurationValue aConfigurationValue = this.getConfigurationValue( attribute);
					if (aConfigurationValue != null)
					{
						aConfigurationValue.setValue(
							aConfigurationValue.getAttribute(),
							value);
					}
					else
					{
						aConfigurationValue = new PXConfigurationValue(
							attribute,
							value);
						this.addConfigurationValue( aConfigurationValue);
					}
				}
				else
				{
					this.removeConfigurationValue( attribute);
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		else
		{
			String aMessage = "PXUserAccount.setConfigurationValue does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	private void addConfigurationValue(PXConfigurationValue aConfigurationValue)
	{
		if (aConfigurationValue != null)
		{
			Set allValues = this.getConfigurationValues();
			if (allValues == null)
			{
				allValues = new HashSet();
				this.setConfigurationValues( allValues);
			}
			allValues.add( aConfigurationValue);
		}
	}

	private PXConfigurationValue getConfigurationValue(
		PXConfigurationAttribute attribute) throws PXObjectStoreException
	{
		PXConfigurationValue getConfigurationValue = null;

		if (attribute != null)
		{
			Set someConfigurationValues = this.getConfigurationValues();
			if ((someConfigurationValues != null)
				&& (someConfigurationValues.size() > 0))
			{
				SZQualifier aQualifier = new SZQualifier.KeyValue(
					"attribute",
					SZQualifier.Equal,
					attribute);
				Collection someMatching = SZQualifier.filteredCollectionWithQualifier(
					someConfigurationValues,
					aQualifier);
				if (someMatching != null)
				{
					if (someMatching.size() == 1)
					{
						getConfigurationValue = (PXConfigurationValue) someMatching.iterator().next();
					}
					else
					{
						String aMessage = "cannot have more than one value for attribute: "
							+ attribute;
						throw new PXObjectStoreException( aMessage);
					}
				}
			}
		}
		return getConfigurationValue;
	}

	/**
	 * hibernate persistence through reachability model does not extend to
	 * deletion, so target configurationValue (if it exists) must be explicitly
	 * removed from the Session
	 * 
	 * @throws PXObjectStoreException
	 */
	private void removeConfigurationValue(PXConfigurationAttribute attribute)
		throws PXObjectStoreException
	{
		if (attribute != null)
		{
			PXConfigurationValue aValue = this.getConfigurationValue( attribute);
			if (aValue != null)
			{
				Set allValues = this.getConfigurationValues();
				allValues.remove( aValue);

				Session aSession = PXObjectStore.getInstance().getThreadSession();

				if (aSession != null)
				{
					try
					{
						aSession.delete( aValue);
					}
					catch (HibernateException e)
					{
						LOG.warn( null, e);
						throw new PXObjectStoreException( e);
					}
				}
			}
		}
		else
		{
			String aMessage = "PXUserAccount.removeConfigurationValue does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( super.toString());

		aBuffer.append( " { username=" + this.getUsername() + " }");

		return aBuffer.toString();
	}

	/**
	 * typesafe enum that specifies the type of PXUserAccount
	 */
	public static class Type extends Object
	{
		private static final Log LOG = LogFactory.getLog( Type.class);

		private static final int COMPOSER_INT_VALUE = 0;
		private static final int VIEWER_INT_VALUE = 1;

		public static final Type COMPOSER = new Type(
			COMPOSER_INT_VALUE,
			"Composer");
		public static final Type VIEWER = new Type( VIEWER_INT_VALUE, "Viewer");

		private static final Type[] MEMBERS = { COMPOSER, VIEWER };

		private int _intValue;
		private String _stringValue;

		public static Type valueOf(String stringValue)
		{
			Type valueOf = null;

			if ((stringValue != null) && (MEMBERS != null) && (MEMBERS.length > 0))
			{
				for (int i = 0; i < MEMBERS.length; i++)
				{
					String aMemberString = MEMBERS[i].toString();
					if (aMemberString != null)
					{
						if (aMemberString.equals( stringValue))
						{
							valueOf = MEMBERS[i];
						}
					}
				}
			}
			return valueOf;
		}

		private Type(int intValue, String stringValue)
		{
			_intValue = intValue;
			_stringValue = stringValue;
		}

		private int getIntValue()
		{
			return _intValue;
		}

		public boolean equals(Object object)
		{
			boolean equals = false;

			if (this == object)
			{
				equals = true;
			}
			else if (object.getClass() == this.getClass())
			{
				Type aType = (Type) object;
				int aTypeValue = aType.getIntValue();
				int thisTypeValue = this.getIntValue();

				equals = (aTypeValue == thisTypeValue);
			}
			return equals;
		}

		public String toString()
		{
			return _stringValue;
		}
	}

}