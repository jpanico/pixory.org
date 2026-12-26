// $Id: PXXmlProperties.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.commons.digester.Digester;
import org.apache.commons.digester.Rule;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.xml.sax.Attributes;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * This class can read the XML based properties files from Java 5.
 * 
 * <!-- DTD for properties --> <!ELEMENT properties ( comment?, entry* ) >
 * <!ATTLIST properties version CDATA #FIXED "1.0"> <!ELEMENT comment (#PCDATA) >
 * <!ELEMENT entry (#PCDATA) > <!ATTLIST entry key CDATA #REQUIRED>
 *  
 */
public class PXXmlProperties extends Properties
{
	private static final Log LOG = LogFactory.getLog( PXXmlProperties.class);

	private static final String DTD_SYSTEM_ID = "http://java.sun.com/dtd/properties.dtd";
	private static final String DTD_NAME = "properties.dtd";

	public PXXmlProperties()
	{
		super();
	}

	public PXXmlProperties(Properties defaults_)
	{
		super( defaults_);
	}

	/**
	 * The properties stream will be validated. However, the parser will not try
	 * to fetch the external entity for the SYSTEM ID
	 * "http://java.sun.com/dtd/properties.dtd". Instead, that entity will
	 * resolve to the dtd embedded within this package.
	 */
	public void loadFromXML(InputStream inputStream_) throws IOException,
		PXInvalidPropertiesFormatException
	{
		Validate.notNull( inputStream_);

		Digester digester = new Digester();

		digester.setValidating( true);
		digester.setEntityResolver( PropertiesDtdEntityResolver.getInstance());
		digester.push( this);
		digester.addRule( "properties/entry", new PropertiesEntryDigesterRule());

		try
		{
			digester.parse( inputStream_);
		}
		catch (SAXException cause)
		{
			throw new PXInvalidPropertiesFormatException( cause);
		}
	}

	private static class PropertiesEntryDigesterRule extends Rule
	{
		private static final Log LOG = LogFactory.getLog( PropertiesEntryDigesterRule.class);

		private String _currentKey;

		public PropertiesEntryDigesterRule()
		{
			super();

			LOG.debug( "new rule created");
		}

		public void begin(String namespace_, String name_, Attributes attributes_)
			throws Exception
		{
			if (name_.equals( "entry"))
			{
				_currentKey = attributes_.getValue( "key");
			}
		}

		public void body(String namespace_, String name_, String text_)
			throws Exception
		{

			if (name_.equals( "entry"))
			{
				if (StringUtils.isNotEmpty( _currentKey))
				{
					Digester digester = this.getDigester();
					Properties properties = (Properties) digester.peek();

					properties.setProperty( _currentKey, text_);

					_currentKey = null;
				}
			}
		}

	}

	private static class PropertiesDtdEntityResolver extends Object implements
		EntityResolver
	{
		private static final Log LOG = LogFactory.getLog( PropertiesDtdEntityResolver.class);

		private static PropertiesDtdEntityResolver _instance = new PropertiesDtdEntityResolver();

		private PropertiesDtdEntityResolver()
		{
		}

		public static PropertiesDtdEntityResolver getInstance()
		{
			return _instance;
		}

		public InputSource resolveEntity(String publicId_, String systemId_)
			throws SAXException, IOException
		{
			InputSource resolveEntity = null;

			if (StringUtils.equalsIgnoreCase( systemId_, DTD_SYSTEM_ID))
			{
				InputStream dtdInputStream = this.getDtdInputStream();

				LOG.debug( "dtdInputStream: " + dtdInputStream);

				if (dtdInputStream != null)
				{
					resolveEntity = new InputSource( dtdInputStream);
				}
			}

			LOG.debug( "resolveEntity: " + resolveEntity);

			return resolveEntity;
		}

		private InputStream getDtdInputStream()
		{
			Class thisClass = this.getClass();

			return thisClass.getResourceAsStream( DTD_NAME);
		}
	}
}