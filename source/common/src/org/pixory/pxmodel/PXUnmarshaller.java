package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.exolab.castor.xml.FileLocation;
import org.exolab.castor.xml.MarshalException;
import org.exolab.castor.xml.UnmarshalHandler;
import org.exolab.castor.xml.Unmarshaller;
import org.exolab.castor.xml.ValidationException;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.Parser;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.XMLReaderAdapter;

import org.pixory.pxfoundation.PXObjectUtility;

/**
 * ugghhh. This class exists solely to provide an ErrorHandler that ignores
 * warnings, which is needed with the crimson XML2 parser, which complains about
 * the specified and detected character encodings being different. N.B. more
 * pain. This unmarshaller relies on the sax1 Parser interface instead of the
 * new XMLReader. It will use an XMLReaderAdapter to adapt an XMLReader to the
 * Parser Interface. That guy, in turn, needs to know the "org.xml.sax.driver"
 * Property. Unless that Property is otherwise specified we assume jre 1.4 which
 * provides the apache crimson parser
 */
public class PXUnmarshaller extends Unmarshaller implements ErrorHandler
{
	private static final Log LOG = LogFactory.getLog( PXUnmarshaller.class);

	private static final String SAX_DRIVER_KEY = "org.xml.sax.driver";
	private static final String SAX_DRIVER_VALUE = "org.apache.crimson.parser.XMLReaderImpl";

	static
	{
		if (System.getProperty( SAX_DRIVER_KEY) == null)
		{
			System.setProperty( SAX_DRIVER_KEY, SAX_DRIVER_VALUE);
		}
	}

	public PXUnmarshaller(Class c)
	{
		super( c);

		this.setIgnoreExtraElements( true);

	} //-- Unmarshaller(Class)

	public Object unmarshal(InputSource source) throws MarshalException,
		ValidationException
	{
		//        Parser parser = _config.getParser();
		Parser parser = this.getParser();

		if (parser == null)
			throw new MarshalException( "unable to create parser");

		EntityResolver anEntityResolver = null;

		try
		{
			anEntityResolver = (EntityResolver) PXObjectUtility.getFieldValue(
				this,
				"entityResolver");
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}

		if (anEntityResolver != null)
			parser.setEntityResolver( anEntityResolver);

		UnmarshalHandler handler = this.createHandler();
		parser.setDocumentHandler( handler);
		parser.setErrorHandler( this);

		try
		{
			parser.parse( source);
		}
		catch (java.io.IOException ioe)
		{
			throw new MarshalException( ioe);
		}
		catch (org.xml.sax.SAXException sx)
		{
			Exception except = sx.getException();
			if (except == null)
				except = sx;
			MarshalException marshalEx = new MarshalException( except);
			if (handler.getDocumentLocator() != null)
			{
				FileLocation location = new FileLocation();
				location.setFilename( handler.getDocumentLocator().getSystemId());
				location.setLineNumber( handler.getDocumentLocator().getLineNumber());
				location.setColumnNumber( handler.getDocumentLocator().getColumnNumber());
				marshalEx.setLocation( location);
			}
			throw marshalEx;
		}

		return handler.getObject();
	} //-- unmarshal(InputSource)

	private Parser getParser()
	{
		Parser getParser = null;

		try
		{
			return new XMLReaderAdapter();
		}
		catch (SAXException e)
		{
			LOG.warn( null, e);
		}
		return getParser;
	}

	//------------------------------------/
	//- org.xml.sax.ErrorHandler methods -/
	//------------------------------------/

	public void error(SAXParseException exception)
		throws org.xml.sax.SAXException
	{
		String err = "Parsing Error : " + exception.getMessage() + '\n'
			+ "Line : " + exception.getLineNumber() + '\n' + "Column : "
			+ exception.getColumnNumber() + '\n';
		throw new SAXException( err);
	} //-- error

	public void fatalError(SAXParseException exception)
		throws org.xml.sax.SAXException
	{
		String err = "Parsing Error : " + exception.getMessage() + '\n'
			+ "Line : " + exception.getLineNumber() + '\n' + "Column : "
			+ exception.getColumnNumber() + '\n';
		throw new SAXException( err);

	} //-- fatalError

	/** we ignore warnings */
	public void warning(SAXParseException exception)
		throws org.xml.sax.SAXException
	{
		// no op
	} //-- warning
}