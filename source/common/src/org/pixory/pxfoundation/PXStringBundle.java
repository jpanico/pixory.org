// $Id: PXStringBundle.java,v 1.11 2004/11/23 00:52:00 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Properties;

import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Class for localizing Strings. It is conceptually similar to
 * java.util.ResourceBundle. However, unlike ResourceBundle, this class will
 * load StringBundles from XML properties files, not classic java properties
 * files. Classic java properties files are hardcoded to the ISO-8859-1
 * character encoding, but this class supports any encoding, for example UTF-8
 * or UTF-16.
 * 
 * All This does not pretend to be a high performance implementation, like
 * util.ResourceBundle In particular, it does not worry about concurrent
 * getBundle() calls for values that have not yet been cached-- concurrent
 * threads will trigger concurrent construction and caching of Bundle values,
 * and the last one in will overwrite previous writes. But after the first one
 * completes, subsequent calls will go to the cache
 * 
 * TODO should introduce a softcache here
 */
public class PXStringBundle extends Object
{
	private static final Log LOG = LogFactory.getLog( PXStringBundle.class);

	public static final String BUNDLE_PROPERTIES_SUFFIX = ".properties.xml";

	private static final String NOT_FOUND_STRING = "__NOT_FOUND__";
	private static final PXStringBundle NOT_FOUND_BUNDLE = new PXStringBundle(
		null,
		null);

	/**
	 * because of the fallback hierarchy, the bundle ultimately matched to a
	 * request might not exactly match the request locale. so the least subtle
	 * method for handling this situation is to maintain two caches-- one for
	 * perceived locales (_answerCache) and one for actual locales (_loadCache).
	 */
	private static Map _answerCache = new HashMap();
	private static Map _loadCache = new HashMap();

	private Properties _strings;
	private PXStringBundle _parent;
	private Locale _locale;

	private PXStringBundle(Properties strings_, Locale locale_)
	{
		_strings = strings_;
		_locale = locale_;
	}

	/**
	 * @param target_
	 *           the object that the bundle is for. The FQ className of target_
	 *           is used as the bundle baseName, and the ClassLoader of target_
	 *           is used to locate the bundle
	 */
	public static PXStringBundle getBundle(Object target_, Locale locale_)
	{
		String message = "target_: " + target_ + " locale_: " + locale_;

		LOG.debug( message);

		Validate.notNull( target_);
		Validate.notNull( locale_);

		Class targetClass = (target_ instanceof Class) ? (Class) target_
			: target_.getClass();
		ClassLoader targetClassLoader = targetClass.getClassLoader();
		String baseName = targetClass.getName().replace( '.', '/');

		return getBundle( baseName, locale_, targetClassLoader);
	}

	/**
	 * uses loader_ to locate the resource
	 */
	public static PXStringBundle getBundle(
		String baseName_,
		Locale locale_,
		ClassLoader loader_)
	{
		PXStringBundle getBundle = null;
		String message = "baseName_: " + baseName_ + " locale_: " + locale_
			+ " loader_: " + loader_;

		LOG.debug( message);
		LOG.debug( "user.language: " + System.getProperty( "user.language"));
		LOG.debug( "user.region: " + System.getProperty( "user.region"));
		LOG.debug( "default locale: " + Locale.getDefault());

		Validate.notNull( baseName_);
		Validate.notNull( locale_);
		Validate.notNull( loader_);

		String bundleCacheKey = getBundleCacheKey( baseName_, locale_, loader_);

		LOG.debug( "answer cache key: " + bundleCacheKey);

		getBundle = (PXStringBundle) _answerCache.get( bundleCacheKey);

		LOG.debug( "from cache: " + getBundle);

		if (getBundle == null)
		{
			getBundle = findBundle( baseName_, locale_, loader_);

			LOG.debug( "found bundle: " + getBundle);

			_answerCache.put( bundleCacheKey, getBundle);
			LOG.debug( "cached bundle: " + getBundle + " under key: "
				+ bundleCacheKey);
		}

		if (getBundle == NOT_FOUND_BUNDLE)
		{
			throw new MissingResourceException(
				"could not find bundle",
				PXStringBundle.class.getName(),
				baseName_);
		}

		return getBundle;
	}

	public PXStringBundle getParent()
	{
		return _parent;
	}

	private void setParent(PXStringBundle parent_)
	{
		_parent = parent_;
	}

	public Locale getLocale()
	{
		return _locale;
	}

	public String getString(String key_)
	{
		String getString = null;

		if ((_strings != null) && (key_ != null))
		{
			getString = _strings.getProperty( key_);
			LOG.debug( "getString from _strings: " + getString);

			if ((getString == null) && (_parent != null))
			{
				getString = _parent.getString( key_);
				LOG.debug( "getString from _parent: " + getString);
			}

			if (getString == null)
			{
				_strings.setProperty( key_, NOT_FOUND_STRING);
			}

			if (ObjectUtils.equals( getString, NOT_FOUND_STRING))
			{
				getString = null;
			}
		}
		return getString;
	}

