/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: ImageRotationDescriptor.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel.types;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Class ImageRotationDescriptor.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class ImageRotationDescriptor
	extends
	org.exolab.castor.xml.util.XMLClassDescriptorImpl
{
	private static final Log LOG = LogFactory.getLog( ImageRotationDescriptor.class);

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * Field nsPrefix
	 */
	private java.lang.String nsPrefix;

	/**
	 * Field nsURI
	 */
	private java.lang.String nsURI;

	/**
	 * Field xmlName
	 */
	private java.lang.String xmlName;

	/**
	 * Field identity
	 */
	private org.exolab.castor.xml.XMLFieldDescriptor identity;

	//----------------/
	//- Constructors -/
	//----------------/

	public ImageRotationDescriptor()
	{
		super();
		xmlName = "ImageRotation";
	} //-- org.pixory.pxmodel.types.ImageRotationDescriptor()

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method getAccessMode
	 */
	public org.exolab.castor.mapping.AccessMode getAccessMode()
	{
		return null;
	} //-- org.exolab.castor.mapping.AccessMode getAccessMode()

	/**
	 * Method getExtends
	 */
	public org.exolab.castor.mapping.ClassDescriptor getExtends()
	{
		return null;
	} //-- org.exolab.castor.mapping.ClassDescriptor getExtends()

	/**
	 * Method getIdentity
	 */
	public org.exolab.castor.mapping.FieldDescriptor getIdentity()
	{
		return identity;
	} //-- org.exolab.castor.mapping.FieldDescriptor getIdentity()

	/**
	 * Method getJavaClass
	 */
	public java.lang.Class getJavaClass()
	{
		return org.pixory.pxmodel.types.ImageRotation.class;
	} //-- java.lang.Class getJavaClass()

	/**
	 * Method getNameSpacePrefix
	 */
	public java.lang.String getNameSpacePrefix()
	{
		return nsPrefix;
	} //-- java.lang.String getNameSpacePrefix()

	/**
	 * Method getNameSpaceURI
	 */
	public java.lang.String getNameSpaceURI()
	{
		return nsURI;
	} //-- java.lang.String getNameSpaceURI()

	/**
	 * Method getValidator
	 */
	public org.exolab.castor.xml.TypeValidator getValidator()
	{
		return this;
	} //-- org.exolab.castor.xml.TypeValidator getValidator()

	/**
	 * Method getXMLName
	 */
	public java.lang.String getXMLName()
	{
		return xmlName;
	} //-- java.lang.String getXMLName()

}