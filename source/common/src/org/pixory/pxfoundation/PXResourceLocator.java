// $Id: PXResourceLocator.java,v 1.2 2004/11/25 11:18:19 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * N.B. this guy caches locale hierarchies only 
 */
public class PXResourceLocator extends Object
{
	private static final Log LOG = LogFactory.getLog( PXResourceLocator.class);

	/**
	 * key is a starting locale, and value is the List of locales comprising the 
	 * corresponding hierarchy
	 */
	private static HashMap _localeHierarchyCache = new HashMap();
	
	private PXResourceLocator()
	{
	}

	/**
	 * @param locale_ if null, will use the default Locale
	 * @param classLoader_ if null, will use the receivers classLoader
	 * @return note carefully that the locale in the returned PXResourceLocation
	 * will not necessarily match the locale_ parameter; it could be a "fall through"
	 * locale.
	 */
	public static PXResourceLocation locateFirst(
		String name_,
		Locale locale_,
		ClassLoader classLoader_)
	{
		PXResourceLocation locateFirst = null;
		
		Validate.notNull(name_);
		
		Locale locale = locale_;
		
		if( locale == null)
		{
			locale = Locale.getDefault();
		}
		
		List localeHierarchy = getLocaleHierarchy(locale);
		
		if( localeHierarchy != null)
		{
			Iterator localeIterator = localeHierarchy.iterator();
			while(localeIterator.hasNext())
			{
				Locale searchLocale = (Locale)localeIterator.next();
				locateFirst = locateResource(name_, searchLocale, classLoader_);
				
				if( locateFirst != null)
				{
					break;
				}
			}
		}
		return locateFirst;
	}

	public static PXResourceLocation[] locateAll(
		String name_,
		Locale locale_,
		ClassLoader classLoader_)
	{
		PXResourceLocation[] locateAll = null;
		
		Validate.notNull(name_);
		
		Locale locale = locale_;
		
		if( locale == null)
		{
			locale = Locale.getDefault();
		}
		
		List localeHierarchy = getLocaleHierarchy(locale);
		
		if (localeHierarchy != null)
		{
			ArrayList located = new ArrayList( localeHierarchy.size());

			Iterator localeIterator = localeHierarchy.iterator();
			while (localeIterator.hasNext())
			{
				Locale searchLocale = (Locale) localeIterator.next();
				PXResourceLocation location = locateResource(
					name_,
					searchLocale,
					classLoader_);

				if (location != null)
				{
					located.add( location);
				}
			}
			
			if( located.size() > 0)
			{
				locateAll = new PXResourceLocation[located.size()];
				locateAll = (PXResourceLocation[])located.toArray(locateAll);
			}
		}
		return locateAll;
	}

	private static PXResourceLocation locateResource(
		String name_,
		Locale locale_,
		ClassLoader loader_)
	{
		PXResourceLocation locateResource = null;

		// LOG.debug("name_: " + name_ + " locale_: " + locale_);
		
		if (name_ != null) 
		{
			ClassLoader loader = loader_;

			if (loader == null)
			{
				loader = PXResourceLocator.class.getClassLoader();
			}

			String localizedName = getLocalizedResourceName( name_, locale_);

			if (localizedName != null)
			{
				URL resourceURL = loader.getResource( localizedName);

				if (resourceURL != null)
				{
					locateResource = new PXResourceLocation( name_, locale_, loader);
					locateResource.setUrl(resourceURL);
				}
			}
		}
		
		// LOG.debug("located: " + locateResource);
		
		return locateResource;
	}
	
