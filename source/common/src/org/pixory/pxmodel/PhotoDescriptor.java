/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: PhotoDescriptor.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.exolab.castor.xml.validators.BooleanValidator;
import org.exolab.castor.xml.validators.StringValidator;

/**
 * Class PhotoDescriptor.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class PhotoDescriptor
	extends
	org.exolab.castor.xml.util.XMLClassDescriptorImpl
{
	private static final Log LOG = LogFactory.getLog( PhotoDescriptor.class);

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

	public PhotoDescriptor()
	{
		super();
		xmlName = "Photo";

		//-- set grouping compositor
		setCompositorAsSequence();
		org.exolab.castor.xml.util.XMLFieldDescriptorImpl desc = null;
		org.exolab.castor.xml.XMLFieldHandler handler = null;
		org.exolab.castor.xml.FieldValidator fieldValidator = null;
		//-- initialize attribute descriptors

		//-- initialize element descriptors

		//-- _name
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_name",
			"name",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getName();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setName( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _name
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _imageDate
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.util.Date.class,
			"_imageDate",
			"imageDate",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getImageDate();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setImageDate( (java.util.Date) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return new java.util.Date();
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.DateFieldHandler(
			handler));
		desc.setImmutable( true);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _imageDate
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _lastModified
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.util.Date.class,
			"_lastModified",
			"lastModified",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getLastModified();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setLastModified( (java.util.Date) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return new java.util.Date();
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.DateFieldHandler(
			handler));
		desc.setImmutable( true);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _lastModified
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _caption
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_caption",
			"caption",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getCaption();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setCaption( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _caption
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _narrative
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_narrative",
			"narrative",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getNarrative();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setNarrative( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _narrative
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _imageRotation
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			org.pixory.pxmodel.types.ImageRotation.class,
			"_imageRotation",
			"imageRotation",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getImageRotation();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setImageRotation( (org.pixory.pxmodel.types.ImageRotation) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.EnumFieldHandler(
			org.pixory.pxmodel.types.ImageRotation.class,
			handler));
		desc.setImmutable( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _imageRotation
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _isPrivate
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_isPrivate",
			"isPrivate",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				Photo target = (Photo) object;
				return target.getIsPrivate();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					Photo target = (Photo) object;
					target.setIsPrivate( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _isPrivate
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
	} //-- org.pixory.pxmodel.PhotoDescriptor()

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
		return org.pixory.pxmodel.Photo.class;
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