	public String toString()
	{
		Locale parentLocale = (_parent != null) ? _parent._locale : null;
		ToStringBuilder builder = new ToStringBuilder( this);

		builder.append( "locale", _locale);
		builder.append( "parent locale", parentLocale);
		builder.append( "strings", _strings);

		return builder.toString();
	}

	/**
	 * used only for testing-- clears all the caches
	 */
	public static void reset()
	{
		_answerCache.clear();
		_loadCache.clear();
	}

	/**
	 * not only finds a matching bundle, but climbs the hierarchy from the match
	 * to set all the parents
	 */
	private static PXStringBundle findBundle(
		String baseName_,
		Locale locale_,
		ClassLoader loader_)
	{
		PXStringBundle findBundle = null;

		LOG.debug( "baseName_: " + baseName_ + " locale_: " + locale_
			+ " loader_: " + loader_);

		if ((baseName_ != null) && (locale_ != null) && (loader_ != null))
		{
			List localesList = createLocaleHierarcy( locale_);
			PXStringBundle lastLoadedBundle = null;
			Iterator localeIterator = localesList.iterator();
			while (localeIterator.hasNext())
			{
				Locale searchLocale = (Locale) localeIterator.next();
				LOG.debug( "searchLocale: " + searchLocale);

				String cacheKey = getBundleCacheKey(
					baseName_,
					searchLocale,
					loader_);

				LOG.debug( "cacheKey: " + cacheKey);

				PXStringBundle cachedBundle = (PXStringBundle) _loadCache.get( cacheKey);

				LOG.debug( "cachedBundle: " + cachedBundle);

				if (cachedBundle != null)
				{
					if (cachedBundle != NOT_FOUND_BUNDLE)
					{
						if (findBundle == null)
						{
							findBundle = cachedBundle;
						}

						if ((lastLoadedBundle != null))
						{
							lastLoadedBundle.setParent( cachedBundle);
						}
						break;
					}
				}
				else
				{
					PXStringBundle loadedBundle = loadBundle(
						baseName_,
						searchLocale,
						loader_);

					LOG.debug( "loadedBundle: " + loadedBundle);

					if (loadedBundle != NOT_FOUND_BUNDLE)
					{
						if (findBundle == null)
						{
							findBundle = loadedBundle;
						}
						if (lastLoadedBundle != null)
						{
							lastLoadedBundle.setParent( loadedBundle);
						}
						lastLoadedBundle = loadedBundle;
					}
					_loadCache.put( cacheKey, loadedBundle);
				}
			}

			if (findBundle == null)
			{
				findBundle = NOT_FOUND_BUNDLE;
			}

		}
		return findBundle;
	}

	private static PXStringBundle loadBundle(
		String baseName_,
		Locale locale_,
		ClassLoader loader_)
	{
		PXStringBundle loadBundle = NOT_FOUND_BUNDLE;

		LOG.debug( "baseName_: " + baseName_ + " locale_: " + locale_);

		String resourceFileName = getResourceFileName( baseName_, locale_);

		LOG.debug( "resourceFileName: " + resourceFileName);

		if ((resourceFileName != null) && (loader_ != null))
		{
			InputStream bundleStream = loader_.getResourceAsStream( resourceFileName);

			LOG.debug( "bundleStream: " + bundleStream);

			if (bundleStream != null)
			{
				PXXmlProperties bundleProperties = new PXXmlProperties();

				try
				{
					bundleProperties.loadFromXML( bundleStream);
					loadBundle = new PXStringBundle( bundleProperties, locale_);
				}
				catch (Exception e)
				{
					LOG.error( null, e);
				}
				finally
				{
					try
					{
						bundleStream.close();
					}
					catch (Exception e)
					{
					}
				}
			}
		}
		return loadBundle;
	}

	private static String getResourceFileName(String baseName_, Locale locale_)
	{
		String getResourceFileName = null;

		LOG.debug( "baseName_: " + baseName_ + " locale_: " + locale_);

		if (baseName_ != null)
		{
			StringBuffer buffer = new StringBuffer();

			buffer.append( baseName_);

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
			buffer.append( BUNDLE_PROPERTIES_SUFFIX);

			getResourceFileName = buffer.toString();

			LOG.debug( "getResourceFileName: " + getResourceFileName);
		}
		return getResourceFileName;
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

	/**
	 * hashCode of the loader_ is used in the cacheKey, which might be a bit
	 * dicey.
	 */
	private static String getBundleCacheKey(
		String baseName_,
		Locale locale_,
		ClassLoader loader_)
	{
		LOG.debug( "baseName_: " + baseName_ + " locale_: " + locale_);

		Validate.notNull( baseName_);
		Validate.notNull( loader_);

		StringBuffer keyBuffer = new StringBuffer();

		keyBuffer.append( baseName_);
		if (locale_ != null)
		{
			keyBuffer.append( "|" + locale_.toString());
		}

		String loaderKey = Integer.toString( loader_.hashCode());

		keyBuffer.append( "|" + loaderKey);

		LOG.debug( "cacheKey: " + keyBuffer);

		return keyBuffer.toString();
	}
}