	private static String getLocalizedResourceName(
		String resourceName_,
		Locale locale_)
	{
		String getLocalized = null;

		LOG.debug( "resourceName_: " + resourceName_ + " locale_: " + locale_);

		if (resourceName_ != null)
		{
			String baseName = StringUtils.substringBefore(
				resourceName_,
				PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR);
			String filenameExtension = StringUtils.substringAfter(
				resourceName_,
				PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR);

			LOG.debug( "baseName: " + baseName);
			LOG.debug( "filenameExtension: " + filenameExtension);

			StringBuffer buffer = new StringBuffer();

			buffer.append( baseName);

			if (locale_ != null)
			{
				String language = StringUtils.trimToNull( locale_.getLanguage());
				if (language != null)
				{
					buffer.append( "_" + language);

					String country = StringUtils.trimToNull( locale_.getCountry());
					if (country != null)
					{
						buffer.append( "_" + country);

						String variant = StringUtils.trimToNull( locale_.getVariant());
						if (variant != null)
						{
							buffer.append( "_" + variant);
						}
					}
				}
			}
			buffer.append( PXPathUtility.FILE_NAME_EXTENSION_SEPARATOR
				+ filenameExtension);

			getLocalized = buffer.toString();

			LOG.debug( "getResourceFileName: " + getLocalized);
		}
		return getLocalized;
	}
	
	private static synchronized List getLocaleHierarchy(Locale startingLocale_)
	{
		Object getLocaleHierarchy = null;

		if (startingLocale_ != null)
		{
			getLocaleHierarchy = _localeHierarchyCache.get(startingLocale_);
			if( getLocaleHierarchy == null)
			{
				getLocaleHierarchy = createLocaleHierarcy(startingLocale_);
				if( getLocaleHierarchy == null)
				{
					getLocaleHierarchy = ObjectUtils.NULL;
				}
				_localeHierarchyCache.put( startingLocale_, getLocaleHierarchy);
			}
			
			if( getLocaleHierarchy == ObjectUtils.NULL)
			{
				getLocaleHierarchy = null;
			}
		}
		return (List)getLocaleHierarchy;
	}
	
	/**
	 * see util.ResourceBundle for the Locale search strategy employed
	 * 
	 * the last element in returned array is always a null, which is used to
	 * designate the resource name which comprises just the baseName_
	 */
	private static List createLocaleHierarcy(Locale startingLocale_)
	{
		List createLocaleList = null;

		LOG.debug("creating locale hierarchy for: " + startingLocale_);
		
		if (startingLocale_ != null)
		{
			createLocaleList = new ArrayList();

			String startingLanguage = StringUtils.trimToNull( startingLocale_.getLanguage());
			String startingCountry = StringUtils.trimToNull( startingLocale_.getCountry());
			String startingVariant = StringUtils.trimToNull( startingLocale_.getVariant());

			if (startingVariant != null)
			{
				createLocaleList.add( new Locale(
					startingLanguage,
					startingCountry,
					startingVariant));
			}
			if (startingCountry != null)
			{
				createLocaleList.add( new Locale( startingLanguage, startingCountry));
			}
			if (startingLanguage != null)
			{
				createLocaleList.add( new Locale( startingLanguage));
			}

			Locale defaultLocale = Locale.getDefault();
			if (!ObjectUtils.equals( startingLocale_, defaultLocale))
			{
				String defaultLanguage = defaultLocale.getLanguage();
				String defaultCountry = defaultLocale.getCountry();
				String defaultVariant = defaultLocale.getVariant();

				if (defaultVariant != null)
				{
					Locale defaultVariantLocale = new Locale(
						defaultLanguage,
						defaultCountry,
						defaultVariant);

					PXListUtility.addUnique( createLocaleList, defaultVariantLocale);
				}
				if (defaultCountry != null)
				{
					Locale defaultCountryLocale = new Locale(
						defaultLanguage,
						defaultCountry);

					PXListUtility.addUnique( createLocaleList, defaultCountryLocale);
				}
				if (defaultLanguage != null)
				{
					Locale defaultLanguageLocale = new Locale( defaultLanguage);

					PXListUtility.addUnique( createLocaleList, defaultLanguageLocale);
				}

			}

			createLocaleList.add( null);
		}
		return createLocaleList;
	}

}

