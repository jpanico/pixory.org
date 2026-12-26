/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: Photo.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import org.exolab.castor.xml.Marshaller;
import org.exolab.castor.xml.Unmarshaller;

/**
 * Class Photo.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class Photo implements java.io.Serializable
{

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * Field _name
	 */
	private java.lang.String _name;

	/**
	 * Field _imageDate
	 */
	private java.util.Date _imageDate;

	/**
	 * Field _lastModified
	 */
	private java.util.Date _lastModified;

	/**
	 * Field _caption
	 */
	private java.lang.String _caption;

	/**
	 * Field _narrative
	 */
	private java.lang.String _narrative;

	/**
	 * Field _imageRotation
	 */
	private org.pixory.pxmodel.types.ImageRotation _imageRotation;

	/**
	 * Field _isPrivate
	 */
	private java.lang.Boolean _isPrivate;

	//----------------/
	//- Constructors -/
	//----------------/

	public Photo()
	{
		super();
	} //-- org.pixory.pxmodel.Photo()

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method getCaptionReturns the value of field 'caption'.
	 * 
	 * @return the value of field 'caption'.
	 */
	public java.lang.String getCaption()
	{
		return this._caption;
	} //-- java.lang.String getCaption()

	/**
	 * Method getImageDateReturns the value of field 'imageDate'.
	 * 
	 * @return the value of field 'imageDate'.
	 */
	public java.util.Date getImageDate()
	{
		return this._imageDate;
	} //-- java.util.Date getImageDate()

	/**
	 * Method getImageRotationReturns the value of field 'imageRotation'.
	 * 
	 * @return the value of field 'imageRotation'.
	 */
	public org.pixory.pxmodel.types.ImageRotation getImageRotation()
	{
		return this._imageRotation;
	} //-- org.pixory.pxmodel.types.ImageRotation getImageRotation()

	/**
	 * Method getIsPrivateReturns the value of field 'isPrivate'.
	 * 
	 * @return the value of field 'isPrivate'.
	 */
	public java.lang.Boolean getIsPrivate()
	{
		return this._isPrivate;
	} //-- java.lang.Boolean getIsPrivate()

	/**
	 * Method getLastModifiedReturns the value of field 'lastModified'.
	 * 
	 * @return the value of field 'lastModified'.
	 */
	public java.util.Date getLastModified()
	{
		return this._lastModified;
	} //-- java.util.Date getLastModified()

	/**
	 * Method getNameReturns the value of field 'name'.
	 * 
	 * @return the value of field 'name'.
	 */
	public java.lang.String getName()
	{
		return this._name;
	} //-- java.lang.String getName()

	/**
	 * Method getNarrativeReturns the value of field 'narrative'.
	 * 
	 * @return the value of field 'narrative'.
	 */
	public java.lang.String getNarrative()
	{
		return this._narrative;
	} //-- java.lang.String getNarrative()

	/**
	 * Method isValid
	 */
	public boolean isValid()
	{
		try
		{
			validate();
		}
		catch (org.exolab.castor.xml.ValidationException vex)
		{
			return false;
		}
		return true;
	} //-- boolean isValid()

	/**
	 * Method marshal
	 * 
	 * @param out
	 */
	public void marshal(java.io.Writer out)
		throws org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{

		Marshaller.marshal( this, out);
	} //-- void marshal(java.io.Writer)

	/**
	 * Method marshal
	 * 
	 * @param handler
	 */
	public void marshal(org.xml.sax.ContentHandler handler)
		throws java.io.IOException, org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{

		Marshaller.marshal( this, handler);
	} //-- void marshal(org.xml.sax.ContentHandler)

	/**
	 * Method setCaptionSets the value of field 'caption'.
	 * 
	 * @param caption
	 *           the value of field 'caption'.
	 */
	public void setCaption(java.lang.String caption)
	{
		this._caption = caption;
	} //-- void setCaption(java.lang.String)

	/**
	 * Method setImageDateSets the value of field 'imageDate'.
	 * 
	 * @param imageDate
	 *           the value of field 'imageDate'.
	 */
	public void setImageDate(java.util.Date imageDate)
	{
		this._imageDate = imageDate;
	} //-- void setImageDate(java.util.Date)

	/**
	 * Method setImageRotationSets the value of field 'imageRotation'.
	 * 
	 * @param imageRotation
	 *           the value of field 'imageRotation'.
	 */
	public void setImageRotation(
		org.pixory.pxmodel.types.ImageRotation imageRotation)
	{
		this._imageRotation = imageRotation;
	} //-- void setImageRotation(org.pixory.pxmodel.types.ImageRotation)

	/**
	 * Method setIsPrivateSets the value of field 'isPrivate'.
	 * 
	 * @param isPrivate
	 *           the value of field 'isPrivate'.
	 */
	public void setIsPrivate(java.lang.Boolean isPrivate)
	{
		this._isPrivate = isPrivate;
	} //-- void setIsPrivate(java.lang.Boolean)

	/**
	 * Method setLastModifiedSets the value of field 'lastModified'.
	 * 
	 * @param lastModified
	 *           the value of field 'lastModified'.
	 */
	public void setLastModified(java.util.Date lastModified)
	{
		this._lastModified = lastModified;
	} //-- void setLastModified(java.util.Date)

	/**
	 * Method setNameSets the value of field 'name'.
	 * 
	 * @param name
	 *           the value of field 'name'.
	 */
	public void setName(java.lang.String name)
	{
		this._name = name;
	} //-- void setName(java.lang.String)

	/**
	 * Method setNarrativeSets the value of field 'narrative'.
	 * 
	 * @param narrative
	 *           the value of field 'narrative'.
	 */
	public void setNarrative(java.lang.String narrative)
	{
		this._narrative = narrative;
	} //-- void setNarrative(java.lang.String)

	/**
	 * Method unmarshal
	 * 
	 * @param reader
	 */
	public static org.pixory.pxmodel.Photo unmarshal(java.io.Reader reader)
		throws org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{
		return (org.pixory.pxmodel.Photo) Unmarshaller.unmarshal(
			org.pixory.pxmodel.Photo.class,
			reader);
	} //-- org.pixory.pxmodel.Photo unmarshal(java.io.Reader)

	/**
	 * Method validate
	 */
	public void validate() throws org.exolab.castor.xml.ValidationException
	{
		org.exolab.castor.xml.Validator validator = new org.exolab.castor.xml.Validator();
		validator.validate( this);
	} //-- void validate()

}